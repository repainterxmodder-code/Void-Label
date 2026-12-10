package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.formatInr
import com.example.ui.theme.VeyloraMonoSm

enum class AuthRedirectReason {
    CHECKOUT,
    ACCOUNT,
    ORDERS,
    GENERAL
}

private enum class AuthEntryMode(val tabLabel: String) {
    SIGN_UP("CREATE ACCOUNT"),
    LOG_IN("LOG IN")
}

@Composable
fun AuthScreen(
    reason: AuthRedirectReason = AuthRedirectReason.GENERAL,
    preservedBagCount: Int = 0,
    preservedBagTotalInr: Double? = null,
    onAuthSuccess: () -> Unit,
    onContinueAsGuest: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var entryMode by remember(reason) {
        mutableStateOf(
            if (reason == AuthRedirectReason.CHECKOUT) AuthEntryMode.SIGN_UP else AuthEntryMode.LOG_IN
        )
    }

    if (onContinueAsGuest != null) {
        BackHandler {
            onContinueAsGuest()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isWide = maxWidth >= 760.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Editorial Top Wordmark Bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    if (onContinueAsGuest != null) {
                        IconButton(
                            onClick = onContinueAsGuest,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .testTag("auth_back_to_store_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Return to store"
                            )
                        }
                    }
                    Text(
                        text = "THE VOID LABEL",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            Box(
                modifier = Modifier
                    .widthIn(max = 1120.dp)
                    .fillMaxWidth()
                    .padding(horizontal = if (isWide) 40.dp else 20.dp, vertical = 28.dp)
            ) {
                if (isWide) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(40.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AuthCampaignHero(modifier = Modifier.weight(1.1f))
                        AuthActionPanel(
                            reason = reason,
                            entryMode = entryMode,
                            onSelectMode = { entryMode = it },
                            preservedBagCount = preservedBagCount,
                            preservedBagTotalInr = preservedBagTotalInr,
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            onGoogleSignIn = {
                                isLoading = true
                                errorMessage = null
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    }
                                )
                            },
                            onContinueAsGuest = onContinueAsGuest,
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AuthCampaignHero(modifier = Modifier.fillMaxWidth())
                        AuthActionPanel(
                            reason = reason,
                            entryMode = entryMode,
                            onSelectMode = { entryMode = it },
                            preservedBagCount = preservedBagCount,
                            preservedBagTotalInr = preservedBagTotalInr,
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            onGoogleSignIn = {
                                isLoading = true
                                errorMessage = null
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    }
                                )
                            },
                            onContinueAsGuest = onContinueAsGuest,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthCampaignHero(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(16f / 10f)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_void_hero_campaign_1796744163472),
            contentDescription = "THE VOID LABEL campaign editorial",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun AuthActionPanel(
    reason: AuthRedirectReason,
    entryMode: AuthEntryMode,
    onSelectMode: (AuthEntryMode) -> Unit,
    preservedBagCount: Int,
    preservedBagTotalInr: Double?,
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleSignIn: () -> Unit,
    onContinueAsGuest: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = when (reason) {
                    AuthRedirectReason.CHECKOUT -> "CHECKOUT SIGNUP / LOGIN REQUIRED"
                    AuthRedirectReason.ORDERS -> "ORDER HISTORY ACCESS"
                    AuthRedirectReason.ACCOUNT -> "CUSTOMER ACCOUNT"
                    AuthRedirectReason.GENERAL -> "MEMBER ACCESS · INDIA"
                },
                style = VeyloraMonoSm,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = when (reason) {
                    AuthRedirectReason.CHECKOUT -> "COMPLETE YOUR ACCOUNT TO CHECKOUT."
                    AuthRedirectReason.ORDERS -> "SIGN IN TO VIEW YOUR ORDERS."
                    AuthRedirectReason.ACCOUNT -> "SIGN IN OR CREATE AN ACCOUNT."
                    AuthRedirectReason.GENERAL -> "BUILT FOR THE UNSEEN."
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (reason == AuthRedirectReason.CHECKOUT && preservedBagCount > 0) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            val totalSuffix = preservedBagTotalInr?.let { " · ${formatInr(it)}" }.orEmpty()
                            Text(
                                text = "BAG PRESERVED · $preservedBagCount ITEM(S)$totalSuffix",
                                style = VeyloraMonoSm,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Your products, quantities, sizes, colours, and promo codes will return directly to checkout.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // New Customer vs Existing Customer Switcher
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AuthEntryMode.entries.forEach { mode ->
                    val selected = entryMode == mode
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                            .clickable { onSelectMode(mode) }
                            .padding(vertical = 12.dp)
                            .testTag("auth_mode_${mode.name}")
                    ) {
                        Text(
                            text = mode.tabLabel,
                            style = VeyloraMonoSm,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = when {
                    entryMode == AuthEntryMode.SIGN_UP && reason == AuthRedirectReason.CHECKOUT ->
                        "New to THE VOID LABEL? Create your customer account instantly with Google to enter delivery details and return straight to checkout."
                    entryMode == AuthEntryMode.SIGN_UP ->
                        "Create a new customer profile with Google to save Indian delivery addresses and receive real-time order tracking."
                    reason == AuthRedirectReason.CHECKOUT ->
                        "Already have an account? Log in with Google to restore saved addresses, keep your preserved bag, and complete checkout."
                    else ->
                        "Log in with Google to view your personal order history, tracking timelines, and saved Indian shipping addresses."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onGoogleSignIn,
                enabled = !isLoading,
                shape = MaterialTheme.shapes.extraSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("AUTHENTICATING...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    val cta = when (entryMode) {
                        AuthEntryMode.SIGN_UP -> "CREATE ACCOUNT WITH GOOGLE"
                        AuthEntryMode.LOG_IN -> "LOG IN WITH GOOGLE"
                    }
                    Text(cta, style = MaterialTheme.typography.labelLarge)
                }
            }

            if (onContinueAsGuest != null) {
                OutlinedButton(
                    onClick = onContinueAsGuest,
                    enabled = !isLoading,
                    shape = MaterialTheme.shapes.extraSmall,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("continue_as_guest_button")
                ) {
                    Text(
                        text = if (reason == AuthRedirectReason.CHECKOUT) "RETURN TO SHOPPING BAG" else "CONTINUE BROWSING AS GUEST",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("auth_error_text")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "SUPPORTED AUTHENTICATION",
                style = VeyloraMonoSm,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Google Sign-In is active via Jetpack Credential Manager for both new account creation and returning member login. Email/Password registration requires enabling that provider in Firebase Console.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
