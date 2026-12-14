package com.example.data

import android.os.SystemClock
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.Locale
import java.util.concurrent.TimeUnit

class CloudflareEdgeNotConfiguredException(
    message: String = "Configure CLOUDFLARE_WORKER_BASE_URL in AI Studio Secrets after deploying /cloudflare-worker."
) : IllegalStateException(message)

@JsonClass(generateAdapter = false)
data class EdgeHealthDto(
    val status: String = "UNKNOWN",
    val service: String = "",
    val edgeColo: String = "EDGE",
    val edgeCountry: String = "GLOBAL",
    val firebaseProjectId: String = "",
    val firestoreDatabaseId: String = "",
    val defaultEdgeTtlSeconds: Int = 120,
    val kvBound: Boolean = false,
    val serverTimeIso: String = ""
)

@JsonClass(generateAdapter = false)
data class EdgeAuthVerifyDto(
    val verified: Boolean = false,
    val uid: String = "",
    val email: String? = null,
    val emailVerified: Boolean = false,
    val issuer: String = "",
    val expiresAtEpochSec: Long = 0L,
    val edgeColo: String = "EDGE",
    val edgeCountry: String = "GLOBAL",
    val verifiedAtIso: String = ""
)

@JsonClass(generateAdapter = false)
data class EdgeCachedModuleDto(
    val moduleKey: String = "",
    val moduleNumber: Int = 0,
    val moduleTitle: String = "",
    val recordCount: Int = 0,
    val revision: Int = 1,
    val lastAction: String = "",
    val payloadJson: String = "{}",
    val originUpdatedAt: String = "",
    val cachedAtIso: String = "",
    val edgeColo: String = "EDGE",
    val cacheStatus: String = "MISS",
    val ttlSeconds: Int = 120
)

@JsonClass(generateAdapter = false)
data class EdgeWarmRequestDto(
    val moduleNumber: Int,
    val moduleTitle: String,
    val recordCount: Int,
    val revision: Int,
    val payloadJson: String
)

@JsonClass(generateAdapter = false)
data class EdgeWarmResponseDto(
    val warmed: Boolean = false,
    val moduleKey: String = "",
    val edgeColo: String = "EDGE",
    val ttlSeconds: Int = 120,
    val warmedAtIso: String = ""
)

@JsonClass(generateAdapter = false)
data class EdgePurgeRequestDto(
    val moduleKey: String? = null
)

@JsonClass(generateAdapter = false)
data class EdgePurgeResponseDto(
    val purged: Boolean = false,
    val scope: String = "ALL_19_MODULES",
    val purgedEntries: Int = 0,
    val evaluatedKeys: Int = 0,
    val edgeColo: String = "EDGE",
    val purgedAtIso: String = ""
)

data class EdgeHealthResult(
    val dto: EdgeHealthDto,
    val latencyMs: Long,
    val cfRay: String,
    val httpStatus: Int
)

data class EdgeAuthProxyResult(
    val dto: EdgeAuthVerifyDto,
    val latencyMs: Long,
    val cfRay: String,
    val tokenRefreshed: Boolean
)

data class EdgeModuleCacheResult(
    val dto: EdgeCachedModuleDto,
    val cacheHeader: String, // HIT, HIT-KV, MISS, BYPASS
    val edgeColo: String,
    val latencyMs: Long,
    val cfRay: String
)

data class EdgePurgeResult(
    val dto: EdgePurgeResponseDto,
    val latencyMs: Long,
    val cfRay: String
)

data class EdgeWarmResult(
    val dto: EdgeWarmResponseDto,
    val latencyMs: Long,
    val cfRay: String
)

enum class CloudflareEdgeConnectionStatus {
    UNCONFIGURED,
    CHECKING,
    CONNECTED,
    AUTH_VERIFIED,
    ERROR
}

data class CloudflareEdgeGatewayState(
    val endpointUrl: String = "",
    val isEndpointConfigured: Boolean = false,
    val endpointValidationReason: String? = null,
    val edgeCacheEnabled: Boolean = true,
    val authProxyEnabled: Boolean = true,
    val edgeTtlSeconds: Int = 120,
    val connectionStatus: CloudflareEdgeConnectionStatus = CloudflareEdgeConnectionStatus.UNCONFIGURED,
    val edgeColo: String = "--",
    val edgeCountry: String = "--",
    val kvBound: Boolean = false,
    val lastCfRay: String = "--",
    val lastLatencyMs: Long? = null,
    val lastVerifiedUid: String? = null,
    val lastVerifiedEmail: String? = null,
    val lastVerifiedAtLabel: String = "Not Verified",
    val lastTokenExpEpochSec: Long? = null,
    val cacheHitCount: Int = 0,
    val cacheMissCount: Int = 0,
    val moduleCacheBadges: Map<EnterpriseModuleKey, String> = emptyMap(),
    val isBusy: Boolean = false,
    val lastActionMessage: String? = null,
    val lastErrorMessage: String? = null
)

interface CloudflareEdgeApiService {
    @GET("v1/health")
    suspend fun getHealth(): Response<EdgeHealthDto>

    @POST("v1/auth/verify")
    suspend fun verifyAuthToken(
        @Header("Authorization") bearerHeader: String
    ): Response<EdgeAuthVerifyDto>

    @GET("v1/edge-cache/modules/{moduleKey}")
    suspend fun getCachedModule(
        @Path("moduleKey") moduleKey: String,
        @Header("Authorization") bearerHeader: String,
        @Header("X-Edge-TTL") ttlSeconds: Int,
        @Header("X-Bypass-Edge-Cache") bypassCache: Boolean
    ): Response<EdgeCachedModuleDto>

    @PUT("v1/edge-cache/modules/{moduleKey}")
    suspend fun warmCachedModule(
        @Path("moduleKey") moduleKey: String,
        @Header("Authorization") bearerHeader: String,
        @Header("X-Edge-TTL") ttlSeconds: Int,
        @Body body: EdgeWarmRequestDto
    ): Response<EdgeWarmResponseDto>

    @POST("v1/edge-cache/purge")
    suspend fun purgeEdgeCache(
        @Header("Authorization") bearerHeader: String,
        @Body body: EdgePurgeRequestDto
    ): Response<EdgePurgeResponseDto>
}

/**
 * Validates the configured Cloudflare Workers base URL to enforce HTTPS-only transport
 * and block loopback, private, link-local, or placeholder endpoints before sending tokens.
 */
object CloudflareEndpointValidator {
    data class ValidationResult(
        val normalizedUrl: String,
        val isConfiguredAndSafe: Boolean,
        val reason: String? = null
    )

    private val PLACEHOLDER_HOSTS = setOf(
        "lhse-edge-proxy.example.workers.dev",
        "example.workers.dev",
        "example.com"
    )

    fun validate(rawUrl: String?): ValidationResult {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            return ValidationResult(
                normalizedUrl = "",
                isConfiguredAndSafe = false,
                reason = "CLOUDFLARE_WORKER_BASE_URL is not set in AI Studio Secrets."
            )
        }
        val parsed = trimmed.toHttpUrlOrNull()
            ?: return ValidationResult(
                normalizedUrl = trimmed,
                isConfiguredAndSafe = false,
                reason = "Invalid Cloudflare Worker URL format."
            )
        if (!parsed.isHttps) {
            return ValidationResult(
                normalizedUrl = trimmed,
                isConfiguredAndSafe = false,
                reason = "Cloudflare Worker endpoint must use HTTPS to protect Firebase Auth tokens."
            )
        }
        val host = parsed.host.lowercase(Locale.US)
        if (host in PLACEHOLDER_HOSTS || host.endsWith(".example.workers.dev") || host.endsWith(".example.com")) {
            return ValidationResult(
                normalizedUrl = trimmed,
                isConfiguredAndSafe = false,
                reason = "Deploy /cloudflare-worker via Wrangler and set CLOUDFLARE_WORKER_BASE_URL in AI Studio Secrets."
            )
        }
        if (isDisallowedInternalHost(host)) {
            return ValidationResult(
                normalizedUrl = trimmed,
                isConfiguredAndSafe = false,
                reason = "Private, loopback, or link-local hosts are blocked for edge authentication proxying."
            )
        }
        val normalized = if (trimmed.endsWith("/")) trimmed else "$trimmed/"
        return ValidationResult(
            normalizedUrl = normalized,
            isConfiguredAndSafe = true,
            reason = null
        )
    }

    private fun isDisallowedInternalHost(host: String): Boolean {
        if (host == "localhost" || host == "::1" || host == "0.0.0.0" || host.endsWith(".local")) {
            return true
        }
        val ipv4Parts = host.split(".")
        if (ipv4Parts.size == 4 && ipv4Parts.all { it.toIntOrNull() in 0..255 }) {
            val a = ipv4Parts[0].toInt()
            val b = ipv4Parts[1].toInt()
            if (a == 127 || a == 10 || a == 0) return true
            if (a == 169 && b == 254) return true
            if (a == 192 && b == 168) return true
            if (a == 172 && b in 16..31) return true
        }
        return false
    }
}

/**
 * Retrofit + OkHttp client layer connecting LHSE Smart Office directly to a deployed
 * Cloudflare Workers edge caching and Firebase Auth proxy backend.
 *
 * Security invariants:
 * - Reads endpoint exclusively from `BuildConfig.CLOUDFLARE_WORKER_BASE_URL`.
 * - Rejects non-HTTPS, placeholder, and private/loopback endpoints.
 * - Disables HTTP redirects on OkHttp so Bearer tokens are never forwarded across domains.
 * - Uses short-lived Firebase Auth ID tokens (`getIdToken`) and never logs credentials.
 */
class CloudflareEdgeRepository(
    private val auth: FirebaseAuth = Firebase.auth,
    rawBaseUrl: String = BuildConfig.CLOUDFLARE_WORKER_BASE_URL
) {
    val endpointValidation: CloudflareEndpointValidator.ValidationResult =
        CloudflareEndpointValidator.validate(rawBaseUrl)

    private val apiService: CloudflareEdgeApiService? by lazy {
        if (!endpointValidation.isConfiguredAndSafe) return@lazy null
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        Retrofit.Builder()
            .baseUrl(endpointValidation.normalizedUrl)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CloudflareEdgeApiService::class.java)
    }

    private fun requireApi(): CloudflareEdgeApiService =
        apiService ?: throw CloudflareEdgeNotConfiguredException(
            endpointValidation.reason ?: "Cloudflare Worker endpoint is not configured."
        )

    private suspend fun requireFirebaseBearerHeader(forceRefresh: Boolean): String {
        val user = auth.currentUser ?: throw IllegalStateException("Sign in with Google before calling Cloudflare Auth Proxy.")
        val tokenResult = user.getIdToken(forceRefresh).await()
        val token = tokenResult.token?.takeIf { it.length > 20 }
            ?: throw IllegalStateException("Unable to acquire Firebase Auth ID token.")
        return "Bearer $token"
    }

    suspend fun checkEdgeHealth(): Result<EdgeHealthResult> = withContext(Dispatchers.IO) {
        try {
            val api = requireApi()
            val startMs = SystemClock.elapsedRealtime()
            val resp = api.getHealth()
            val latencyMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
            val cfRay = resp.headers()["cf-ray"] ?: "EDGE-OK"
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                Result.success(
                    EdgeHealthResult(
                        dto = body,
                        latencyMs = latencyMs,
                        cfRay = cfRay,
                        httpStatus = resp.code()
                    )
                )
            } else {
                Result.failure(IllegalStateException("Edge health probe failed (HTTP ${resp.code()})"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyAuthViaEdgeProxy(forceRefreshToken: Boolean = false): Result<EdgeAuthProxyResult> =
        withContext(Dispatchers.IO) {
            try {
                val api = requireApi()
                val bearer = requireFirebaseBearerHeader(forceRefreshToken)
                val startMs = SystemClock.elapsedRealtime()
                val resp = api.verifyAuthToken(bearer)
                val latencyMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                val cfRay = resp.headers()["cf-ray"] ?: "EDGE-AUTH"
                val body = resp.body()
                if (resp.isSuccessful && body != null && body.verified) {
                    Result.success(
                        EdgeAuthProxyResult(
                            dto = body,
                            latencyMs = latencyMs,
                            cfRay = cfRay,
                            tokenRefreshed = forceRefreshToken
                        )
                    )
                } else {
                    Result.failure(IllegalStateException("Cloudflare Auth Proxy rejected session (HTTP ${resp.code()})"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchModuleViaEdgeCache(
        moduleKey: EnterpriseModuleKey,
        ttlSeconds: Int = 120,
        bypassCache: Boolean = false
    ): Result<EdgeModuleCacheResult> = withContext(Dispatchers.IO) {
        try {
            val api = requireApi()
            val bearer = requireFirebaseBearerHeader(forceRefresh = false)
            val safeTtl = ttlSeconds.coerceIn(10, 3600)
            val startMs = SystemClock.elapsedRealtime()
            val resp = api.getCachedModule(
                moduleKey = moduleKey.name,
                bearerHeader = bearer,
                ttlSeconds = safeTtl,
                bypassCache = bypassCache
            )
            val latencyMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
            val cfRay = resp.headers()["cf-ray"] ?: "EDGE-CACHE"
            val cacheHeader = resp.headers()["X-LHSE-Edge-Cache"] ?: if (bypassCache) "BYPASS" else "MISS"
            val edgeColo = resp.headers()["X-LHSE-Edge-Colo"] ?: "EDGE"
            val body = resp.body()
            when {
                resp.isSuccessful && body != null -> Result.success(
                    EdgeModuleCacheResult(
                        dto = body,
                        cacheHeader = cacheHeader,
                        edgeColo = edgeColo,
                        latencyMs = latencyMs,
                        cfRay = cfRay
                    )
                )
                resp.code() == 403 -> Result.failure(
                    SecurityException("Firestore RBAC denied edge read for ${moduleKey.name} (HTTP 403)")
                )
                resp.code() == 404 -> Result.failure(
                    NoSuchElementException("Module ${moduleKey.name} has not been synced to Firestore yet (HTTP 404)")
                )
                else -> Result.failure(
                    IllegalStateException("Edge cache read failed for ${moduleKey.name} (HTTP ${resp.code()})")
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun warmEdgeCacheForModule(
        moduleKey: EnterpriseModuleKey,
        payloadJson: String,
        revision: Int,
        recordCount: Int,
        ttlSeconds: Int = 120
    ): Result<EdgeWarmResult> = withContext(Dispatchers.IO) {
        try {
            val api = requireApi()
            val bearer = requireFirebaseBearerHeader(forceRefresh = false)
            val safeTtl = ttlSeconds.coerceIn(10, 3600)
            val startMs = SystemClock.elapsedRealtime()
            val resp = api.warmCachedModule(
                moduleKey = moduleKey.name,
                bearerHeader = bearer,
                ttlSeconds = safeTtl,
                body = EdgeWarmRequestDto(
                    moduleNumber = moduleKey.moduleNumber,
                    moduleTitle = moduleKey.titleEn,
                    recordCount = recordCount.coerceAtLeast(0),
                    revision = revision.coerceAtLeast(1),
                    payloadJson = payloadJson.take(262_144)
                )
            )
            val latencyMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
            val cfRay = resp.headers()["cf-ray"] ?: "EDGE-WARM"
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                Result.success(EdgeWarmResult(dto = body, latencyMs = latencyMs, cfRay = cfRay))
            } else {
                Result.failure(IllegalStateException("Edge cache warm failed (HTTP ${resp.code()})"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun purgeEdgeCache(moduleKey: EnterpriseModuleKey? = null): Result<EdgePurgeResult> =
        withContext(Dispatchers.IO) {
            try {
                val api = requireApi()
                val bearer = requireFirebaseBearerHeader(forceRefresh = false)
                val startMs = SystemClock.elapsedRealtime()
                val resp = api.purgeEdgeCache(
                    bearerHeader = bearer,
                    body = EdgePurgeRequestDto(moduleKey = moduleKey?.name)
                )
                val latencyMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                val cfRay = resp.headers()["cf-ray"] ?: "EDGE-PURGE"
                val body = resp.body()
                if (resp.isSuccessful && body != null) {
                    Result.success(EdgePurgeResult(dto = body, latencyMs = latencyMs, cfRay = cfRay))
                } else {
                    Result.failure(IllegalStateException("Edge cache purge failed (HTTP ${resp.code()})"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
