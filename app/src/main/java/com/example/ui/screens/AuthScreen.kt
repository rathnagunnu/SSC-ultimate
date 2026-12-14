package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.LocalizedText
import com.example.ui.components.AmbientGlassBackground
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.theme.LocalGlassPalette
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

suspend fun performFirebaseSignOut(context: Context) = withContext(NonCancellable) {
    try {
        CredentialManager.create(context)
            .clearCredentialState(ClearCredentialStateRequest())
    } catch (e: Exception) {
        Log.w("Auth", "Could not clear credential state cleanly: ${e.message}")
    }
    Firebase.auth.signOut()
}

@Composable
fun AuthScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val glass = LocalGlassPalette.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val webClientId = remember(context) {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId != 0) context.getString(resId) else ""
    }

    suspend fun handleGoogleCredential(idToken: String) {
        val firebaseCred = GoogleAuthProvider.getCredential(idToken, null)
        Firebase.auth.signInWithCredential(firebaseCred).await()
    }

    // Separate silent auto-sign-in attempt on launch (GetGoogleIdOption only)
    LaunchedEffect(Unit) {
        if (activity == null || webClientId.isBlank()) return@LaunchedEffect
        try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val cred = result.credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                isLoading = true
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                handleGoogleCredential(googleCred.idToken)
            }
        } catch (_: NoCredentialException) {
            // No previously authorized Google account; wait for explicit button tap.
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Silent Google Sign-In dismissed: ${e.message}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "Silent auto sign-in skipped: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    fun launchInteractiveGoogleSignIn() {
        if (activity == null) {
            errorMessage = "Unable to access Activity context for Google Sign-In."
            return
        }
        if (webClientId.isBlank()) {
            errorMessage = "Google Sign-In client configuration is missing in google-services.json."
            return
        }
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(signInOption)
                    .build()
                val result = credentialManager.getCredential(activity, request)
                val cred = result.credential
                if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                    handleGoogleCredential(googleCred.idToken)
                } else {
                    errorMessage = "Unexpected credential response from Google Sign-In."
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google Sign-In cancelled by user: ${e.message}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Google Sign-In failed", e)
                errorMessage = e.localizedMessage ?: "Google Sign-In failed. Please try again."
            } finally {
                isLoading = false
            }
        }
    }

    val headline = LocalizedText(
        en = "SSC CGL Ultimate",
        te = "SSC CGL అల్టిమేట్",
        hi = "SSC CGL अल्टीमेट"
    )
    val subtitle = LocalizedText(
        en = "Sign in with Google to unlock live Gemini AI Tutoring, Vision Math Solver, Voice Practice, and encrypted Cloud Progress Sync — 100% Free Forever.",
        te = "లైవ్ Gemini AI ట్యూటర్, ఫోటో మ్యాథ్ సాల్వర్, వాయిస్ ప్రాక్టీస్ మరియు క్లౌడ్ సింక్ కోసం Google తో సైన్ ఇన్ చేయండి — 100% ఉచితం.",
        hi = "लाइव Gemini AI ट्यूटर, फोटो मैथ सॉल्वर, वॉयस अभ्यास और क्लाउड सिंक के लिए Google से साइन इन करें — 100% निःशुल्क।"
    )
    val signInCta = LocalizedText(
        en = "Continue with Google",
        te = "Google తో కొనసాగండి",
        hi = "Google के साथ जारी रखें"
    )

    AmbientGlassBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GlassBadge(
                    text = "100% Free • Firebase Cloud + Live Gemini AI",
                    color = glass.success,
                    icon = Icons.Rounded.VerifiedUser
                )

                Image(
                    painter = painterResource(id = R.drawable.img_onboarding_crest_1797250669022),
                    contentDescription = "SSC CGL Ultimate Crest",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(24.dp))
                )

                Text(
                    text = headline.get(selectedLanguage),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = subtitle.get(selectedLanguage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Multilingual Switcher
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AppLanguage.entries.forEach { lang ->
                        GlassFilterChip(
                            label = lang.nativeName,
                            selected = selectedLanguage == lang,
                            onClick = { onSelectLanguage(lang) },
                            modifier = Modifier.weight(1f),
                            testTag = "auth_lang_${lang.code}"
                        )
                    }
                }

                GlassCard(elevated = true, accentBorder = MaterialTheme.colorScheme.primary) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = glass.cyan)
                            Text(
                                text = "Live Gemini AI Tutor, Vision Math Solver & Voice Coach",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = glass.success)
                            Text(
                                text = "Cross-Device Cloud Firestore Sync + Offline SQLite Backup",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.danger,
                                modifier = Modifier.testTag("auth_error_text")
                            )
                        }

                        Button(
                            onClick = { launchInteractiveGoogleSignIn() },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(Icons.Rounded.Login, contentDescription = null)
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = signInCta.get(selectedLanguage),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = "Secured by Firebase Authentication (Google Sign-In) & App Check. No ads, no subscriptions, zero locked features.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
