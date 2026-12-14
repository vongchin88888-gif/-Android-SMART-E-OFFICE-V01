/**
 * LHSE Smart Office — Cloudflare Workers Edge Cache & Firebase Auth Proxy
 *
 * Capabilities:
 * 1. Cryptographic Firebase Auth ID Token verification at the Cloudflare edge (RS256 via Google JWKS + Web Crypto API).
 * 2. Per-UID isolated read-through edge caching (`caches.default` + optional KV) in front of Cloud Firestore REST API.
 * 3. Preserves 100% of deployed Firestore RBAC & Visual Matrix security rules by forwarding the verified Bearer token.
 * 4. Instant per-module or full 19-module edge cache invalidation (`POST /v1/edge-cache/purge`).
 */

export interface Env {
  FIREBASE_PROJECT_ID: string;
  FIRESTORE_DATABASE_ID: string;
  EDGE_CACHE_TTL_SECONDS?: string;
  ALLOWED_ORIGINS?: string;
  LHSE_EDGE_KV?: KVNamespace;
}

interface VerifiedFirebaseToken {
  uid: string;
  email: string | null;
  emailVerified: boolean;
  issuer: string;
  audience: string;
  issuedAt: number;
  expiresAt: number;
  authTime: number;
}

interface GoogleJwk extends JsonWebKey {
  kid: string;
  alg?: string;
  use?: string;
}

const VALID_MODULE_KEYS = new Set<string>([
  "M01_EXEC_GOV",
  "M02_PPM_ORG",
  "M03_FIN_MGMT",
  "M04_ATTENDANCE",
  "M05_LEAVE_HR",
  "M06_PAYROLL",
  "M07_EOFFICE",
  "M08_WORKFLOW",
  "M09_BUDGET_HSE",
  "M10_PROC_ESG",
  "M11_FLEET",
  "M12_MEETINGS_LEGAL",
  "M13_ASSETS_ERM",
  "M14_TASKS_CYBER",
  "M15_HR_NOTIF",
  "M16_SUPPLY_CHAIN",
  "M17_ASSET_INTEL",
  "M18_FLEET_AI",
  "M19_SMART_IOT",
]);

const GOOGLE_JWKS_URL =
  "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com";

const MAX_PAYLOAD_BYTES = 262_144;

function base64UrlToUint8Array(input: string): Uint8Array {
  const normalized = input.replace(/-/g, "+").replace(/_/g, "/");
  const padding = normalized.length % 4 === 0 ? "" : "=".repeat(4 - (normalized.length % 4));
  const binary = atob(normalized + padding);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes;
}

function decodeJwtPart<T>(part: string): T {
  const bytes = base64UrlToUint8Array(part);
  return JSON.parse(new TextDecoder().decode(bytes)) as T;
}

async function fetchGoogleJwks(): Promise<GoogleJwk[]> {
  const resp = await fetch(GOOGLE_JWKS_URL, {
    cf: { cacheTtl: 3600, cacheEverything: true },
  });
  if (!resp.ok) {
    throw new Error(`Unable to retrieve Firebase JWKS (${resp.status})`);
  }
  const body = (await resp.json()) as { keys?: GoogleJwk[] };
  return Array.isArray(body.keys) ? body.keys : [];
}

async function verifyFirebaseIdToken(
  token: string,
  projectId: string
): Promise<VerifiedFirebaseToken> {
  const segments = token.split(".");
  if (segments.length !== 3) {
    throw new Error("Malformed bearer token");
  }
  const [headerB64, payloadB64, signatureB64] = segments;

  const header = decodeJwtPart<{ alg?: string; kid?: string }>(headerB64);
  if (header.alg !== "RS256" || !header.kid) {
    throw new Error("Unsupported JWT algorithm or missing key ID");
  }

  const jwks = await fetchGoogleJwks();
  const matchedKey = jwks.find((k) => k.kid === header.kid);
  if (!matchedKey) {
    throw new Error("Token signing key not found in Firebase JWKS");
  }

  const cryptoKey = await crypto.subtle.importKey(
    "jwk",
    matchedKey,
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["verify"]
  );

  const signingInput = new TextEncoder().encode(`${headerB64}.${payloadB64}`);
  const signatureBytes = base64UrlToUint8Array(signatureB64);
  const isSignatureValid = await crypto.subtle.verify(
    "RSASSA-PKCS1-v1_5",
    cryptoKey,
    signatureBytes as unknown as BufferSource,
    signingInput as unknown as BufferSource
  );
  if (!isSignatureValid) {
    throw new Error("Invalid Firebase ID token signature");
  }

  const claims = decodeJwtPart<Record<string, unknown>>(payloadB64);
  const nowSec = Math.floor(Date.now() / 1000);
  const expectedIssuer = `https://securetoken.google.com/${projectId}`;

  const iss = typeof claims.iss === "string" ? claims.iss : "";
  const aud = typeof claims.aud === "string" ? claims.aud : "";
  const sub = typeof claims.sub === "string" ? claims.sub : "";
  const exp = typeof claims.exp === "number" ? claims.exp : 0;
  const iat = typeof claims.iat === "number" ? claims.iat : 0;
  const authTime = typeof claims.auth_time === "number" ? claims.auth_time : 0;

  if (iss !== expectedIssuer || aud !== projectId) {
    throw new Error("Token issuer or audience mismatch");
  }
  if (!sub || sub.length > 128 || !/^[a-zA-Z0-9_\-]+$/.test(sub)) {
    throw new Error("Invalid token subject UID");
  }
  if (exp <= nowSec) {
    throw new Error("Firebase ID token has expired");
  }
  if (iat > nowSec + 30 || authTime > nowSec + 30) {
    throw new Error("Token timestamps are invalid");
  }

  return {
    uid: sub,
    email: typeof claims.email === "string" ? claims.email : null,
    emailVerified: claims.email_verified === true,
    issuer: iss,
    audience: aud,
    issuedAt: iat,
    expiresAt: exp,
    authTime,
  };
}

function extractBearerToken(request: Request): string | null {
  const authHeader = request.headers.get("Authorization") ?? "";
  if (!authHeader.startsWith("Bearer ")) return null;
  const token = authHeader.slice(7).trim();
  return token.length > 20 ? token : null;
}

function resolveCorsHeaders(request: Request, env: Env): Record<string, string> {
  const origin = request.headers.get("Origin");
  if (!origin) return {};
  const allowed = (env.ALLOWED_ORIGINS ?? "")
    .split(",")
    .map((v) => v.trim())
    .filter(Boolean);
  if (allowed.includes(origin)) {
    return {
      "Access-Control-Allow-Origin": origin,
      "Access-Control-Allow-Methods": "GET, POST, PUT, DELETE, OPTIONS",
      "Access-Control-Allow-Headers": "Authorization, Content-Type, X-Edge-TTL, X-Bypass-Edge-Cache",
      Vary: "Origin, Authorization",
    };
  }
  return { Vary: "Origin, Authorization" };
}

function jsonResponse(
  body: unknown,
  status: number,
  extraHeaders: Record<string, string> = {}
): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "X-Content-Type-Options": "nosniff",
      "Referrer-Policy": "no-referrer",
      ...extraHeaders,
    },
  });
}

function clampTtl(raw: string | null | undefined, fallbackSec: number): number {
  const parsed = Number.parseInt(raw ?? "", 10);
  if (!Number.isFinite(parsed)) return fallbackSec;
  return Math.max(10, Math.min(3600, parsed));
}

function buildUserModuleCacheRequest(uid: string, moduleKey: string): Request {
  return new Request(
    `https://edge-cache.lhse.internal/v1/u/${encodeURIComponent(uid)}/modules/${encodeURIComponent(moduleKey)}`,
    { method: "GET" }
  );
}

function buildKvKey(uid: string, moduleKey: string): string {
  return `lhse:v1:u:${uid}:m:${moduleKey}`;
}

function readFirestoreStringField(fields: Record<string, Record<string, unknown>>, key: string, fallback = ""): string {
  const val = fields[key]?.stringValue;
  return typeof val === "string" ? val : fallback;
}

function readFirestoreIntField(fields: Record<string, Record<string, unknown>>, key: string, fallback = 0): number {
  const raw = fields[key]?.integerValue;
  if (typeof raw === "number") return raw;
  if (typeof raw === "string") {
    const parsed = Number.parseInt(raw, 10);
    return Number.isFinite(parsed) ? parsed : fallback;
  }
  return fallback;
}

export default {
  async fetch(request: Request, env: Env, ctx: ExecutionContext): Promise<Response> {
    const url = new URL(request.url);
    const cfInfo = (request as unknown as { cf?: { colo?: unknown; country?: unknown } }).cf ?? {};
    const edgeColo = typeof cfInfo.colo === "string" ? cfInfo.colo : "EDGE";
    const edgeCountry = typeof cfInfo.country === "string" ? cfInfo.country : "GLOBAL";
    const defaultTtl = clampTtl(env.EDGE_CACHE_TTL_SECONDS, 120);
    const corsHeaders = resolveCorsHeaders(request, env);

    const baseHeaders: Record<string, string> = {
      ...corsHeaders,
      "X-LHSE-Edge-Colo": edgeColo,
      "X-LHSE-Edge-Country": edgeCountry,
    };

    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: baseHeaders });
    }

    // 0. Root Status Endpoint for quick browser verification after Wrangler / Git deploy
    if (request.method === "GET" && url.pathname === "/") {
      return jsonResponse(
        {
          status: "ONLINE",
          service: "lhse-smart-office-edge-proxy",
          edgeColo,
          edgeCountry,
          endpoints: [
            "GET /v1/health",
            "POST /v1/auth/verify",
            "GET /v1/edge-cache/modules/:moduleKey",
            "PUT /v1/edge-cache/modules/:moduleKey",
            "POST /v1/edge-cache/purge",
          ],
        },
        200,
        {
          ...baseHeaders,
          "Cache-Control": "no-store",
        }
      );
    }

    // 1. Public Edge Health Probe
    if (request.method === "GET" && url.pathname === "/v1/health") {
      return jsonResponse(
        {
          status: "OK",
          service: "lhse-smart-office-edge-proxy",
          edgeColo,
          edgeCountry,
          firebaseProjectId: env.FIREBASE_PROJECT_ID,
          firestoreDatabaseId: env.FIRESTORE_DATABASE_ID,
          defaultEdgeTtlSeconds: defaultTtl,
          kvBound: Boolean(env.LHSE_EDGE_KV),
          serverTimeIso: new Date().toISOString(),
        },
        200,
        {
          ...baseHeaders,
          "Cache-Control": "no-store",
        }
      );
    }

    // All remaining routes require a cryptographically verified Firebase Auth ID Token
    const bearerToken = extractBearerToken(request);
    if (!bearerToken) {
      return jsonResponse(
        { error: "UNAUTHORIZED", message: "Missing Firebase Authorization Bearer token." },
        401,
        { ...baseHeaders, "Cache-Control": "no-store" }
      );
    }

    let verified: VerifiedFirebaseToken;
    try {
      verified = await verifyFirebaseIdToken(bearerToken, env.FIREBASE_PROJECT_ID);
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Token verification failed";
      return jsonResponse(
        { error: "INVALID_TOKEN", message: msg },
        401,
        { ...baseHeaders, "Cache-Control": "no-store" }
      );
    }

    // 2. Auth Proxy Session Verification Endpoint
    if (request.method === "POST" && url.pathname === "/v1/auth/verify") {
      return jsonResponse(
        {
          verified: true,
          uid: verified.uid,
          email: verified.email,
          emailVerified: verified.emailVerified,
          issuer: verified.issuer,
          expiresAtEpochSec: verified.expiresAt,
          edgeColo,
          edgeCountry,
          verifiedAtIso: new Date().toISOString(),
        },
        200,
        {
          ...baseHeaders,
          "Cache-Control": "private, no-store",
          "X-LHSE-Auth-Verified": "true",
        }
      );
    }

    // 3. Edge Cache Purge Endpoint (single module or all 19 modules for verified UID)
    if (request.method === "POST" && url.pathname === "/v1/edge-cache/purge") {
      let targetKey: string | null = null;
      try {
        const parsed = (await request.json()) as { moduleKey?: unknown };
        if (typeof parsed.moduleKey === "string" && parsed.moduleKey.length > 0) {
          if (!VALID_MODULE_KEYS.has(parsed.moduleKey)) {
            return jsonResponse(
              { error: "INVALID_MODULE_KEY", message: "Module key not in 19-module allowlist." },
              400,
              baseHeaders
            );
          }
          targetKey = parsed.moduleKey;
        }
      } catch {
        targetKey = null;
      }

      const keysToPurge = targetKey ? [targetKey] : Array.from(VALID_MODULE_KEYS);
      const cache = caches.default;
      let purgedCount = 0;

      for (const mk of keysToPurge) {
        const deleted = await cache.delete(buildUserModuleCacheRequest(verified.uid, mk));
        if (deleted) purgedCount++;
        if (env.LHSE_EDGE_KV) {
          await env.LHSE_EDGE_KV.delete(buildKvKey(verified.uid, mk));
        }
      }

      return jsonResponse(
        {
          purged: true,
          scope: targetKey ?? "ALL_19_MODULES",
          purgedEntries: purgedCount,
          evaluatedKeys: keysToPurge.length,
          edgeColo,
          purgedAtIso: new Date().toISOString(),
        },
        200,
        {
          ...baseHeaders,
          "Cache-Control": "private, no-store",
        }
      );
    }

    // 4. Per-Module Edge Cache Read-Through & Warm Endpoint (/v1/edge-cache/modules/:moduleKey)
    const moduleMatch = /^\/v1\/edge-cache\/modules\/([A-Z0-9_]+)$/.exec(url.pathname);
    if (moduleMatch) {
      const moduleKey = moduleMatch[1];
      if (!VALID_MODULE_KEYS.has(moduleKey)) {
        return jsonResponse(
          { error: "INVALID_MODULE_KEY", message: "Unknown LHSE module key." },
          400,
          baseHeaders
        );
      }

      const ttlSeconds = clampTtl(request.headers.get("X-Edge-TTL"), defaultTtl);
      const bypassCache = request.headers.get("X-Bypass-Edge-Cache") === "true";
      const cache = caches.default;
      const cacheReq = buildUserModuleCacheRequest(verified.uid, moduleKey);

      if (request.method === "GET") {
        // Check Cloudflare Edge Cache first (strictly isolated by verified UID)
        if (!bypassCache) {
          const cached = await cache.match(cacheReq);
          if (cached) {
            const hitHeaders = new Headers(cached.headers);
            hitHeaders.set("X-LHSE-Edge-Cache", "HIT");
            hitHeaders.set("X-LHSE-Edge-Colo", edgeColo);
            hitHeaders.set("Cache-Control", `private, max-age=${ttlSeconds}`);
            Object.entries(corsHeaders).forEach(([k, v]) => hitHeaders.set(k, v));
            return new Response(cached.body, { status: 200, headers: hitHeaders });
          }

          if (env.LHSE_EDGE_KV) {
            const kvCached = await env.LHSE_EDGE_KV.get(buildKvKey(verified.uid, moduleKey));
            if (kvCached) {
              return new Response(kvCached, {
                status: 200,
                headers: {
                  ...baseHeaders,
                  "Content-Type": "application/json; charset=utf-8",
                  "Cache-Control": `private, max-age=${ttlSeconds}`,
                  "X-LHSE-Edge-Cache": "HIT-KV",
                },
              });
            }
          }
        }

        // Cache MISS: Proxy read to named Cloud Firestore REST API forwarding the caller's verified Firebase ID token.
        // Firestore server-side RBAC & Visual Matrix security rules remain 100% enforced!
        const firestoreUrl =
          `https://firestore.googleapis.com/v1/projects/${encodeURIComponent(env.FIREBASE_PROJECT_ID)}` +
          `/databases/${encodeURIComponent(env.FIRESTORE_DATABASE_ID)}` +
          `/documents/users/${encodeURIComponent(verified.uid)}/modules/${encodeURIComponent(moduleKey)}`;

        const upstreamResp = await fetch(firestoreUrl, {
          method: "GET",
          headers: {
            Authorization: `Bearer ${bearerToken}`,
            Accept: "application/json",
          },
        });

        if (upstreamResp.status === 403) {
          return jsonResponse(
            {
              error: "FIRESTORE_RBAC_DENIED",
              message: `Firestore Security Rules denied read access to ${moduleKey} for current role.`,
              moduleKey,
              edgeColo,
            },
            403,
            { ...baseHeaders, "Cache-Control": "private, no-store", "X-LHSE-Edge-Cache": "BYPASS" }
          );
        }

        if (upstreamResp.status === 404) {
          return jsonResponse(
            {
              error: "MODULE_NOT_SYNCED_YET",
              message: `Module ${moduleKey} has not been synced to Cloud Firestore yet.`,
              moduleKey,
              edgeColo,
            },
            404,
            { ...baseHeaders, "Cache-Control": "private, no-store", "X-LHSE-Edge-Cache": "MISS" }
          );
        }

        if (!upstreamResp.ok) {
          return jsonResponse(
            {
              error: "FIRESTORE_UPSTREAM_ERROR",
              message: `Firestore returned HTTP ${upstreamResp.status}`,
              edgeColo,
            },
            502,
            { ...baseHeaders, "Cache-Control": "private, no-store" }
          );
        }

        const docJson = (await upstreamResp.json()) as {
          fields?: Record<string, Record<string, unknown>>;
          updateTime?: string;
        };
        const fields = docJson.fields ?? {};

        const normalizedPayload = {
          moduleKey,
          moduleNumber: readFirestoreIntField(fields, "moduleNumber", 0),
          moduleTitle: readFirestoreStringField(fields, "moduleTitle", moduleKey),
          recordCount: readFirestoreIntField(fields, "recordCount", 0),
          revision: readFirestoreIntField(fields, "revision", 1),
          lastAction: readFirestoreStringField(fields, "lastAction", "FIRESTORE_ORIGIN"),
          payloadJson: readFirestoreStringField(fields, "payloadJson", "{}"),
          originUpdatedAt: docJson.updateTime ?? new Date().toISOString(),
          cachedAtIso: new Date().toISOString(),
          edgeColo,
          cacheStatus: "MISS",
          ttlSeconds,
        };

        const serialized = JSON.stringify(normalizedPayload);
        const cacheableResp = new Response(serialized, {
          status: 200,
          headers: {
            "Content-Type": "application/json; charset=utf-8",
            "Cache-Control": `public, max-age=${ttlSeconds}`,
            "X-LHSE-Edge-Colo": edgeColo,
          },
        });
        ctx.waitUntil(cache.put(cacheReq, cacheableResp.clone()));
        if (env.LHSE_EDGE_KV) {
          ctx.waitUntil(
            env.LHSE_EDGE_KV.put(buildKvKey(verified.uid, moduleKey), serialized, {
              expirationTtl: Math.max(60, ttlSeconds),
            })
          );
        }

        return new Response(serialized, {
          status: 200,
          headers: {
            ...baseHeaders,
            "Content-Type": "application/json; charset=utf-8",
            "Cache-Control": `private, max-age=${ttlSeconds}`,
            "X-LHSE-Edge-Cache": "MISS",
          },
        });
      }

      if (request.method === "PUT") {
        const rawText = await request.text();
        if (rawText.length < 2 || rawText.length > MAX_PAYLOAD_BYTES) {
          return jsonResponse(
            { error: "INVALID_PAYLOAD_SIZE", message: "Payload must be between 2 and 262144 bytes." },
            400,
            baseHeaders
          );
        }

        let body: {
          payloadJson?: string;
          revision?: number;
          recordCount?: number;
          moduleTitle?: string;
          moduleNumber?: number;
        };
        try {
          body = JSON.parse(rawText);
        } catch {
          return jsonResponse({ error: "INVALID_JSON", message: "Malformed JSON body." }, 400, baseHeaders);
        }

        const cachedPayload = JSON.stringify({
          moduleKey,
          moduleNumber: typeof body.moduleNumber === "number" ? body.moduleNumber : 0,
          moduleTitle: typeof body.moduleTitle === "string" ? body.moduleTitle.slice(0, 120) : moduleKey,
          recordCount: typeof body.recordCount === "number" ? body.recordCount : 0,
          revision: typeof body.revision === "number" ? body.revision : 1,
          lastAction: "EDGE_WARM_SYNC",
          payloadJson: typeof body.payloadJson === "string" ? body.payloadJson.slice(0, MAX_PAYLOAD_BYTES) : "{}",
          originUpdatedAt: new Date().toISOString(),
          cachedAtIso: new Date().toISOString(),
          edgeColo,
          cacheStatus: "WARMED",
          ttlSeconds,
        });

        const cacheableResp = new Response(cachedPayload, {
          status: 200,
          headers: {
            "Content-Type": "application/json; charset=utf-8",
            "Cache-Control": `public, max-age=${ttlSeconds}`,
            "X-LHSE-Edge-Colo": edgeColo,
          },
        });
        ctx.waitUntil(cache.put(cacheReq, cacheableResp));
        if (env.LHSE_EDGE_KV) {
          ctx.waitUntil(
            env.LHSE_EDGE_KV.put(buildKvKey(verified.uid, moduleKey), cachedPayload, {
              expirationTtl: Math.max(60, ttlSeconds),
            })
          );
        }

        return jsonResponse(
          {
            warmed: true,
            moduleKey,
            edgeColo,
            ttlSeconds,
            warmedAtIso: new Date().toISOString(),
          },
          200,
          { ...baseHeaders, "Cache-Control": "private, no-store", "X-LHSE-Edge-Cache": "WARMED" }
        );
      }
    }

    return jsonResponse(
      { error: "NOT_FOUND", message: "Unknown Cloudflare Edge Proxy route." },
      404,
      baseHeaders
    );
  },
};
