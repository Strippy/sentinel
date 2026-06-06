package com.sentinel

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.sentinel.payment.B2BPaymentViewModel
import com.sentinel.ui.screens.*
import com.sentinel.ui.theme.SentinelColors
import com.sentinel.ui.theme.SentinelTheme
import com.sentinel.viewmodel.SentinelViewModel
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import dagger.hilt.android.AndroidEntryPoint

// ─── Navigation routes ────────────────────────────────────────────────────────

private object Routes {
    const val CONSENT   = "consent"
    const val DASHBOARD = "dashboard"
    const val LEDGER    = "ledger"
    const val PAYMENT   = "payment"
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // ─── ViewModels ───────────────────────────────────────────────────────────

    private val sentinelVm: SentinelViewModel by viewModels()

    // ─── VPN permission launcher ──────────────────────────────────────────────

    private val vpnPermLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) sentinelVm.startVpn()
        }

    // ─── Stripe PaymentSheet ──────────────────────────────────────────────────

    private lateinit var paymentSheet: PaymentSheet
    private var pendingPaymentVm: B2BPaymentViewModel? = null

    // ─────────────────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialise Stripe — publishable key from BuildConfig
        PaymentConfiguration.init(applicationContext, BuildConfig.STRIPE_PUBLISHABLE_KEY)

        // Initialise PaymentSheet — result is delivered to this callback
        paymentSheet = PaymentSheet(this, ::onPaymentSheetResult)

        setContent {
            SentinelTheme {
                SentinelApp(
                    sentinelVm        = sentinelVm,
                    onRequestVpn      = ::requestVpnPermission,
                    onLaunchPaySheet  = ::launchPaymentSheet,
                    onCapturePayVm    = { vm -> pendingPaymentVm = vm },
                )
            }
        }
    }

    // ─── VPN permission request ───────────────────────────────────────────────

    private fun requestVpnPermission() {
        val intent = VpnService.prepare(this)
        if (intent != null) {
            vpnPermLauncher.launch(intent)
        } else {
            sentinelVm.startVpn()   // Already granted
        }
    }

    // ─── Stripe PaymentSheet launch ───────────────────────────────────────────

    private fun launchPaymentSheet(clientSecret: String) {
        val config = PaymentSheet.Configuration(
            merchantDisplayName = "Sentinel Data",
            allowsDelayedPaymentMethods = false,
        )
        paymentSheet.presentWithPaymentIntent(clientSecret, config)
    }

    private fun onPaymentSheetResult(result: PaymentSheetResult) {
        pendingPaymentVm?.onPaymentSheetResult(result)
    }
}

// ─── App composable with navigation ──────────────────────────────────────────

@Composable
private fun SentinelApp(
    sentinelVm:       SentinelViewModel,
    onRequestVpn:     () -> Unit,
    onLaunchPaySheet: (String) -> Unit,
    onCapturePayVm:   (B2BPaymentViewModel) -> Unit,
) {
    val navController    = rememberNavController()
    val currentBackEntry by navController.currentBackStackEntryAsState()
    val currentRoute     = currentBackEntry?.destination?.route

    val startDestination = if (sentinelVm.isConsented) Routes.DASHBOARD else Routes.CONSENT

    Scaffold(
        containerColor = SentinelColors.Void,
        bottomBar = {
            if (currentRoute in listOf(Routes.DASHBOARD, Routes.LEDGER, Routes.PAYMENT)) {
                SentinelBottomBar(
                    currentRoute  = currentRoute,
                    onNavigate    = { route -> navController.navigate(route) {
                        popUpTo(Routes.DASHBOARD) { saveState = true }
                        launchSingleTop = true
                        restoreState    = true
                    }},
                )
            }
        }
    ) { padding ->
        NavHost(
            navController    = navController,
            startDestination = startDestination,
            modifier         = Modifier.padding(padding),
        ) {
            // ── Consent ──
            composable(Routes.CONSENT) {
                ConsentScreen(
                    onConsent = {
                        sentinelVm.recordConsent()
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.CONSENT) { inclusive = true }
                        }
                    },
                    onDecline = { /* User chose not to consent — app stays on consent screen */ },
                )
            }

            // ── Dashboard ──
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    viewModel           = sentinelVm,
                    onNavigateToLedger  = { navController.navigate(Routes.LEDGER) },
                )
            }

            // ── Ledger ──
            composable(Routes.LEDGER) {
                LedgerScreen(viewModel = sentinelVm)
            }

            // ── B2B Payment ──
            composable(Routes.PAYMENT) {
                val payVm: B2BPaymentViewModel = viewModel()
                onCapturePayVm(payVm)  // give Activity a reference for the PaymentSheet callback
                B2BPaymentScreen(
                    viewModel            = payVm,
                    onLaunchPaymentSheet = onLaunchPaySheet,
                )
            }
        }
    }
}

// ─── Bottom nav ───────────────────────────────────────────────────────────────

@Composable
private fun SentinelBottomBar(
    currentRoute: String?,
    onNavigate:   (String) -> Unit,
) {
    NavigationBar(
        containerColor = SentinelColors.Surface,
        tonalElevation = 0.dp,
    ) {
        listOf(
            Triple(Routes.DASHBOARD, Icons.Filled.Dashboard,         "Dashboard"),
            Triple(Routes.LEDGER,    Icons.Filled.ReceiptLong,       "Ledger"),
            Triple(Routes.PAYMENT,   Icons.Filled.BusinessCenter,    "Purchase"),
        ).forEach { (route, icon, label) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick  = { onNavigate(route) },
                icon     = { Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp)) },
                label    = { Text(label, style = MaterialTheme.typography.labelSmall) },
                colors   = NavigationBarItemDefaults.colors(
                    selectedIconColor   = SentinelColors.Mint,
                    selectedTextColor   = SentinelColors.Mint,
                    unselectedIconColor = SentinelColors.TextDim,
                    unselectedTextColor = SentinelColors.TextDim,
                    indicatorColor      = SentinelColors.Mint.copy(alpha = 0.12f),
                ),
            )
        }
    }
}
