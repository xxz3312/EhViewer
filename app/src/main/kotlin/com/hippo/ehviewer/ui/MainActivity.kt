/*
 * Copyright 2016 Hippo Seven
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.hippo.ehviewer.ui

import android.annotation.SuppressLint
import android.app.assist.AssistContent
import android.content.ContentResolver.SCHEME_CONTENT
import android.content.ContentResolver.SCHEME_FILE
import android.content.Intent
import android.content.pm.verify.domain.DomainVerificationManager
import android.content.pm.verify.domain.DomainVerificationUserState.DOMAIN_STATE_NONE
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.rememberDrawerState2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.currentCompositeKeyHashCode
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ehviewer.core.files.isDirectory
import com.ehviewer.core.files.toOkioPath
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.LabeledCheckbox
import com.ehviewer.core.ui.component.LocalSideSheetState
import com.ehviewer.core.ui.component.MutableSideSheet
import com.ehviewer.core.ui.icons.EhIcons
import com.ehviewer.core.ui.icons.filled.Subscriptions
import com.ehviewer.core.ui.util.LocalSnackBarFabPadding
import com.ehviewer.core.ui.util.LocalWindowSizeClass
import com.ehviewer.core.ui.util.isExpanded
import com.ehviewer.core.util.isAtLeastQ
import com.ehviewer.core.util.isAtLeastS
import com.ehviewer.core.util.withIOContext
import com.hippo.ehviewer.EhApplication.Companion.initialized
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.client.data.ListUrlBuilder
import com.hippo.ehviewer.client.parser.GalleryDetailUrlParser
import com.hippo.ehviewer.client.parser.GalleryPageUrlParser
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.download.DownloadService
import com.hippo.ehviewer.download.downloadLocation
import com.hippo.ehviewer.ui.destinations.DownloadScreenDestination
import com.hippo.ehviewer.ui.destinations.DownloadsScreenDestination
import com.hippo.ehviewer.ui.destinations.FavouritesScreenDestination
import com.hippo.ehviewer.ui.destinations.GalleryCommentsScreenDestination
import com.hippo.ehviewer.ui.destinations.GalleryDetailScreenDestination
import com.hippo.ehviewer.ui.destinations.GalleryListScreenDestination
import com.hippo.ehviewer.ui.destinations.HistoryScreenDestination
import com.hippo.ehviewer.ui.destinations.HomePageScreenDestination
import com.hippo.ehviewer.ui.destinations.ImageSearchScreenDestination
import com.hippo.ehviewer.ui.destinations.ProgressScreenDestination
import com.hippo.ehviewer.ui.destinations.SettingsScreenDestination
import com.hippo.ehviewer.ui.destinations.SignInScreenDestination
import com.hippo.ehviewer.ui.destinations.SubscriptionScreenDestination
import com.hippo.ehviewer.ui.destinations.ToplistScreenDestination
import com.hippo.ehviewer.ui.destinations.WhatshotScreenDestination
import com.hippo.ehviewer.ui.screen.asDst
import com.hippo.ehviewer.ui.screen.asDstWith
import com.hippo.ehviewer.ui.screen.navWithUrl
import com.hippo.ehviewer.ui.settings.showNewVersion
import com.hippo.ehviewer.ui.tools.DialogState
import com.hippo.ehviewer.ui.tools.awaitConfirmationOrCancel
import com.hippo.ehviewer.ui.tools.awaitInputText
import com.hippo.ehviewer.updater.AppUpdater
import com.hippo.ehviewer.util.AppConfig
import com.hippo.ehviewer.util.addTextToClipboard
import com.hippo.ehviewer.util.displayString
import com.hippo.ehviewer.util.getParcelableExtraCompat
import com.hippo.ehviewer.util.getUrlFromClipboard
import com.hippo.ehviewer.util.sha1
import com.ramcosta.composedestinations.DestinationsNavHost
import com.ramcosta.composedestinations.spec.Direction
import com.ramcosta.composedestinations.utils.rememberDestinationsNavigator
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import moe.tarsin.coroutines.runSuspendCatching
import splitties.systemservices.clipboardManager
import splitties.systemservices.connectivityManager

private val navItems = arrayOf<Triple<Direction, Int, ImageVector>>(
    Triple(HomePageScreenDestination, R.string.homepage, Icons.Default.Home),
    Triple(SubscriptionScreenDestination, R.string.subscription, EhIcons.Default.Subscriptions),
    Triple(WhatshotScreenDestination, R.string.whats_hot, Icons.Default.Whatshot),
    Triple(ToplistScreenDestination, R.string.toplist, Icons.Default.FormatListNumbered),
    Triple(FavouritesScreenDestination, R.string.favourite, Icons.Default.Favorite),
    Triple(HistoryScreenDestination, R.string.history, Icons.Default.History),
    Triple(DownloadsScreenDestination, R.string.downloads, Icons.Default.Download),
    Triple(SettingsScreenDestination, R.string.settings, Icons.Default.Settings),
)

// Keep the original launch-page ordering in navItems. The home group shares one primary tab.
private val primaryNavItems = listOf(navItems[0], navItems[4], navItems[6], navItems[7])
private val homeNavItems = listOf(navItems[0], navItems[1], navItems[2], navItems[3], navItems[5])

internal fun homeTabIndex(route: String?) = homeNavItems.indexOfFirst { it.first.route == route }

private fun showsPrimaryNavigation(route: String?) = navItems.any { it.first.route == route } ||
    route == GalleryListScreenDestination.route ||
    route == GalleryDetailScreenDestination.route ||
    route == GalleryCommentsScreenDestination.route ||
    route == ImageSearchScreenDestination.route

private data class HomeTabNavigation(
    val selectedIndex: Int,
    val onSelect: (Int) -> Unit,
)

private val LocalHomeTabNavigation = compositionLocalOf<HomeTabNavigation?> { null }
private val LocalHomeSecondaryTabHeight = compositionLocalOf { 48.dp }
private val LocalPrimaryReselectHandlers = compositionLocalOf<MutableMap<NavBackStackEntry, () -> Boolean>> { error("Primary navigation is not available") }
private val LocalSettingsBottomNavigation = compositionLocalOf<@Composable () -> Unit> { {} }

@Composable
fun SettingsBottomNavigation() = LocalSettingsBottomNavigation.current()

// Register against the actual entry, not just its route: outgoing animations can
// still be composed when the incoming destination receives a primary tab tap.
@Composable
fun PrimaryTabScrollToTop(
    canScrollBack: () -> Boolean,
    scrollToTop: suspend () -> Unit,
) {
    val entry = LocalViewModelStoreOwner.current as? NavBackStackEntry ?: return
    val handlers = LocalPrimaryReselectHandlers.current
    val canScroll by rememberUpdatedState(canScrollBack)
    val scroll by rememberUpdatedState(scrollToTop)
    val scope = rememberCoroutineScope()
    DisposableEffect(entry, handlers) {
        var job: Job? = null
        val handler = {
            if (job?.isActive == true) {
                true
            } else if (canScroll()) {
                job = scope.launch { scroll() }
                true
            } else {
                false
            }
        }
        handlers[entry] = handler
        onDispose {
            job?.cancel()
            if (handlers[entry] === handler) handlers.remove(entry)
        }
    }
}

@Composable
private fun ownScreenRoute() = (LocalViewModelStoreOwner.current as? NavBackStackEntry)?.destination?.route

@Composable
fun isHomeSecondaryDestination(): Boolean {
    val route = ownScreenRoute()
    return if (route != null) homeTabIndex(route) >= 0 else LocalHomeTabNavigation.current != null
}

@Composable
fun isTopLevelScreen(): Boolean {
    val route = ownScreenRoute()
    return if (route != null) navItems.any { it.first.route == route } else LocalIsTopLevelDestination.current
}

// Only claim a horizontal gesture when there is a neighboring home page.
// In particular, left-swipe deletion remains available on the final History tab.
@Composable
fun Modifier.homeTabSwipe(enabled: Boolean): Modifier {
    val navigation = LocalHomeTabNavigation.current ?: return this
    if (!enabled || !isHomeSecondaryDestination()) return this
    val onSelect by rememberUpdatedState(navigation.onSelect)
    val index = navigation.selectedIndex
    return pointerInput(index) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val touchSlop = viewConfiguration.touchSlop
            val threshold = maxOf(64.dp.toPx(), size.width * 0.15f)
            var target = -1
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (event.changes.count { it.pressed } > 1) break
                val delta = change.position - down.position
                if (target == -1) {
                    if (!change.pressed || change.isConsumed) break
                    if (abs(delta.y) > touchSlop && abs(delta.y) >= abs(delta.x)) break
                    if (abs(delta.x) > touchSlop && abs(delta.x) > abs(delta.y)) {
                        val candidate = index + if (delta.x < 0) 1 else -1
                        if (candidate !in homeNavItems.indices) break
                        target = candidate
                    }
                }
                if (target != -1) {
                    change.consume()
                    if (!change.pressed) {
                        if (abs(delta.x) >= threshold && (delta.x < 0) == (target > index)) {
                            onSelect(target)
                        }
                        break
                    }
                }
            }
        }
    }
}

// The stationary tab strip is drawn by MainActivity above the animated NavHost.
// Each home screen reserves its measured height below its own toolbar.
@Composable
fun HomeSecondaryNavigationSpace() {
    if (isHomeSecondaryDestination()) {
        Spacer(Modifier.height(LocalHomeSecondaryTabHeight.current))
    }
}

@Composable
private fun HomeSecondaryNavigation() {
    val navigation = LocalHomeTabNavigation.current ?: return
    val labels = homeNavItems.map { stringResource(it.second) }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val scrollable = maxWidth < 320.dp || LocalDensity.current.fontScale > 1.25f ||
            (maxWidth < 480.dp && labels.any { it.length > 8 })
        val tabs: @Composable () -> Unit = {
            labels.forEachIndexed { index, label ->
                Tab(
                    selected = navigation.selectedIndex == index,
                    onClick = { navigation.onSelect(index) },
                    text = {
                        Text(
                            label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (navigation.selectedIndex == index) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                )
            }
        }
        if (scrollable) {
            SecondaryScrollableTabRow(
                selectedTabIndex = navigation.selectedIndex,
                edgePadding = 0.dp,
                tabs = tabs,
            )
        } else {
            SecondaryTabRow(
                selectedTabIndex = navigation.selectedIndex,
                tabs = tabs,
            )
        }
    }
}

@Composable
private fun PrimaryNavigation(
    current: Any?,
    rail: Boolean,
    onNavigate: (Direction) -> Unit,
) {
    if (rail) {
        NavigationRail(
            modifier = Modifier.fillMaxHeight().zIndex(1f),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Spacer(Modifier.weight(1f))
            primaryNavItems.forEach { (direction, label, icon) ->
                NavigationRailItem(
                    selected = current === direction,
                    onClick = { onNavigate(direction) },
                    icon = { Icon(icon, contentDescription = null) },
                    label = {
                        Text(
                            stringResource(label),
                            maxLines = 1,
                            fontWeight = if (current === direction) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                )
            }
            Spacer(Modifier.weight(1f))
        }
    } else {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
            primaryNavItems.forEach { (direction, label, icon) ->
                NavigationBarItem(
                    selected = current === direction,
                    onClick = { onNavigate(direction) },
                    icon = { Icon(icon, contentDescription = null) },
                    label = {
                        Text(
                            stringResource(label),
                            maxLines = 1,
                            fontWeight = if (current === direction) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                )
            }
        }
    }
}

class MainActivity : EhActivity() {

    private var shareUrl: String? = null

    @Composable
    fun ProvideAssistContent(url: String) {
        val urlState by rememberUpdatedState(url)
        DisposableEffect(urlState) {
            shareUrl = urlState
            onDispose {
                shareUrl = null
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intentChannel.trySend(intent)
    }

    private val tipFlow = MutableSharedFlow<String>(extraBufferCapacity = 1)
    private val intentChannel = Channel<Intent>(capacity = 4, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private val intentFlow = intentChannel.receiveAsFlow()

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { !initialized }
        super.onCreate(savedInstanceState)
        setMD3Content {
            val sideSheetState = rememberDrawerState2(DrawerValue.Closed)
            val snackbarState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val navController = rememberNavController()
            val navigator = navController.rememberDestinationsNavigator()

            suspend fun DialogState.checkDownloadLocation() {
                val valid = withIOContext { downloadLocation.isDirectory }
                if (!valid) {
                    awaitConfirmationOrCancel(
                        confirmText = R.string.open_settings,
                        title = R.string.waring,
                        showCancelButton = false,
                    ) {
                        Text(
                            text = stringResource(id = R.string.invalid_download_location),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    navigator.navigate(DownloadScreenDestination)
                }
            }

            val hasNetwork = remember { connectivityManager.activeNetwork != null }
            if (!AppConfig.isBenchmark) {
                val noNetwork = stringResource(R.string.no_network)
                LaunchedEffect(Unit) {
                    runCatching { checkDownloadLocation() }
                    runCatching { checkAppLinkVerify() }
                    if (hasNetwork) {
                        runSuspendCatching {
                            withIOContext {
                                AppUpdater.checkForUpdate()?.let { showNewVersion(it) }
                            }
                        }.onFailure {
                            snackbarState.showSnackbar(getString(R.string.update_failed, it.displayString()))
                        }
                    } else {
                        snackbarState.showSnackbar(noNetwork)
                    }
                }
            }

            val cannotParse = stringResource(R.string.error_cannot_parse_the_url)
            LaunchedEffect(Unit) {
                intentFlow.collect { intent ->
                    when (intent.action) {
                        Intent.ACTION_VIEW -> with(navigator) {
                            val uri = intent.data ?: return@collect
                            when (uri.scheme) {
                                SCHEME_FILE -> navToReader(uri.path!!)
                                SCHEME_CONTENT -> navToReader(uri.toString())
                                else -> {
                                    val url = uri.toString()
                                    if (!navWithUrl(url)) {
                                        val new = awaitInputText(initial = url, title = cannotParse)
                                        addTextToClipboard(new)
                                    }
                                }
                            }
                        }
                        Intent.ACTION_SEND -> with(navigator) {
                            val type = intent.type
                            if ("text/plain" == type) {
                                val keyword = intent.getStringExtra(Intent.EXTRA_TEXT)
                                if (keyword != null && !navWithUrl(keyword)) {
                                    navigate(ListUrlBuilder(mKeyword = keyword).asDst())
                                }
                            } else if (type != null && type.startsWith("image/")) {
                                val uri = intent.getParcelableExtraCompat<Uri>(Intent.EXTRA_STREAM)
                                if (null != uri) {
                                    val hash = withIOContext { uri.toOkioPath().sha1() }
                                    navigate(
                                        ListUrlBuilder(
                                            mode = ListUrlBuilder.MODE_IMAGE_SEARCH,
                                            hash = hash,
                                        ).asDst(),
                                    )
                                }
                            }
                        }
                        DownloadService.ACTION_START_DOWNLOADSCENE -> {
                            val args = intent.getBundleExtra(DownloadService.ACTION_START_DOWNLOADSCENE_ARGS)!!
                            if (args.getString(DownloadService.KEY_ACTION) == DownloadService.ACTION_CLEAR_DOWNLOAD_SERVICE) {
                                DownloadService.clear()
                            }
                            navigator.navigate(DownloadsScreenDestination)
                        }
                    }
                }
            }

            LaunchedEffect(Unit) {
                tipFlow.collectLatest {
                    snackbarState.showSnackbar(it)
                }
            }
            val warning = stringResource(R.string.metered_network_warning)
            val settings = stringResource(R.string.settings)
            val checkMeteredNetwork by Settings.meteredNetworkWarning.collectAsState()
            if (checkMeteredNetwork) {
                LaunchedEffect(Unit) {
                    if (connectivityManager.isActiveNetworkMetered) {
                        if (isAtLeastQ) {
                            val ret = snackbarState.showSnackbar(warning, settings, true)
                            if (ret == SnackbarResult.ActionPerformed) {
                                val panelIntent = Intent(android.provider.Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                                startActivity(panelIntent)
                            }
                        } else {
                            snackbarState.showSnackbar(warning)
                        }
                    }
                }
            }
            val snackMessage = stringResource(R.string.clipboard_gallery_url_snack_message)
            val snackAction = stringResource(R.string.clipboard_gallery_url_snack_action)
            LifecycleResumeEffect(scope) {
                val job = scope.launch {
                    delay(300)
                    val text = clipboardManager.getUrlFromClipboard(applicationContext)
                    val hashCode = text?.hashCode() ?: 0
                    if (text != null && hashCode != 0 && Settings.clipboardTextHashCode != hashCode) {
                        val result1 = GalleryDetailUrlParser.parse(text, false)
                        var launch: (() -> Unit)? = null
                        if (result1 != null) {
                            launch = { navigator.navigate(result1.gid asDstWith result1.token) }
                        }
                        val result2 = GalleryPageUrlParser.parse(text, false)
                        if (result2 != null) {
                            launch = { navigator.navigate(ProgressScreenDestination(result2.gid, result2.pToken, result2.page)) }
                        }
                        launch?.let {
                            val ret = snackbarState.showSnackbar(snackMessage, snackAction, true)
                            if (ret == SnackbarResult.ActionPerformed) it()
                        }
                    }
                    Settings.clipboardTextHashCode = hashCode
                }
                onPauseOrDispose { job.cancel() }
            }
            // Use the actual back-stack route, retaining the last resolved route
            // during the transient gap in popUpTo + navigate. The rail belongs to
            // the activity, not to the animated home destinations.
            val currentEntry by navController.currentBackStackEntryAsState()
            val resolvedRoute = currentEntry?.destination?.route ?: navController.currentDestination?.route
            var lastResolvedRoute by remember { mutableStateOf<String?>(null) }
            SideEffect {
                if (resolvedRoute != null) lastResolvedRoute = resolvedRoute
            }
            val currentRoute = resolvedRoute ?: lastResolvedRoute
            val drawerHandle = remember { mutableStateListOf<Long>() }
            val primaryReselectHandlers = remember { mutableMapOf<NavBackStackEntry, () -> Boolean>() }
            var snackbarFabPadding by remember { mutableStateOf(0.dp) }
            var homeTabHeight by remember { mutableStateOf(48.dp) }
            val drawerEnabled = drawerHandle.isNotEmpty()
            val density = LocalDensity.current
            val adaptiveInfo = currentWindowAdaptiveInfo()
            val homeIndex = homeTabIndex(currentRoute)
            // Store the user's chosen feed independently of NavController's restored back stack.
            // Only initialize from the launch destination once; transient root destinations must
            // never overwrite a previously selected feed.
            var rememberedHomeIndex by rememberSaveable { mutableStateOf(-1) }
            LaunchedEffect(homeIndex) {
                if (rememberedHomeIndex == -1 && homeIndex >= 0) rememberedHomeIndex = homeIndex
            }
            val rootPrimary = if (homeIndex >= 0) {
                HomePageScreenDestination
            } else {
                primaryNavItems.firstOrNull { it.first.route == currentRoute }?.first
            }
            var lastPrimaryRoute by rememberSaveable { mutableStateOf(HomePageScreenDestination.route) }
            LaunchedEffect(rootPrimary) {
                rootPrimary?.let { lastPrimaryRoute = it.route }
            }
            val primaryDestination = rootPrimary
                ?: primaryNavItems.firstOrNull { it.first.route == lastPrimaryRoute }?.first
                ?: HomePageScreenDestination
            fun navigateRoot(direction: Direction) {
                if (navController.currentDestination?.route == direction.route) return
                navController.navigate(direction.route) {
                    launchSingleTop = true
                    popUpTo(navController.graph.startDestinationId) { saveState = false }
                    restoreState = false
                }
            }
            fun openHomeFeed(index: Int) {
                val targetIndex = index.takeIf { it in homeNavItems.indices } ?: 0
                rememberedHomeIndex = targetIndex
                lastPrimaryRoute = HomePageScreenDestination.route
                // RestoreState may reopen the start page or an earlier nested destination.
                // Always navigate explicitly to the intended home feed.
                navigateRoot(homeNavItems[targetIndex].first)
            }
            fun onPrimaryNavigate(direction: Direction) {
                // Read the actual current route at the moment of the tap, not a captured
                // primary selection from an earlier composition or an in-flight transition.
                val activeRoute = navController.currentDestination?.route
                val activeHomeIndex = homeTabIndex(activeRoute)
                val activePrimary = primaryNavItems.firstOrNull { it.first.route == activeRoute }?.first
                if (direction === HomePageScreenDestination) {
                    if (activeHomeIndex >= 0) {
                        val entry = navController.currentBackStackEntry ?: return
                        // Never reset the feed while its list is still scrolling or
                        // before the current entry has registered its scroll handler.
                        val handled = primaryReselectHandlers[entry]?.invoke() ?: return
                        if (!handled && activeHomeIndex != 0) openHomeFeed(0)
                        return
                    }
                    val alreadyInHome = activePrimary == null && lastPrimaryRoute == HomePageScreenDestination.route
                    openHomeFeed(if (alreadyInHome) 0 else rememberedHomeIndex)
                    return
                }
                if (activeHomeIndex >= 0) rememberedHomeIndex = activeHomeIndex
                if (direction === primaryDestination) {
                    if (activeRoute == direction.route) {
                        navController.currentBackStackEntry?.let { primaryReselectHandlers[it]?.invoke() }
                        return
                    }
                    // Reselecting the active primary tab returns to its root.
                    if (!navController.popBackStack(direction.route, inclusive = false)) {
                        navigateRoot(direction)
                    }
                } else {
                    lastPrimaryRoute = direction.route
                    navigateRoot(direction)
                }
            }
            val homeNavigation = if (homeIndex >= 0) {
                HomeTabNavigation(homeIndex, ::openHomeFeed)
            } else {
                null
            }
            val isTopLevel = navItems.any { it.first.route == currentRoute }
            // Keep the activity-level navigation in place across home feed transitions.
            val showPrimaryNav = showsPrimaryNavigation(currentRoute)
            val useRail = adaptiveInfo.windowSizeClass.isExpanded
            val visibleEntries by navController.visibleEntries.collectAsState()
            // Keep the shared bar stationary during transitions between primary pages.
            // On settings-to-child transitions, the settings root owns its own bar so
            // its layout (including the wallpaper) never expands before leaving.
            val switchingToSettingsFromAnotherPrimaryPage = currentRoute == SettingsScreenDestination.route &&
                visibleEntries.any { entry ->
                    val route = entry.destination.route
                    route != SettingsScreenDestination.route && showsPrimaryNavigation(route)
                }
            val primaryNavConsumesBottom = showPrimaryNav && !useRail &&
                (currentRoute != SettingsScreenDestination.route || switchingToSettingsFromAnotherPrimaryPage)
            val settingsBottomNavigation: @Composable () -> Unit = {
                if (!useRail && !primaryNavConsumesBottom) {
                    PrimaryNavigation(SettingsScreenDestination, false, ::onPrimaryNavigate)
                }
            }
            val needSignIn by Settings.needSignIn.collectAsState()
            val launchPage by Settings.launchPage.collectAsState()
            CompositionLocalProvider(
                LocalIsTopLevelDestination provides isTopLevel,
                LocalHomeTabNavigation provides homeNavigation,
                LocalPrimaryReselectHandlers provides primaryReselectHandlers,
                LocalHomeSecondaryTabHeight provides homeTabHeight,
                LocalSettingsBottomNavigation provides settingsBottomNavigation,
                LocalSideSheetState provides sideSheetState,
                LocalDrawerHandle provides drawerHandle,
                LocalSnackBarHostState provides snackbarState,
                LocalSnackBarFabPadding provides animateDpAsState(snackbarFabPadding, label = "SnackbarFabPadding"),
                LocalWindowSizeClass provides adaptiveInfo.windowSizeClass,
            ) {
                Scaffold(
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarState,
                            modifier = Modifier.padding(bottom = if (showPrimaryNav && !useRail) 80.dp else 0.dp)
                                .onGloballyPositioned {
                                    with(density) {
                                        snackbarFabPadding = it.size.height.toDp()
                                    }
                                },
                        )
                    },
                ) {
                    MutableSideSheet(
                        drawerState = sideSheetState,
                        modifier = Modifier,
                        enabled = drawerEnabled && (homeIndex < 0 || sideSheetState.isOpen) && currentRoute != SettingsScreenDestination.route,
                    ) {
                        Row(Modifier.fillMaxSize()) {
                            if (showPrimaryNav && useRail) {
                                PrimaryNavigation(primaryDestination, true, ::onPrimaryNavigate)
                            }
                            Column(Modifier.weight(1f).fillMaxSize()) {
                                Box(
                                    Modifier.weight(1f).fillMaxWidth()
                                        // Horizontal NavHost transitions may draw outside their measured
                                        // bounds. Clip the animated destination pane before it can cover
                                        // the stationary tablet rail (including shared-element overlays).
                                        .then(if (showPrimaryNav && useRail) Modifier.clipToBounds() else Modifier)
                                        .then(
                                            if (primaryNavConsumesBottom) {
                                                Modifier.consumeWindowInsets(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                                            } else {
                                                Modifier
                                            },
                                        ),
                                ) {
                                    SharedTransitionLayout {
                                        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                                            val start = when {
                                                needSignIn -> SignInScreenDestination
                                                hasNetwork -> navItems[launchPage].first
                                                else -> DownloadsScreenDestination
                                            }
                                            DestinationsNavHost(
                                                navGraph = NavGraphs.root,
                                                start = start,
                                                defaultTransitions = rememberEhNavAnim(),
                                                navController = navController,
                                            )
                                        }
                                    }
                                    if (homeIndex >= 0 && drawerEnabled) {
                                        Box(
                                            modifier = Modifier.align(Alignment.TopCenter)
                                                .windowInsetsPadding(WindowInsets.statusBars)
                                                .padding(top = 64.dp)
                                                .fillMaxWidth(),
                                        ) {
                                            Box(
                                                Modifier.onSizeChanged {
                                                    homeTabHeight = with(density) { it.height.toDp() }
                                                },
                                            ) {
                                                HomeSecondaryNavigation()
                                            }
                                        }
                                    }
                                }
                                if (primaryNavConsumesBottom) {
                                    PrimaryNavigation(primaryDestination, false, ::onPrimaryNavigate)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (savedInstanceState == null) {
            if (intent.action != Intent.ACTION_MAIN) {
                onNewIntent(intent)
            }
        }
    }

    private suspend fun DialogState.checkAppLinkVerify() {
        if (isAtLeastS && !Settings.appLinkVerifyTip) {
            val manager = getSystemService(DomainVerificationManager::class.java)
            val packageName = packageName
            val userState = manager.getDomainVerificationUserState(packageName) ?: return
            val hasUnverified = userState.hostToStateMap.values.any { it == DOMAIN_STATE_NONE }
            if (hasUnverified) {
                var checked by mutableStateOf(false)
                awaitConfirmationOrCancel(
                    confirmText = R.string.open_settings,
                    title = R.string.app_link_not_verified_title,
                    onCancelButtonClick = {
                        if (checked) Settings.appLinkVerifyTip = true
                    },
                ) {
                    Column {
                        Text(
                            text = stringResource(id = R.string.app_link_not_verified_message),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        LabeledCheckbox(
                            modifier = Modifier.fillMaxWidth(),
                            checked = checked,
                            onCheckedChange = { checked = it },
                            label = stringResource(id = R.string.dont_show_again),
                            indication = null,
                        )
                    }
                }
                if (checked) {
                    Settings.appLinkVerifyTip = true
                }
                try {
                    val intent = Intent(
                        android.provider.Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                        "package:$packageName".toUri(),
                    )
                    startActivity(intent)
                } catch (_: Throwable) {
                    val intent = Intent(
                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        "package:$packageName".toUri(),
                    )
                    startActivity(intent)
                }
            }
        }
    }

    fun showTip(message: String, useToast: Boolean = false) {
        if (useToast || !tipFlow.tryEmit(message)) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onProvideAssistContent(outContent: AssistContent?) {
        super.onProvideAssistContent(outContent)
        shareUrl?.let { outContent?.webUri = it.toUri() }
    }
}

val LocalIsTopLevelDestination = compositionLocalOf { false }

val LocalDrawerHandle = compositionLocalOf<SnapshotStateList<Long>> { error("CompositionLocal LocalDrawerHandle not present!") }
val LocalSnackBarHostState = compositionLocalOf<SnackbarHostState> { error("CompositionLocal LocalSnackBarHostState not present!") }
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope> { error("CompositionLocal LocalSharedTransitionScope not present!") }

@Composable
fun DrawerHandle(enabled: Boolean) {
    if (enabled) {
        val current = currentCompositeKeyHashCode
        val handle = LocalDrawerHandle.current
        DisposableEffect(current) {
            handle.add(current)
            onDispose {
                handle.remove(current)
            }
        }
    }
}
