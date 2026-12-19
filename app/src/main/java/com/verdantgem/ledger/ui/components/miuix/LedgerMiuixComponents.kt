package com.verdantgem.ledger.ui.components.miuix
import com.verdantgem.ledger.ui.theme.LedgerUiTheme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.BasicComponent as MiuixBasicComponent
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.basic.VerticalDivider as MiuixVerticalDivider
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults as MiuixProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.RadioButton as MiuixRadioButton
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar as MiuixSmallTopAppBar
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.TabRowDefaults as MiuixTabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour as MiuixTabRowWithContour
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar
import top.yukonga.miuix.kmp.basic.ScrollBehavior as MiuixScrollBehaviorState
import top.yukonga.miuix.kmp.basic.TextFieldDefaults as MiuixTextFieldDefaults
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassDialogSurface
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.layout.DialogMotion
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** The page backdrop shared by the navigation bar and Miuix overlay surfaces. */
internal val LocalLedgerGlassBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/** TopBar 专用的页面内容 Backdrop，仅由 [LedgerMiuixScaffold] 的 `topBar` 插槽注入以隔离录制层。 */
internal val LocalLedgerGlassTopBarBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/** Marks controls drawn inside a glass overlay so their own chrome stays translucent. */
internal val LocalLedgerGlassControlsEnabled = compositionLocalOf { false }

/**
 * Ledger's stable UI boundary for Miuix. Screens use these wrappers so a future
 * Miuix API change is isolated to one file instead of spreading through the app.
 */
@Composable
fun LedgerMiuixScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    containerColor: Color = MiuixTheme.colorScheme.background,
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    content: @Composable (PaddingValues) -> Unit,
) {
    // PopupHost is a sibling of Scaffold's content. Give glass overlays a
    // backdrop captured from the content branch only; sharing the outer page
    // backdrop with PopupHost can make HWUI capture the popup recursively.
    val contentBackdrop = if (isRuntimeShaderSupported()) {
        // Backdrop layers are transparent outside the pixels they record. If
        // the capture starts with drawContent() only, blur can spread the
        // page's colored pixels into those transparent rows and produce a
        // moving horizontal color band. Seed the capture with the scaffold's
        // opaque surface first, as required by Miuix's blur pipeline.
        rememberLayerBackdrop(backgroundColor = containerColor)
    } else {
        null
    }
    MiuixScaffold(
        modifier = modifier,
        topBar = {
            CompositionLocalProvider(
                LocalLedgerGlassTopBarBackdrop provides contentBackdrop,
                LocalContentColor provides MiuixTheme.colorScheme.onBackground,
                content = topBar,
            )
        },
        bottomBar = {
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onBackground,
                content = bottomBar,
            )
        },
        floatingActionButton = floatingActionButton,
        snackbarHost = snackbarHost,
        containerColor = containerColor,
        contentWindowInsets = contentWindowInsets,
        content = { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (contentBackdrop != null) {
                            Modifier.layerBackdrop(contentBackdrop)
                        } else {
                            Modifier
                        },
                    ),
            ) {
                CompositionLocalProvider(
                    LocalLedgerGlassBackdrop provides contentBackdrop,
                    LocalContentColor provides MiuixTheme.colorScheme.onBackground,
                ) {
                    content(paddingValues)
                }
            }
        },
    )
}

/** Miuix-shaped top bar that preserves the existing composable title API. */
@Composable
fun LedgerMiuixTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    titleText: String? = null,
    largeTitleText: String? = null,
    scrollBehavior: MiuixScrollBehaviorState? = null,
    colors: Any? = null,
    windowInsets: WindowInsets = WindowInsets.statusBars,
    titleStartPadding: Dp? = null,
    titleEndPadding: Dp? = null,
    centerComposableTitle: Boolean = false,
    progressiveBlur: Boolean = true,
    isContentScrolled: Boolean? = null,
) {
    // colors and windowInsets are accepted for source compatibility with the old
    // Material 3 call sites. Layout and painting are provided by Miuix itself.
    @Suppress("UNUSED_VARIABLE")
    val ignoredParameters = colors to windowInsets
    val topBarBackdrop = LocalLedgerGlassTopBarBackdrop.current
    val bandColor = MiuixTheme.colorScheme.background
    val topBarBandBrush = remember(bandColor) {
        GlassTopAppBarDefaults.bandBrush(bandColor)
    }
    Box(
        modifier = modifier.fillMaxWidth(),
    ) {
        if (topBarBackdrop != null) {
            if (largeTitleText != null) {
                if (isContentScrolled != null) {
                    GlassTopAppBar(
                        title = titleText ?: largeTitleText,
                        isContentScrolled = isContentScrolled,
                        largeTitle = largeTitleText,
                        progressiveBlur = progressiveBlur,
                        backdrop = topBarBackdrop,
                        scrollBehavior = scrollBehavior,
                        bandBrush = topBarBandBrush,
                        defaultWindowInsetsPadding = true,
                        navigationIcon = navigationIcon ?: {},
                        actions = actions,
                    )
                } else {
                    GlassTopAppBar(
                        title = titleText ?: largeTitleText,
                        largeTitle = largeTitleText,
                        progressiveBlur = progressiveBlur,
                        backdrop = topBarBackdrop,
                        scrollBehavior = scrollBehavior,
                        bandBrush = topBarBandBrush,
                        defaultWindowInsetsPadding = true,
                        navigationIcon = navigationIcon ?: {},
                        actions = actions,
                    )
                }
            } else if (titleText != null) {
                if (isContentScrolled != null) {
                    GlassTopAppBar(
                        title = titleText,
                        isContentScrolled = isContentScrolled,
                        expandable = false,
                        progressiveBlur = progressiveBlur,
                        backdrop = topBarBackdrop,
                        scrollBehavior = scrollBehavior,
                        bandBrush = topBarBandBrush,
                        defaultWindowInsetsPadding = true,
                        navigationIcon = navigationIcon ?: {},
                        actions = actions,
                    )
                } else {
                    GlassTopAppBar(
                        title = titleText,
                        expandable = false,
                        progressiveBlur = progressiveBlur,
                        backdrop = topBarBackdrop,
                        scrollBehavior = scrollBehavior,
                        bandBrush = topBarBandBrush,
                        defaultWindowInsetsPadding = true,
                        navigationIcon = navigationIcon ?: {},
                        actions = actions,
                    )
                }
            } else {
                if (isContentScrolled != null) {
                    GlassTopAppBar(
                        title = "",
                        isContentScrolled = isContentScrolled,
                        expandable = false,
                        progressiveBlur = progressiveBlur,
                        backdrop = topBarBackdrop,
                        scrollBehavior = scrollBehavior,
                        bandBrush = topBarBandBrush,
                        defaultWindowInsetsPadding = true,
                        navigationIcon = navigationIcon ?: {},
                        actions = actions,
                    )
                } else {
                    GlassTopAppBar(
                        title = "",
                        expandable = false,
                        progressiveBlur = progressiveBlur,
                        backdrop = topBarBackdrop,
                        scrollBehavior = scrollBehavior,
                        bandBrush = topBarBandBrush,
                        defaultWindowInsetsPadding = true,
                        navigationIcon = navigationIcon ?: {},
                        actions = actions,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(windowInsets)
                        .height(56.dp)
                        .padding(
                            start = if (centerComposableTitle) 0.dp else {
                                titleStartPadding ?: if (navigationIcon == null) 16.dp else 72.dp
                            },
                            end = if (centerComposableTitle) 0.dp else (titleEndPadding ?: 72.dp),
                        ),
                    contentAlignment = if (centerComposableTitle) Alignment.Center else Alignment.CenterStart,
                ) {
                    title()
                }
            }
        } else if (largeTitleText != null) {
            // Miuix's TopAppBar owns the expanded title, collapsed title,
            // spring settling and nested-scroll offset. Do not reproduce those
            // states in the Ledger adapter.
            MiuixTopAppBar(
                title = titleText ?: largeTitleText,
                largeTitle = largeTitleText,
                navigationIcon = navigationIcon ?: {},
                actions = actions,
                color = MiuixTheme.colorScheme.background,
                titleColor = MiuixTheme.colorScheme.onBackground,
                largeTitleColor = MiuixTheme.colorScheme.onBackground,
                scrollBehavior = scrollBehavior,
                defaultWindowInsetsPadding = true,
                titlePadding = titleStartPadding ?: 26.dp,
            )
        } else if (titleText != null) {
            // Use Miuix's real title layout whenever the page has a plain string
            // title. This keeps typography, baseline and action spacing in the
            // library instead of recreating them in an overlay.
            MiuixSmallTopAppBar(
                title = titleText,
                navigationIcon = navigationIcon ?: {},
                actions = actions,
                color = MiuixTheme.colorScheme.background,
                titleColor = MiuixTheme.colorScheme.onBackground,
                defaultWindowInsetsPadding = true,
            )
        } else {
            MiuixSmallTopAppBar(
                title = "",
                navigationIcon = navigationIcon ?: {},
                actions = actions,
                color = MiuixTheme.colorScheme.background,
                titleColor = MiuixTheme.colorScheme.onBackground,
                defaultWindowInsetsPadding = true,
            )
            // Miuix 0.9.4 exposes a String title rather than a composable slot.
            // Composite titles (search, selection metadata and the add-record
            // title row) retain this compatibility path without falling back to
            // a Material top bar.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(windowInsets)
                    .height(56.dp)
                    .padding(
                        start = if (centerComposableTitle) 0.dp else {
                            titleStartPadding ?: if (navigationIcon == null) 16.dp else 72.dp
                        },
                        end = if (centerComposableTitle) 0.dp else (titleEndPadding ?: 72.dp),
                    ),
                contentAlignment = if (centerComposableTitle) Alignment.Center else Alignment.CenterStart,
            ) {
                title()
            }
        }
    }
}

@Composable
fun LedgerMiuixSurface(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    cornerRadius: Dp = HyperOs4Tokens.Shape.surface,
    shape: Shape? = null,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    // Miuix exposes shadow elevation rather than Material's tonal elevation.
    // Map the compatibility value to the native shadow model so callers never
    // silently lose the requested visual hierarchy.
    val effectiveShadowElevation = maxOf(shadowElevation, tonalElevation)
    val surfaceShape = shape ?: RoundedCornerShape(cornerRadius)
    val bridgedContent: @Composable () -> Unit = {
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
            content = content,
        )
    }
    if (onClick == null) {
        MiuixSurface(
            modifier = modifier,
            shape = surfaceShape,
            color = color,
            contentColor = contentColor,
            border = border,
            shadowElevation = effectiveShadowElevation,
            content = bridgedContent,
        )
    } else {
        MiuixSurface(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = surfaceShape,
            color = color,
            contentColor = contentColor,
            border = border,
            shadowElevation = effectiveShadowElevation,
            content = bridgedContent,
        )
    }
}

/**
 * Unified dialog container delegating glass surface and motion to Miuix
 * `OverlayDialog` + `glassDialogSurface`, with solid fallback when runtime
 * shaders are unsupported.
 */
@Composable
fun LedgerMiuixDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    backgroundColor: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    enableWindowDim: Boolean = true,
    outsideMargin: DpSize = DpSize(
        HyperOs4Tokens.Spacing.modalHorizontal,
        HyperOs4Tokens.Spacing.modalHorizontal,
    ),
    insideMargin: DpSize = DpSize(20.dp, 20.dp),
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    maxWidth: Dp = 420.dp,
    largeScreen: Boolean? = null,
    cornerRadius: Dp = HyperOs4Tokens.Shape.dialog,
    content: @Composable () -> Unit,
) {
    val glassBackdrop = LocalLedgerGlassBackdrop.current
    val bridgedContent: @Composable () -> Unit = {
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
            LocalLedgerGlassControlsEnabled provides (glassBackdrop != null),
            content = content,
        )
    }
    if (glassBackdrop != null) {
        OverlayDialog(
            show = show,
            modifier = modifier,
            title = title,
            summary = summary,
            backgroundColor = Color.Transparent,
            dimColor = GlassDialogDefaults.ScrimColor,
            enableWindowDim = enableWindowDim,
            onDismissRequest = onDismissRequest,
            outsideMargin = outsideMargin,
            insideMargin = insideMargin,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            renderInRootScaffold = renderInRootScaffold,
            maxWidth = maxWidth,
            largeScreen = largeScreen,
            cornerRadius = cornerRadius,
            motion = DialogMotion.Glass,
            surface = glassDialogSurface(backdrop = glassBackdrop),
            content = bridgedContent,
        )
    } else {
        OverlayDialog(
            show = show,
            modifier = modifier,
            title = title,
            summary = summary,
            backgroundColor = backgroundColor,
            enableWindowDim = enableWindowDim,
            onDismissRequest = onDismissRequest,
            outsideMargin = outsideMargin,
            insideMargin = insideMargin,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            renderInRootScaffold = renderInRootScaffold,
            maxWidth = maxWidth,
            largeScreen = largeScreen,
            cornerRadius = cornerRadius,
            content = bridgedContent,
        )
    }
}

/**
 * Miuix dialog adapter that keeps the existing AlertDialog call shape while
 * delegating dimming, insets and dialog transitions to [LedgerMiuixDialog].
 */
@Composable
fun LedgerMiuixAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    show: Boolean = true,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(HyperOs4Tokens.Shape.dialog),
    containerColor: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    renderInRootScaffold: Boolean = true,
) {
    @Suppress("UNUSED_VARIABLE")
    val ignoredShape = shape
    LedgerMiuixDialog(
        show = show,
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(max = 420.dp),
        backgroundColor = containerColor,
        contentColor = contentColor,
        outsideMargin = DpSize(
            HyperOs4Tokens.Spacing.modalHorizontal,
            HyperOs4Tokens.Spacing.modalHorizontal,
        ),
        insideMargin = DpSize(24.dp, 24.dp),
        renderInRootScaffold = renderInRootScaffold,
        maxWidth = 420.dp,
    ) {
        LedgerMiuixAlertDialogContent(
            icon = icon,
            title = title,
            text = text,
            actions = {
                val useGlassActions = LocalLedgerGlassControlsEnabled.current
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (useGlassActions) 12.dp else 20.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                    }
                    confirmButton()
                }
            },
        )
    }
}

@Composable
private fun LedgerMiuixAlertDialogContent(
    icon: (@Composable () -> Unit)?,
    title: (@Composable () -> Unit)?,
    text: (@Composable () -> Unit)?,
    actions: @Composable () -> Unit,
) {
    val baseStyles = MiuixTheme.textStyles
    val titleStyles = baseStyles.copy(
        main = baseStyles.title4.copy(
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        ),
    )
    val bodyStyles = baseStyles.copy(
        main = baseStyles.body1.copy(lineHeight = 22.sp),
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
        }
        if (title != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                MiuixTheme(
                    colors = MiuixTheme.colorScheme,
                    textStyles = titleStyles,
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                        content = title,
                    )
                }
            }
        }
        if (text != null) {
            Box(modifier = Modifier.fillMaxWidth()) {
                MiuixTheme(
                    colors = MiuixTheme.colorScheme,
                    textStyles = bodyStyles,
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        content = text,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(22.dp))
        actions()
    }
}

/**
 * 统一弹窗底部按钮：玻璃弹层内使用 Miuix 原生 [GlassDialogButton]（保留官方圆角与高度），
 * 普通降级模式使用 [MiuixTextButton]。
 */
@Composable
fun LedgerMiuixDialogButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
) {
    val useGlass = LocalLedgerGlassControlsEnabled.current
    if (useGlass) {
        GlassDialogButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            role = role,
        ) {
            MiuixText(
                text = text,
                style = MiuixTheme.textStyles.button,
                maxLines = 1,
            )
        }
    } else {
        MiuixTextButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            colors = when (role) {
                GlassDialogButtonRole.Normal -> MiuixButtonDefaults.textButtonColors()
                GlassDialogButtonRole.Primary -> MiuixButtonDefaults.textButtonColorsPrimary()
                GlassDialogButtonRole.Destructive -> MiuixButtonDefaults.textButtonColors(
                    textColor = MiuixTheme.colorScheme.error,
                )
            },
        )
    }
}

/**
 * 统一弹窗底部双按钮行：使用 [LedgerMiuixDialogButton] 等宽排列（玻璃态 `12.dp` 间距，普通态 `20.dp` 间距）。
 */
@Composable
fun LedgerMiuixDialogActionRow(
    onConfirm: () -> Unit,
    confirmText: String,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    dismissText: String? = "取消",
    confirmEnabled: Boolean = true,
    confirmDestructive: Boolean = false,
) {
    val useGlass = LocalLedgerGlassControlsEnabled.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (useGlass) 12.dp else 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onDismiss != null && dismissText != null) {
            LedgerMiuixDialogButton(
                text = dismissText,
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Normal,
            )
        }
        LedgerMiuixDialogButton(
            text = confirmText,
            onClick = onConfirm,
            modifier = Modifier.weight(1f),
            enabled = confirmEnabled,
            role = if (confirmDestructive) {
                GlassDialogButtonRole.Destructive
            } else {
                GlassDialogButtonRole.Primary
            },
        )
    }
}

/**
 * 文本驱动的 AlertDialog 重载，底部按钮统一使用 [LedgerMiuixDialogActionRow]。
 */
@Composable
fun LedgerMiuixAlertDialog(
    onDismissRequest: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    show: Boolean = true,
    modifier: Modifier = Modifier,
    dismissText: String? = "取消",
    onDismissClick: (() -> Unit)? = onDismissRequest,
    confirmEnabled: Boolean = true,
    confirmDestructive: Boolean = false,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    containerColor: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    renderInRootScaffold: Boolean = true,
) {
    LedgerMiuixDialog(
        show = show,
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(max = 420.dp),
        backgroundColor = containerColor,
        contentColor = contentColor,
        outsideMargin = DpSize(
            HyperOs4Tokens.Spacing.modalHorizontal,
            HyperOs4Tokens.Spacing.modalHorizontal,
        ),
        insideMargin = DpSize(24.dp, 24.dp),
        renderInRootScaffold = renderInRootScaffold,
        maxWidth = 420.dp,
    ) {
        LedgerMiuixAlertDialogContent(
            icon = icon,
            title = title,
            text = text,
            actions = {
                LedgerMiuixDialogActionRow(
                    onConfirm = onConfirm,
                    confirmText = confirmText,
                    onDismiss = onDismissClick,
                    dismissText = dismissText,
                    confirmEnabled = confirmEnabled,
                    confirmDestructive = confirmDestructive,
                )
            },
        )
    }
}

/**
 * 底部浮层统一封装：
 * - 支持 RuntimeShader 且存在页面 [LocalLedgerGlassBackdrop] 时接入 Miuix 原生 [GlassBottomSheet]（支持下拉手势与渐进模糊标题栏）；
 * - 否则降级为 [OverlayBottomSheet] 高对比实底抽屉。
 */
@Composable
fun LedgerMiuixFloatingSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: (@Composable () -> Unit)? = null,
    endAction: (@Composable () -> Unit)? = null,
    progressiveBlur: Boolean = false,
    scrollOffset: (() -> Float)? = null,
    backgroundColor: Color = MiuixTheme.colorScheme.surface,
    enableWindowDim: Boolean = true,
    cornerRadius: Dp = HyperOs4Tokens.Shape.bottomSheet,
    outsideMargin: DpSize = DpSize(
        HyperOs4Tokens.Spacing.modalHorizontal,
        HyperOs4Tokens.Spacing.modalHorizontal,
    ),
    insideMargin: DpSize = DpSize(0.dp, 0.dp),
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    maxWidth: Dp = 640.dp,
    content: @Composable (PaddingValues) -> Unit,
) {
    val glassBackdrop = LocalLedgerGlassBackdrop.current
    if (glassBackdrop != null) {
        GlassBottomSheet(
            onDismissRequest = onDismissRequest,
            show = show,
            backdrop = glassBackdrop,
            modifier = modifier,
            enableWindowDim = enableWindowDim,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            renderInRootScaffold = renderInRootScaffold,
            progressiveBlur = progressiveBlur,
            title = title,
            startAction = startAction,
            endAction = endAction,
            cornerRadius = cornerRadius,
            sheetMaxWidth = maxWidth,
            outsideMargin = outsideMargin,
            insideMargin = insideMargin,
            scrollOffset = scrollOffset,
        ) { innerPadding ->
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                LocalLedgerGlassControlsEnabled provides true,
            ) {
                content(innerPadding)
            }
        }
    } else {
        OverlayBottomSheet(
            show = show,
            modifier = modifier,
            title = title,
            startAction = startAction,
            endAction = endAction,
            backgroundColor = backgroundColor,
            enableWindowDim = enableWindowDim,
            cornerRadius = cornerRadius,
            sheetMaxWidth = maxWidth,
            onDismissRequest = onDismissRequest,
            outsideMargin = outsideMargin,
            insideMargin = insideMargin,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            renderInRootScaffold = renderInRootScaffold,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                LocalLedgerGlassControlsEnabled provides false,
            ) {
                content(PaddingValues(0.dp))
            }
        }
    }
}

/** Header for a detached floating overlay; actions stay inside the same shell. */
@Composable
fun LedgerMiuixFloatingSheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    startAction: (@Composable () -> Unit)? = null,
    endAction: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
    ) {
        startAction?.let {
            Box(modifier = Modifier.align(Alignment.CenterStart)) {
                it()
            }
        }
        MiuixText(
            text = title,
            modifier = Modifier.align(Alignment.Center),
            color = MiuixTheme.colorScheme.onSurface,
            style = MiuixTheme.textStyles.title4,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        )
        endAction?.let {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                it()
            }
        }
    }
}

/** Password masking transformation replacing characters with bullet glyphs. */
object LedgerPasswordOutputTransformation : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        val len = length
        if (len > 0) {
            replace(0, len, "\u2022".repeat(len))
        }
    }
}

/**
 * State-based Miuix text field wrapper that automatically switches to
 * [GlassTextField] inside glass dialogs/sheets.
 */
@Composable
fun LedgerMiuixTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    singleLine: Boolean = false,
    lineLimits: TextFieldLineLimits = if (singleLine) {
        TextFieldLineLimits.SingleLine
    } else {
        TextFieldLineLimits.Default
    },
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    shape: Shape? = null,
) {
    val fieldBackgroundColor = LedgerUiTheme.colorScheme.surfaceVariant
    val fieldModifier = if (shape == null) {
        Modifier.fillMaxWidth()
    } else {
        Modifier
            .fillMaxWidth()
            .clip(shape)
    }
    val useGlass = LocalLedgerGlassControlsEnabled.current
    LedgerMiuixTextFieldLayout(
        modifier = modifier,
        label = label,
        supportingText = supportingText,
        valueIsEmpty = state.text.isEmpty(),
        placeholder = placeholder,
        content = {
            if (useGlass) {
                GlassTextField(
                    state = state,
                    modifier = fieldModifier,
                    enabled = enabled,
                    readOnly = readOnly,
                    inputTransformation = inputTransformation,
                    textStyle = textStyle,
                    keyboardOptions = keyboardOptions,
                    onKeyboardAction = onKeyboardAction,
                    lineLimits = lineLimits,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    outputTransformation = outputTransformation,
                )
            } else {
                MiuixTextField(
                    state = state,
                    modifier = fieldModifier,
                    colors = MiuixTextFieldDefaults.textFieldColors(
                        backgroundColor = fieldBackgroundColor,
                        borderColor = if (isError) {
                            MiuixTheme.colorScheme.error
                        } else {
                            MiuixTheme.colorScheme.primary
                        },
                        labelColor = if (isError) {
                            MiuixTheme.colorScheme.error
                        } else {
                            MiuixTheme.colorScheme.onSecondaryContainer
                        },
                    ),
                    enabled = enabled,
                    readOnly = readOnly,
                    inputTransformation = inputTransformation,
                    textStyle = textStyle,
                    keyboardOptions = keyboardOptions,
                    onKeyboardAction = onKeyboardAction,
                    lineLimits = lineLimits,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    outputTransformation = outputTransformation,
                )
            }
        },
    )
}

@Composable
private fun LedgerMiuixTextFieldLayout(
    modifier: Modifier,
    label: (@Composable () -> Unit)?,
    supportingText: (@Composable () -> Unit)?,
    valueIsEmpty: Boolean,
    placeholder: (@Composable () -> Unit)?,
    content: @Composable () -> Unit,
) {
    androidx.compose.foundation.layout.Column(modifier = modifier) {
        if (label != null) {
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onSurfaceSecondary,
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                ) {
                    label()
                }
            }
        }
        androidx.compose.foundation.layout.Box {
            content()
            if (valueIsEmpty && placeholder != null) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides MiuixTheme.colorScheme.onSurfaceSecondary,
                    ) {
                        placeholder()
                    }
                }
            }
        }
        if (supportingText != null) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides MiuixTheme.colorScheme.onSurfaceSecondary,
                ) {
                    supportingText()
                }
            }
        }
    }
}

@Composable
fun LedgerMiuixCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = HyperOs4Tokens.Shape.card,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (onClick == null) {
        MiuixCard(
            modifier = modifier,
            cornerRadius = cornerRadius,
            insideMargin = PaddingValues(0.dp),
            content = {
                CompositionLocalProvider(
                    LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                ) {
                    content()
                }
            },
        )
    } else {
        MiuixCard(
            modifier = modifier,
            cornerRadius = cornerRadius,
            insideMargin = PaddingValues(0.dp),
            showIndication = true,
            onClick = onClick,
            content = {
                CompositionLocalProvider(
                    LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                ) {
                    content()
                }
            },
        )
    }
}

/**
 * 玻璃弹层/浮层内部使用的分组卡片容器：
 * - 在玻璃上下文（`LocalLedgerGlassControlsEnabled`）中委托给 Miuix 原生 [GlassCard]；
 * - 非玻璃降级环境回退至原生 [MiuixCard]。
 */
@Composable
fun LedgerMiuixGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassCardDefaults.CornerRadius,
    insideMargin: PaddingValues = PaddingValues(0.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val bridgedContent: @Composable ColumnScope.() -> Unit = {
        CompositionLocalProvider(
            LocalContentColor provides MiuixTheme.colorScheme.onSurface,
        ) {
            content()
        }
    }
    if (LocalLedgerGlassControlsEnabled.current) {
        if (onClick == null) {
            GlassCard(
                modifier = modifier,
                cornerRadius = cornerRadius,
                insideMargin = insideMargin,
                content = bridgedContent,
            )
        } else {
            GlassCard(
                modifier = modifier,
                cornerRadius = cornerRadius,
                insideMargin = insideMargin,
                showIndication = true,
                onClick = onClick,
                content = bridgedContent,
            )
        }
    } else if (onClick == null) {
        MiuixCard(
            modifier = modifier,
            cornerRadius = cornerRadius,
            insideMargin = insideMargin,
            content = bridgedContent,
        )
    } else {
        MiuixCard(
            modifier = modifier,
            cornerRadius = cornerRadius,
            insideMargin = insideMargin,
            showIndication = true,
            onClick = onClick,
            content = bridgedContent,
        )
    }
}

@Composable
fun LedgerMiuixButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: Any? = null,
    elevation: Any? = null,
    border: Any? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
    content: @Composable RowScope.() -> Unit,
) {
    @Suppress("UNUSED_VARIABLE")
    val ignoredMaterialParameters = colors to elevation to border
    val buttonShape = shape ?: RoundedCornerShape(HyperOs4Tokens.Shape.surface)
    MiuixButton(
        onClick = onClick,
        modifier = modifier.clip(buttonShape),
        enabled = enabled,
        cornerRadius = HyperOs4Tokens.Shape.surface,
        insideMargin = contentPadding,
        content = {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) {
                    MiuixTheme.colorScheme.onPrimary
                } else {
                    MiuixTheme.colorScheme.disabledOnSurface
                },
            ) {
                content()
            }
        },
    )
}

@Composable
fun LedgerMiuixTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
) {
    MiuixTextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        cornerRadius = 12.dp,
        minWidth = 0.dp,
        minHeight = 0.dp,
        colors = MiuixButtonDefaults.textButtonColors(
            color = Color.Transparent,
            disabledColor = Color.Transparent,
            textColor = MiuixTheme.colorScheme.primary,
            disabledTextColor = MiuixTheme.colorScheme.disabledOnSurface,
        ),
        insideMargin = contentPadding,
    )
}

@Composable
fun LedgerMiuixTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit,
) {
    MiuixButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        cornerRadius = 12.dp,
        minWidth = 0.dp,
        minHeight = 0.dp,
        colors = MiuixButtonDefaults.buttonColors(
            color = Color.Transparent,
            disabledColor = Color.Transparent,
            contentColor = MiuixTheme.colorScheme.primary,
            disabledContentColor = MiuixTheme.colorScheme.disabledOnSurface,
        ),
        insideMargin = contentPadding,
        content = {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) {
                    MiuixTheme.colorScheme.primary
                } else {
                    MiuixTheme.colorScheme.disabledOnSurface
                },
            ) {
                content()
            }
        },
    )
}

@Composable
fun LedgerMiuixOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val buttonShape = shape ?: RoundedCornerShape(HyperOs4Tokens.Shape.surface)
    val outlineColor = if (enabled) {
        MiuixTheme.colorScheme.outline
    } else {
        MiuixTheme.colorScheme.disabledOnSurface
    }
    MiuixButton(
        onClick = onClick,
        modifier = modifier
            .clip(buttonShape)
            .border(1.dp, outlineColor, buttonShape),
        enabled = enabled,
        cornerRadius = HyperOs4Tokens.Shape.surface,
        colors = MiuixButtonDefaults.buttonColors(
            color = Color.Transparent,
            disabledColor = Color.Transparent,
            contentColor = MiuixTheme.colorScheme.primary,
            disabledContentColor = MiuixTheme.colorScheme.disabledOnSurface,
        ),
        insideMargin = contentPadding,
        content = {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) {
                    MiuixTheme.colorScheme.primary
                } else {
                    MiuixTheme.colorScheme.disabledOnSurface
                },
            ) {
                content()
            }
        },
    )
}

@Composable
fun LedgerMiuixIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    backgroundColor: Color = Color.Unspecified,
    cornerRadius: Dp = 40.dp,
    minHeight: Dp = 40.dp,
    minWidth: Dp = 40.dp,
    content: @Composable () -> Unit,
) {
    MiuixIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        holdDownState = holdDownState,
        backgroundColor = backgroundColor,
        cornerRadius = cornerRadius,
        minHeight = minHeight,
        minWidth = minWidth,
        content = {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) {
                    MiuixTheme.colorScheme.onSurface
                } else {
                    MiuixTheme.colorScheme.disabledOnSurface
                },
            ) {
                content()
            }
        },
    )
}

/**
 * Miuix-styled settings row. Material 3 ListItem is intentionally not used
 * here because it carries Material spacing, surface, and content colors.
 */
@Composable
fun LedgerMiuixListItem(
    headlineContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    supportingContent: (@Composable () -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MiuixTheme.colorScheme.background,
) {
    LedgerMiuixSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        color = containerColor,
        contentColor = MiuixTheme.colorScheme.onBackground,
    ) {
        MiuixBasicComponent(
            modifier = Modifier.fillMaxWidth(),
            startAction = leadingContent?.let { content ->
                {
                    Box(
                        modifier = Modifier.size(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        content()
                    }
                }
            },
            endActions = trailingContent?.let { content ->
                {
                    content()
                }
            },
            insideMargin = insideMargin,
            onClick = onClick,
            enabled = enabled,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                content = headlineContent,
            )
            if (supportingContent != null) {
                CompositionLocalProvider(
                    LocalContentColor provides MiuixTheme.colorScheme.onSurfaceSecondary,
                    content = supportingContent,
                )
            }
        }
    }
}

@Composable
fun LedgerMiuixSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    MiuixSwitch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun LedgerMiuixCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    MiuixCheckbox(
        state = if (checked) ToggleableState.On else ToggleableState.Off,
        onClick = onCheckedChange?.let { callback -> { callback(!checked) } },
        modifier = modifier,
        enabled = enabled && onCheckedChange != null,
    )
}

/** Compact capsule selector for page-local modes such as statistics periods. */
@Composable
fun LedgerMiuixCompactTabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 240.dp,
) {
    Box(modifier = modifier.width(width)) {
        LedgerMiuixTabRowWithContour(
            tabs = tabs,
            height = 40.dp,
            selectedTabIndex = selectedTabIndex,
            onTabSelected = onTabSelected,
        )
    }
}

/**
 * 分段选择器统一封装：
 * - 支持 RuntimeShader 时接入 Miuix 原生 [GlassSegmentedTabRow]（使用独立未录制控件自身的 backdrop，避免页面与弹窗内自采样）；
 * - 不支持 RuntimeShader 时降级使用高对比配色的 [MiuixTabRowWithContour]；
 * - 当高度 ≤ 30.dp（超紧凑分段器如统计页支出/收入）时固定收缩内部字号至 `11.sp`，高度 ≤ 36.dp（紧凑分段器如顶栏切换、日期/时间）时固定收缩至 `12.sp`（与全局 `footnote1` 解耦），防止窄宽截断。
 */
@Composable
fun LedgerMiuixTabRowWithContour(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = MiuixTabRowDefaults.TabRowWithContourHeight,
) {
    if (tabs.isEmpty()) return
    val selectedIndex = selectedTabIndex.coerceIn(tabs.indices)
    val insideGlassOverlay = LocalLedgerGlassControlsEnabled.current
    val baseTextStyles = MiuixTheme.textStyles
    val scopedTextStyles = when {
        height <= 30.dp -> {
            val ultraCompactTabStyle = baseTextStyles.footnote1.copy(fontSize = 11.sp, lineHeight = 14.sp)
            baseTextStyles.copy(
                subtitle = ultraCompactTabStyle.copy(fontWeight = FontWeight.SemiBold),
                body2 = ultraCompactTabStyle,
            )
        }
        height <= 36.dp -> {
            val compactTabStyle = baseTextStyles.footnote1.copy(fontSize = 12.sp, lineHeight = 16.sp)
            baseTextStyles.copy(
                subtitle = compactTabStyle.copy(fontWeight = FontWeight.SemiBold),
                body2 = compactTabStyle,
            )
        }
        else -> baseTextStyles
    }
    MiuixTheme(
        colors = MiuixTheme.colorScheme,
        textStyles = scopedTextStyles,
    ) {
        Box(modifier = modifier) {
            if (height <= 30.dp) {
                val segmentBackdrop = if (isRuntimeShaderSupported()) {
                    rememberLayerBackdrop(
                        backgroundColor = if (insideGlassOverlay) {
                            MiuixTheme.colorScheme.surface
                        } else {
                            MiuixTheme.colorScheme.background
                        },
                    )
                } else {
                    null
                }
                UltraCompactGlassSegmentedTabRow(
                    tabs = tabs,
                    selectedIndex = selectedIndex,
                    onSelect = onTabSelected,
                    backdrop = segmentBackdrop,
                    insideGlassOverlay = insideGlassOverlay,
                    height = height,
                )
            } else if (isRuntimeShaderSupported()) {
                val segmentBackdrop = rememberLayerBackdrop(
                    backgroundColor = if (insideGlassOverlay) {
                        MiuixTheme.colorScheme.surface
                    } else {
                        MiuixTheme.colorScheme.background
                    },
                )
                GlassSegmentedTabRow(
                    tabs = tabs,
                    selectedIndex = selectedIndex,
                    onSelect = { index -> if (index != selectedIndex) onTabSelected(index) },
                    backdrop = segmentBackdrop,
                    modifier = Modifier.fillMaxWidth(),
                    height = height,
                    trackColor = MiuixTheme.colorScheme.surfaceVariant.copy(
                        alpha = if (insideGlassOverlay) 0.55f else 1f,
                    ),
                    indicatorColor = MiuixTheme.colorScheme.surface,
                    selectedContentColor = MiuixTheme.colorScheme.onSurface,
                    contentColor = MiuixTheme.colorScheme.onSurfaceSecondary,
                )
            } else {
                MiuixTabRowWithContour(
                    tabs = tabs,
                    selectedTabIndex = selectedIndex,
                    onTabSelected = { index -> if (index != selectedIndex) onTabSelected(index) },
                    modifier = Modifier.fillMaxWidth(),
                    // Equal segments fit the caller's bounds instead of overflowing compact rows.
                    minWidth = 0.dp,
                    maxWidth = Dp.Infinity,
                    height = height,
                    cornerRadius = (height - 10.dp).coerceAtLeast(0.dp) / 2,
                    colors = MiuixTabRowDefaults.tabRowColors(
                        backgroundColor = MiuixTheme.colorScheme.surfaceVariant,
                        contentColor = MiuixTheme.colorScheme.onSurfaceSecondary,
                        selectedBackgroundColor = MiuixTheme.colorScheme.surface,
                        selectedContentColor = MiuixTheme.colorScheme.onSurface,
                    ),
                )
            }
        }
    }
}

/**
 * 超紧凑玻璃分段切换（绕过 [GlassSegmentedTabRow] 固定 `78.dp` 水平开销，使窄宽下仍保留完整标签与滑动指示器）。
 */
@Composable
private fun UltraCompactGlassSegmentedTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: LayerBackdrop?,
    insideGlassOverlay: Boolean,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val pillModifier = if (backdrop != null) {
        val pillShape = GlassSegmentedTabRowDefaults.shape(height)
        val pillStroke = GlassTabRowDefaults.stroke()
        Modifier.glassPanel(
            backdrop = backdrop,
            shape = pillShape,
            material = GlassTabRowDefaults.material(),
            stroke = { pillStroke },
        )
    } else {
        Modifier
    }
    val trackColor = MiuixTheme.colorScheme.surfaceVariant.copy(
        alpha = if (insideGlassOverlay) 0.55f else 1f,
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .then(pillModifier)
            .clip(CircleShape)
            .background(trackColor)
            .padding(3.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val segmentWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = segmentWidth * selectedIndex,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "ultraCompactTabOffset",
            )
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(MiuixTheme.colorScheme.surface),
            )
            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { index, label ->
                    val isSelected = index == selectedIndex
                    val interactionSource = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab,
                                onClick = { if (!isSelected) onSelect(index) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        MiuixText(
                            text = label,
                            style = MiuixTheme.textStyles.footnote1.copy(fontSize = 11.sp, lineHeight = 14.sp),
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) {
                                MiuixTheme.colorScheme.onSurface
                            } else {
                                MiuixTheme.colorScheme.onSurfaceSecondary
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LedgerMiuixRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    MiuixRadioButton(
        selected = selected,
        onClick = onClick ?: {},
        modifier = modifier,
        enabled = enabled && onClick != null,
    )
}

@Composable
fun LedgerMiuixLinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: (() -> Float)? = null,
    color: Color? = null,
    trackColor: Color? = null,
) {
    val indicatorColors = MiuixProgressIndicatorDefaults.progressIndicatorColors(
        foregroundColor = color ?: MiuixTheme.colorScheme.primary,
        backgroundColor = trackColor ?: MiuixTheme.colorScheme.surfaceVariant,
    )
    MiuixLinearProgressIndicator(
        modifier = modifier,
        progress = progress?.invoke(),
        colors = indicatorColors,
    )
}

@Composable
fun LedgerMiuixCircularProgressIndicator(
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 4.dp,
    color: Color? = null,
    size: Dp = 30.dp,
) {
    val indicatorColors = MiuixProgressIndicatorDefaults.progressIndicatorColors(
        foregroundColor = color ?: MiuixTheme.colorScheme.primary,
        backgroundColor = MiuixTheme.colorScheme.surfaceVariant,
    )
    MiuixCircularProgressIndicator(
        modifier = modifier,
        strokeWidth = strokeWidth,
        colors = indicatorColors,
        size = size,
    )
}

@Composable
fun LedgerMiuixHorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 0.75.dp,
    color: Color = MiuixTheme.colorScheme.dividerLine,
) {
    MiuixHorizontalDivider(modifier = modifier, thickness = thickness, color = color)
}

/** Miuix counterpart for the one vertical separator used by the amount row. */
@Composable
fun LedgerMiuixVerticalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    color: Color = MiuixTheme.colorScheme.dividerLine,
) {
    MiuixVerticalDivider(
        modifier = modifier,
        thickness = thickness,
        color = color,
    )
}
