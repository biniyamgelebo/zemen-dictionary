package com.zemen.lexicon.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zemen.lexicon.AppViewModel
import com.zemen.lexicon.ui.components.LiquidBackground
import com.zemen.lexicon.ui.screens.AboutScreen
import com.zemen.lexicon.ui.screens.EntryDetailScreen
import com.zemen.lexicon.ui.screens.HomeScreen
import com.zemen.lexicon.ui.screens.LearnScreen
import com.zemen.lexicon.ui.screens.LibraryScreen
import com.zemen.lexicon.ui.screens.LoadingScreen
import com.zemen.lexicon.ui.screens.SearchScreen
import com.zemen.lexicon.ui.screens.SettingsScreen
import com.zemen.lexicon.ui.screens.WelcomeScreen
import com.zemen.lexicon.ui.theme.Ethiopic
import com.zemen.lexicon.ui.theme.ZemenColors

private data class Tab(
    val label: String,
    val amharic: String,
    val icon: ImageVector,
    val activeIcon: ImageVector,
)

@Composable
fun ZemenApp(vm: AppViewModel = viewModel()) {
    val density = LocalDensity.current
    val context = LocalContext.current
    // Respect the system "remove animations" accessibility setting.
    val motionScale = remember(context) {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * vm.displayScale)
    ) {
        val ui = vm.ui
        var tab by rememberSaveable { mutableIntStateOf(0) }
        var detailId by rememberSaveable { mutableStateOf<String?>(null) }
        var showSettings by rememberSaveable { mutableStateOf(false) }
        var showAbout by rememberSaveable { mutableStateOf(false) }
        var focusSignal by remember { mutableIntStateOf(0) }

        when {
            ui.loading -> LiquidBackground { LoadingScreen() }
            ui.error != null -> LiquidBackground {
                LoadingScreen(error = ui.error, onRetry = { vm.loadDictionary() })
            }
            !vm.onboardingDone -> LiquidBackground {
                WelcomeScreen(totalEntries = ui.totalEntries, onStart = { vm.completeOnboarding() })
            }
            else -> {
                val detailEntry = vm.entryById(detailId)
                LiquidBackground {
                    when {
                        showAbout -> {
                            AboutScreen(vm = vm, onBack = { showAbout = false })
                        }
                        showSettings -> {
                            SettingsScreen(
                                vm = vm,
                                onBack = { showSettings = false },
                                onAbout = { showSettings = false; showAbout = true },
                            )
                        }
                        detailEntry != null -> {
                            EntryDetailScreen(
                                vm = vm,
                                entry = detailEntry,
                                onBack = { detailId = null },
                                onOpenEntry = { entry ->
                                    vm.openEntry(entry)
                                    detailId = entry.id
                                },
                                onSearch = { query ->
                                    detailId = null
                                    tab = 1
                                    vm.setQuery(query)
                                    focusSignal++
                                },
                            )
                        }
                        else -> {
                            val tabState = rememberSaveableStateHolder()
                            Box(Modifier.fillMaxSize()) {
                                AnimatedContent(
                                    targetState = tab,
                                    modifier = Modifier.fillMaxSize(),
                                    transitionSpec = {
                                        if (motionScale <= 0f) {
                                            EnterTransition.None togetherWith ExitTransition.None
                                        } else {
                                            val forward = targetState > initialState
                                            val direction = if (forward) 1 else -1
                                            (fadeIn(tween(240)) +
                                                slideInHorizontally(tween(240)) { it / 16 * direction }) togetherWith
                                                (fadeOut(tween(140)) +
                                                    slideOutHorizontally(tween(200)) { -it / 16 * direction })
                                        }
                                    },
                                    label = "tab",
                                ) { index ->
                                    tabState.SaveableStateProvider(index) {
                                        when (index) {
                                            0 -> HomeScreen(
                                                vm = vm,
                                                onSearchFocus = { tab = 1; focusSignal++ },
                                                onOpenEntry = { entry ->
                                                    vm.openEntry(entry)
                                                    detailId = entry.id
                                                },
                                                onCategory = { category ->
                                                    vm.browseCategory(category)
                                                    tab = 1
                                                },
                                                onOpenLearn = { tab = 2 },
                                                onOpenLibrary = { tab = 3 },
                                                onOpenSettings = { showSettings = true },
                                            )
                                            1 -> SearchScreen(
                                                vm = vm,
                                                focusSignal = focusSignal,
                                                onOpenEntry = { entry ->
                                                    vm.openEntry(entry)
                                                    detailId = entry.id
                                                },
                                            )
                                            2 -> LearnScreen(
                                                vm = vm,
                                                onOpenEntry = { entry ->
                                                    vm.openEntry(entry)
                                                    detailId = entry.id
                                                },
                                            )
                                            else -> LibraryScreen(
                                                vm = vm,
                                                onOpenEntry = { entry ->
                                                    vm.openEntry(entry)
                                                    detailId = entry.id
                                                },
                                                onExplore = {
                                                    tab = 1
                                                    focusSignal++
                                                },
                                            )
                                        }
                                    }
                                }
                                FloatingTabBar(
                                    selected = tab,
                                    onSelect = { index ->
                                        tab = index
                                        if (index == 1) focusSignal++
                                    },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .navigationBarsPadding()
                                        .padding(horizontal = 18.dp)
                                        .padding(bottom = 14.dp),
                                )
                            }
                        }
                    }
                }
                BackHandler(enabled = showAbout || showSettings || detailId != null || detailEntry != null || tab != 0) {
                    when {
                        showAbout -> showAbout = false
                        showSettings -> showSettings = false
                        detailId != null -> detailId = null
                        tab != 0 -> tab = 0
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingTabBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf(
        Tab("Home", "መነሻ", Icons.Outlined.Home, Icons.Filled.Home),
        Tab("Search", "ፍለጋ", Icons.Outlined.Search, Icons.Filled.Search),
        Tab("Learn", "ትምህርት", Icons.Outlined.School, Icons.Filled.School),
        Tab("Saved", "የተቀመጡ", Icons.Outlined.Bookmarks, Icons.Filled.Bookmarks),
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(ZemenColors.NavTop, ZemenColors.NavBottom)
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        if (ZemenColors.isDark) Color.White.copy(alpha = 0.32f) else ZemenColors.NavBorder.copy(alpha = 0.55f),
                        ZemenColors.NavBorder,
                    )
                ),
                RoundedCornerShape(28.dp),
            )
            .padding(7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tabs.forEachIndexed { index, item ->
            val active = index == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(21.dp))
                    .background(
                        if (active) {
                            Brush.linearGradient(
                                listOf(ZemenColors.Mint.copy(alpha = if (ZemenColors.isDark) 0.26f else 0.18f), ZemenColors.Aqua.copy(alpha = 0.10f))
                            )
                        } else {
                            Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .border(
                        1.dp,
                        if (active) ZemenColors.Mint.copy(alpha = 0.24f) else Color.Transparent,
                        RoundedCornerShape(21.dp),
                    )
                    .selectable(
                        selected = active,
                        onClick = { onSelect(index) },
                        role = Role.Tab,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    if (active) item.activeIcon else item.icon,
                    contentDescription = item.label,
                    tint = if (active) ZemenColors.Mint else ZemenColors.TextSecondary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    item.amharic,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = Ethiopic,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (active) ZemenColors.TextPrimary else ZemenColors.TextSecondary,
                )
            }
        }
    }
}
