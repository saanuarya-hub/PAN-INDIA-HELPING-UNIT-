package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.t
import com.example.ui.components.HelpContactDialog
import com.example.ui.components.PrivacyAndTermsDialog
import com.example.ui.viewmodel.PihuViewModel

object PihuRoutes {
    const val HOME = "home"
    const val MEMBER = "member"
    const val VMG = "vmg"
    const val MARKET = "market"
    const val ADMIN = "admin"
}

private data class PihuTab(
    val route: String,
    val labelEn: String,
    val labelHi: String,
    val icon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PihuShell(
    viewModel: PihuViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val lang by viewModel.language.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val cart by viewModel.cart.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val selectedVmgId by viewModel.selectedVmgId.collectAsStateWithLifecycle()

    val myRegistrationsState by viewModel.myRegistrations.collectAsStateWithLifecycle()
    val adminRegistrationsState by viewModel.adminRegistrations.collectAsStateWithLifecycle()
    val vmgsState by viewModel.vmgs.collectAsStateWithLifecycle()
    val meetingsState by viewModel.selectedVmgMeetings.collectAsStateWithLifecycle()
    val productsState by viewModel.products.collectAsStateWithLifecycle()
    val sellersState by viewModel.sellers.collectAsStateWithLifecycle()
    val ordersState by viewModel.orders.collectAsStateWithLifecycle()
    val enquiriesState by viewModel.enquiries.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcements.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsers.collectAsStateWithLifecycle()
    val activityLogsState by viewModel.activityLogs.collectAsStateWithLifecycle()

    var showCartSheet by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val tabs = remember(currentRole.isStaff) {
        listOf(
            PihuTab(PihuRoutes.HOME, "Home", "होम", Icons.Default.Home, "nav_home"),
            PihuTab(PihuRoutes.MEMBER, "Member", "सदस्य", Icons.Default.Badge, "nav_member"),
            PihuTab(PihuRoutes.VMG, "VMG", "समूह", Icons.Default.Groups, "nav_vmg"),
            PihuTab(PihuRoutes.MARKET, "Market", "बाज़ार", Icons.Default.Storefront, "nav_market"),
            PihuTab(
                PihuRoutes.ADMIN,
                if (currentRole.isStaff) "Admin" else "Account",
                if (currentRole.isStaff) "प्रशासन" else "खाता",
                Icons.Default.AdminPanelSettings,
                "nav_admin"
            )
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: PihuRoutes.HOME
    val totalCartItems = cart.sumOf { it.quantity }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWide) {
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Spacer(Modifier.size(8.dp))
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = lang.t(tab.labelEn, tab.labelHi)) },
                            label = {
                                Text(
                                    text = lang.t(tab.labelEn, tab.labelHi),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.pihu_logo),
                                    contentDescription = "PIHU Logo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column {
                                    Text(
                                        text = "PIHU",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = lang.t("Pan India Helping Unit", "पैन इंडिया हेल्पिंग यूनिट"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        actions = {
                            TextButton(
                                onClick = { viewModel.toggleLanguage() },
                                modifier = Modifier.testTag("topbar_language_toggle")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = lang.t("Switch Language", "भाषा बदलें"),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (lang == AppLanguage.EN) "हिन्दी" else "EN",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(
                                onClick = {
                                    navigateToTab(PihuRoutes.MARKET)
                                    showCartSheet = true
                                },
                                modifier = Modifier.testTag("topbar_cart_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (totalCartItems > 0) {
                                            Badge {
                                                Text(totalCartItems.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingBag,
                                        contentDescription = lang.t("Order Request Bag", "ऑर्डर अनुरोध बैग")
                                    )
                                }
                            }

                            Box {
                                IconButton(
                                    onClick = { showOverflowMenu = true },
                                    modifier = Modifier.testTag("topbar_more_menu")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = lang.t("More options", "अन्य विकल्प")
                                    )
                                }
                                DropdownMenu(
                                    expanded = showOverflowMenu,
                                    onDismissRequest = { showOverflowMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = viewModel.currentUserName.ifBlank { "PIHU User" },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${viewModel.currentUserEmail} • ${lang.t(currentRole.titleEn, currentRole.titleHi)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            navigateToTab(PihuRoutes.ADMIN)
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Default.Call, contentDescription = null) },
                                        text = { Text(lang.t("Help & Contact Desk", "सहायता एवं संपर्क")) },
                                        onClick = {
                                            showOverflowMenu = false
                                            showHelpDialog = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Default.PrivacyTip, contentDescription = null) },
                                        text = { Text(lang.t("Privacy Policy & Terms", "गोपनीयता नीति व नियम")) },
                                        onClick = {
                                            showOverflowMenu = false
                                            showPrivacyDialog = true
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Logout,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        },
                                        text = {
                                            Text(
                                                lang.t("Sign Out", "साइन आउट"),
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            onSignOut()
                                        }
                                    )
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isWide) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            tab.icon,
                                            contentDescription = lang.t(tab.labelEn, tab.labelHi)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = lang.t(tab.labelEn, tab.labelHi),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = PihuRoutes.HOME
                    ) {
                        composable(PihuRoutes.HOME) {
                            HomeInstitutionalScreen(
                                viewModel = viewModel,
                                lang = lang,
                                announcementsState = announcementsState,
                                onNavigateTab = navigateToTab
                            )
                        }
                        composable(PihuRoutes.MEMBER) {
                            MemberEnrolmentScreen(
                                viewModel = viewModel,
                                lang = lang,
                                myRegistrationsState = myRegistrationsState
                            )
                        }
                        composable(PihuRoutes.VMG) {
                            VmgScreen(
                                viewModel = viewModel,
                                lang = lang,
                                vmgsState = vmgsState,
                                selectedVmgId = selectedVmgId,
                                meetingsState = meetingsState
                            )
                        }
                        composable(PihuRoutes.MARKET) {
                            MarketplaceScreen(
                                viewModel = viewModel,
                                lang = lang,
                                productsState = productsState,
                                sellersState = sellersState,
                                ordersState = ordersState,
                                cart = cart,
                                showCartSheet = showCartSheet,
                                onDismissCartSheet = { showCartSheet = false },
                                onOpenCartSheet = { showCartSheet = true }
                            )
                        }
                        composable(PihuRoutes.ADMIN) {
                            AdminDashboardScreen(
                                viewModel = viewModel,
                                lang = lang,
                                currentRole = currentRole,
                                registrationsState = adminRegistrationsState,
                                vmgsState = vmgsState,
                                productsState = productsState,
                                sellersState = sellersState,
                                ordersState = ordersState,
                                enquiriesState = enquiriesState,
                                adminUsersState = adminUsersState,
                                activityLogsState = activityLogsState
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHelpDialog) {
        HelpContactDialog(
            lang = lang,
            context = context,
            onDismiss = { showHelpDialog = false }
        )
    }
    if (showPrivacyDialog) {
        PrivacyAndTermsDialog(
            lang = lang,
            onDismiss = { showPrivacyDialog = false }
        )
    }
}
