package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.AppSettings
import com.example.ui.theme.AuthDeepBlueBorder
import com.example.ui.theme.AuthDeepBlueBottom
import com.example.ui.theme.AuthDeepBlueGlow
import com.example.ui.theme.AuthDeepBlueMid
import com.example.ui.theme.AuthDeepBlueSurface
import com.example.ui.theme.AuthDeepBlueTop
import com.example.ui.theme.AuthOnDeepBlueBrand
import com.example.ui.theme.AuthOnDeepBluePrimary
import com.example.ui.theme.AuthOnDeepBlueSecondary
import com.example.ui.theme.Tactile3dIconTile
import com.example.ui.theme.VividTone
import com.example.ui.theme.fluentCardBorder
import com.example.ui.theme.fluentCardContainerColor
import com.example.ui.theme.fluentCardShape
import com.example.ui.theme.fluentControlShape
import com.example.ui.theme.isDarkAppTheme
import com.example.ui.theme.vividPaletteFor
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Gagal membuka Google Sign-In karena Activity tidak ditemukan.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Konfigurasi Google Sign-In belum tersedia (default_web_client_id).")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Jenis kredensial tidak sesuai.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Gagal masuk dengan Google.")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    val buttonShape = fluentControlShape(defaultRadius = 16.dp, fluentRadius = 6.dp)
    val palette = vividPaletteFor(VividTone.EMERALD)

    Button(
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false },
            )
        },
        enabled = !isLoading,
        shape = buttonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = palette.onAccent,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = palette.onAccent.copy(alpha = 0.72f),
        ),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.58f),
                    Color.White.copy(alpha = 0.14f),
                    Color.Black.copy(alpha = 0.36f),
                ),
            ),
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 10.dp,
            pressedElevation = 4.dp,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(
                elevation = 10.dp,
                shape = buttonShape,
                clip = false,
                ambientColor = palette.glow.copy(alpha = 0.52f),
                spotColor = palette.glow.copy(alpha = 0.68f),
            )
            .clip(buttonShape)
            .background(
                brush = Brush.verticalGradient(listOf(palette.top, palette.mid, palette.bottom)),
                shape = buttonShape,
            )
            .testTag("google_sign_in_button"),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = palette.onAccent,
                strokeWidth = 2.5.dp,
            )
            Spacer(Modifier.width(12.dp))
            Text("Menghubungkan...", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Login,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.sign_in_google),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun AuthScreen(
    settings: AppSettings = AppSettings(),
    onAuthSuccess: () -> Unit,
    onUseOfflineMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        AuthDeepBlueTop,
                        AuthDeepBlueMid,
                        AuthDeepBlueBottom,
                        AuthDeepBlueTop,
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuthDeepBlueGlow.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.22f),
                    radius = size.minDimension * 0.75f,
                ),
                radius = size.minDimension * 0.75f,
                center = Offset(size.width * 0.78f, size.height * 0.22f),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center,
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Tactile3dIconTile(
                    tone = VividTone.AMBER,
                    size = 44.dp,
                    shape = RoundedCornerShape(14.dp),
                    elevation = 8.dp,
                    iconRes = R.drawable.ic_flat_brand_box,
                    iconSize = 26.dp,
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = AuthOnDeepBlueBrand,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(20.dp))

            val heroShape = fluentCardShape(defaultRadius = 24.dp)
            Card(
                shape = heroShape,
                colors = CardDefaults.cardColors(
                    containerColor = AuthDeepBlueSurface,
                ),
                border = BorderStroke(
                    width = 1.4.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.45f),
                            AuthDeepBlueBorder.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.55f),
                        ),
                    ),
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = heroShape,
                        clip = false,
                        ambientColor = AuthDeepBlueGlow.copy(alpha = 0.55f),
                        spotColor = AuthDeepBlueGlow.copy(alpha = 0.70f),
                    )
                    .clip(heroShape),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_auth_hero),
                    contentDescription = "Ilustrasi grafik analitik StokKu",
                    contentScale = ContentScale.Crop,
                    alignment = BiasAlignment(0f, 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(heroShape),
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.auth_tagline),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = AuthOnDeepBluePrimary,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.auth_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = AuthOnDeepBlueSecondary,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(20.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                AuthFeatureRow(
                    tone = VividTone.ROYAL_BLUE,
                    iconRes = R.drawable.ic_flat_catalog,
                    title = "Katalog & Pelacakan SKU",
                    subtitle = "Catat harga, SKU, dan stok minimum tiap produk.",
                )
                AuthFeatureRow(
                    tone = VividTone.AMBER,
                    iconRes = R.drawable.ic_flat_warning,
                    title = "Peringatan Stok Menipis",
                    subtitle = "Deteksi barang yang perlu segera di-restok otomatis.",
                )
                AuthFeatureRow(
                    tone = VividTone.OCEAN,
                    iconRes = R.drawable.ic_flat_cloud_sync,
                    title = "Sinkronisasi Cloud Aman",
                    subtitle = "Riwayat masuk-keluar barang tersimpan per akun Google.",
                )
            }

            Spacer(Modifier.height(24.dp))

            AnimatedVisibility(visible = errorMessage != null) {
                val errorShape = fluentCardShape(defaultRadius = 14.dp, fluentRadius = 8.dp)
                val isDark = isDarkAppTheme()
                Surface(
                    shape = errorShape,
                    color = if (isDark) {
                        fluentCardContainerColor(MaterialTheme.colorScheme.surfaceContainerHigh)
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    border = if (isDark) {
                        androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f))
                    } else {
                        fluentCardBorder()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .clip(errorShape),
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDark) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        },
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            GoogleSignInButton(
                onAuthSuccess = {
                    errorMessage = null
                    onAuthSuccess()
                },
                onAuthError = { msg -> errorMessage = msg },
            )

            Spacer(Modifier.height(12.dp))

            val offlineBtnShape = fluentControlShape(defaultRadius = 16.dp, fluentRadius = 6.dp)
            OutlinedButton(
                onClick = onUseOfflineMode,
                shape = offlineBtnShape,
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.38f),
                            AuthDeepBlueBorder.copy(alpha = 0.28f),
                            Color.Black.copy(alpha = 0.45f),
                        ),
                    ),
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = AuthOnDeepBluePrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = offlineBtnShape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.55f),
                        spotColor = AuthDeepBlueGlow.copy(alpha = 0.35f),
                    )
                    .clip(offlineBtnShape)
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                lerp(AuthDeepBlueSurface, Color.White, 0.08f),
                                AuthDeepBlueSurface,
                                lerp(AuthDeepBlueSurface, Color.Black, 0.18f),
                            ),
                        ),
                        shape = offlineBtnShape,
                    )
                    .testTag("offline_mode_button"),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_flat_cloud_off),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.use_offline_mode),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Mode offline menyimpan data langsung di perangkat dan dapat disinkronkan ke cloud kapan saja.",
                style = MaterialTheme.typography.bodySmall,
                color = AuthOnDeepBlueSecondary,
            )
        }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    tone: VividTone,
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Tactile3dIconTile(
            tone = tone,
            size = 44.dp,
            shape = CircleShape,
            elevation = 8.dp,
            iconRes = iconRes,
            iconSize = 22.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = AuthOnDeepBluePrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = AuthOnDeepBlueSecondary,
            )
        }
    }
}
