package com.example.ui.screens

import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.theme.*
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Reactive FirebaseAuth user stream for Compose auth-gating.
 */
internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

/**
 * Attempts silent Google Sign-In for returning users via Jetpack Credential Manager.
 * Uses a single GetGoogleIdOption per request.
 */
internal suspend fun attemptAutoSignIn(context: Context): Boolean {
    val webClientId = context.getString(R.string.default_web_client_id)
    if (webClientId.isBlank()) return false
    val credentialManager = CredentialManager.create(context)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setServerClientId(webClientId)
        .setFilterByAuthorizedAccounts(true)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    return try {
        val result = credentialManager.getCredential(context, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            Firebase.auth.signInWithCredential(
                GoogleAuthProvider.getCredential(idToken, null)
            ).await()
            true
        } else {
            false
        }
    } catch (_: NoCredentialException) {
        false
    } catch (_: GetCredentialCancellationException) {
        false
    } catch (e: Exception) {
        Log.w("Auth", "Silent auto sign-in skipped: ${e.message}")
        false
    }
}

/**
 * Interactive Google Sign-In triggered by the user tapping "Sign in with Google".
 * Uses a single GetSignInWithGoogleOption per request.
 */
internal suspend fun performGoogleSignIn(context: Context): Result<Unit> {
    val webClientId = context.getString(R.string.default_web_client_id)
    if (webClientId.isBlank()) {
        return Result.failure(IllegalStateException("Google Sign-In client ID is missing from configuration."))
    }
    val credentialManager = CredentialManager.create(context)
    val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    return try {
        val result = credentialManager.getCredential(context, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            Firebase.auth.signInWithCredential(
                GoogleAuthProvider.getCredential(idToken, null)
            ).await()
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException("Unexpected credential type received."))
        }
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "User cancelled Google Sign-In", e)
        Result.failure(e)
    } catch (e: GetCredentialException) {
        Log.e("Auth", "Google Sign-In failed: ${e.errorMessage}", e)
        Result.failure(e)
    } catch (e: Exception) {
        Log.e("Auth", "Firebase Google auth failed", e)
        Result.failure(e)
    }
}

/**
 * Signs out of both Jetpack Credential Manager and Firebase Auth safely inside NonCancellable
 * so exiting composition cannot interrupt credential clearing.
 */
internal suspend fun signOutFromGoogle(context: Context) {
    withContext(NonCancellable) {
        runCatching {
            CredentialManager.create(context)
                .clearCredentialState(ClearCredentialStateRequest())
        }.onFailure {
            Log.w("Auth", "Credential Manager clear state warning: ${it.message}")
        }
        Firebase.auth.signOut()
    }
}

/**
 * Enterprise Google Sign-In Authentication Gate for LHSE Smart Office.
 * Gates all Firestore-backed workspace screens until a real Google session is verified.
 */
@Composable
fun GoogleAuthGateScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var isCheckingSilent by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(context)
        isCheckingSilent = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SovereignNavyDeep, SovereignNavy, Color(0xFF0A223D))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar with Sovereign badge & language toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SovereignGoldBright.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, SovereignGoldBright.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = SovereignGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.LO) "CLOUD FIRESTORE ພ້ອມໃຊ້ງານ" else "FIREBASE CLOUD READY",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = onToggleLanguage,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("auth_gate_language_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Translate,
                        contentDescription = stringResource(R.string.cd_language_switch),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.EN) "ພາສາລາວ" else "English",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Official LHSE Circular Emblem & Title
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(2.5.dp, SovereignGoldBright),
                shadowElevation = 6.dp,
                modifier = Modifier.size(104.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_lhse_official_logo_1796970305696),
                    contentDescription = stringResource(R.string.cd_lhse_emblem),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Fit
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "LHSE SMART-OFFICE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (language == AppLanguage.LO) {
                        "ລັດວິສາຫະກິດຖືຮຸ້ນລາວ • ລະບົບບໍລິຫານສຳນັກງານອັດສະລິຍະ"
                    } else {
                        "LAO HOLDING STATE ENTERPRISE • Digital Workplace"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = SovereignGoldBright,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }

            // Authentication Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SovereignNavy.copy(alpha = 0.1f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = SovereignNavy
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (language == AppLanguage.LO) "ຢືນຢັນຕົວຕົນຜ່ານ Google SSO" else "Google Enterprise Sign-In",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (language == AppLanguage.LO) {
                                    "ເຊື່ອມຕໍ່ຖານຂໍ້ມູນ Firebase Firestore ແບບ Real-Time"
                                } else {
                                    "Real-time Firebase Firestore cloud persistence & audit trail"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Security highlights
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AuthFeatureRow(
                            icon = Icons.Filled.Security,
                            text = if (language == AppLanguage.LO) {
                                "Zero-Trust Firestore Rules ແຍກສິດຂໍ້ມູນຕາມບັນຊີຜູ້ໃຊ້"
                            } else {
                                "Zero-Trust Firestore Rules scoped strictly per authenticated user"
                            }
                        )
                        AuthFeatureRow(
                            icon = Icons.Filled.Sync,
                            text = if (language == AppLanguage.LO) {
                                "ຊິງຄ໌ຂໍ້ມູນ ໂປຣໄຟລ໌, ການອະນຸມັດ, ໜ້າວຽກ ແລະ Audit Log ອັດຕະໂນມັດ"
                            } else {
                                "Live cloud sync for Workspace Profile, Approvals, Tasks & Immutable Audit Trail"
                            }
                        )
                        AuthFeatureRow(
                            icon = Icons.Filled.Apps,
                            text = if (language == AppLanguage.LO) {
                                "ເຂົ້າເຖິງຄົບທັງ 19 ໂມດູນ ແລະ ແຜນແມ່ບົດ Phase 0 (A–R)"
                            } else {
                                "Full access to all 19 Enterprise Modules & Phase 0 Blueprint (A–R)"
                            }
                        )
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (isLoading) return@Button
                            isLoading = true
                            errorMessage = null
                            scope.launch {
                                val res = performGoogleSignIn(context)
                                res.onFailure { err ->
                                    isLoading = false
                                    if (err !is GetCredentialCancellationException) {
                                        errorMessage = if (language == AppLanguage.LO) {
                                            "ເຂົ້າສູ່ລະບົບ Google ບໍ່ສຳເລັດ: ${err.localizedMessage ?: "ກະລຸນາລອງໃໝ່"}"
                                        } else {
                                            "Google Sign-In failed: ${err.localizedMessage ?: "Please try again."}"
                                        }
                                    }
                                }
                                res.onSuccess {
                                    isLoading = false
                                }
                            }
                        },
                        enabled = !isLoading && !isCheckingSilent,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading || isCheckingSilent) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                                color = SovereignGoldBright
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = if (language == AppLanguage.LO) "ກຳລັງກວດສອບບັນຊີ Google..." else "Verifying Google session...",
                                style = MaterialTheme.typography.titleSmall
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Login,
                                contentDescription = null,
                                tint = SovereignGoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(
                                    if (language == AppLanguage.LO) R.string.auth_sign_in_google_lo
                                    else R.string.auth_sign_in_google_en
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Text(
                text = if (language == AppLanguage.LO) {
                    "ປ້ອງກັນດ້ວຍ Firebase Authentication & Cloud Firestore TLS 1.3"
                } else {
                    "Secured by Firebase Authentication & Cloud Firestore TLS 1.3"
                },
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EmeraldOperational,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
