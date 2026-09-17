package com.verdantgem.ledger.ui.components.miuix

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material3.MaterialTheme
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
import top.yukonga.miuix.kmp.basic.FloatingActionButton as MiuixFloatingActionButton
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults as MiuixProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.RadioButton as MiuixRadioButton
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar as MiuixSmallTopAppBar
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.TabRow as MiuixTabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults as MiuixTabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour as MiuixTabRowWithContour
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar
import top.yukonga.miuix.kmp.basic.ScrollBehavior as MiuixScrollBehaviorState
import top.yukonga.miuix.kmp.basic.TextFieldDefaults as MiuixTextFieldDefaults
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
    MiuixScaffold(
        modifier = modifier,
        topBar = {
            CompositionLocalProvider(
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
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onBackground,
            ) {
                content(paddingValues)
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
) {
    // colors and windowInsets are accepted for source compatibility with the old
    // Material 3 call sites. Layout and painting are provided by Miuix itself.
    @Suppress("UNUSED_VARIABLE")
    val ignoredParameters = colors to windowInsets
    Box(
        modifier = modifier.fillMaxWidth(),
    ) {
        if (largeTitleText != null) {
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

@Composable
fun LedgerMiuixTabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    MiuixTabRow(
        tabs = tabs,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
    )
}

/**
 * Miuix dialog adapter that keeps the existing AlertDialog call shape while
 * delegating dimming, insets and dialog transitions to Miuix OverlayDialog.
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
    OverlayDialog(
        show = show,
        modifier = modifier
            .widthIn(max = 420.dp)
            .clip(shape),
        backgroundColor = containerColor,
        enableWindowDim = true,
        onDismissRequest = onDismissRequest,
        outsideMargin = DpSize(
            HyperOs4Tokens.Spacing.modalHorizontal,
            HyperOs4Tokens.Spacing.modalHorizontal,
        ),
        insideMargin = DpSize(24.dp, 24.dp),
        defaultWindowInsetsPadding = true,
        renderInRootScaffold = renderInRootScaffold,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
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
                            .padding(bottom = 16.dp),
                    ) {
                        title()
                    }
                }
                if (text != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        text()
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                    }
                    confirmButton()
                }
            }
        }
    }
}

/**
 * Full-rounded floating overlay used for transient editing flows.
 *
 * Miuix's OverlayBottomSheet intentionally owns a bottom-attached surface with
 * square bottom corners. The HyperOS4 reference used by Ledger is a detached
 * floating surface, so this wrapper keeps Miuix's overlay host, dimming,
 * predictive-back and transition while using OverlayDialog's all-corner shell.
 */
@Composable
fun LedgerMiuixFloatingSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MiuixTheme.colorScheme.surface,
    enableWindowDim: Boolean = true,
    cornerRadius: Dp = HyperOs4Tokens.Shape.bottomSheet,
    outsideMargin: DpSize = DpSize(
        HyperOs4Tokens.Spacing.modalHorizontal,
        HyperOs4Tokens.Spacing.modalHorizontal,
    ),
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    maxWidth: Dp = 640.dp,
    content: @Composable () -> Unit,
) {
    OverlayDialog(
        show = show,
        modifier = modifier,
        backgroundColor = backgroundColor,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        outsideMargin = outsideMargin,
        insideMargin = DpSize(0.dp, 0.dp),
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = renderInRootScaffold,
        maxWidth = maxWidth,
        largeScreen = false,
        cornerRadius = cornerRadius,
        content = content,
    )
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
            fontSize = MiuixTheme.textStyles.title4.fontSize,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        )
        endAction?.let {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                it()
            }
        }
    }
}

/**
 * Miuix text field with the small compatibility surface needed by Ledger's
 * existing forms. Labels and supporting text are kept as composable slots so
 * existing validation and password UI do not need to move into the ViewModel.
 */
@Composable
fun LedgerMiuixTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    shape: Shape? = null,
    colors: Any? = null,
) {
    @Suppress("UNUSED_VARIABLE")
    val ignoredCompatibilityParameters = maxLines to minLines to colors
    val fieldModifier = if (shape == null) {
        Modifier.fillMaxWidth()
    } else {
        Modifier
            .fillMaxWidth()
            .clip(shape)
    }
    LedgerMiuixTextFieldLayout(
        modifier = modifier,
        label = label,
        supportingText = supportingText,
        valueIsEmpty = value.isEmpty(),
        placeholder = placeholder,
        content = {
            MiuixTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = fieldModifier,
                colors = MiuixTextFieldDefaults.textFieldColors(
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
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                textStyle = textStyle,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                leadingIcon = leadingIcon ?: prefix,
                trailingIcon = trailingIcon,
                visualTransformation = visualTransformation,
            )
        },
    )
}

@Composable
fun LedgerMiuixTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    shape: Shape? = null,
    colors: Any? = null,
) {
    @Suppress("UNUSED_VARIABLE")
    val ignoredCompatibilityParameters = maxLines to minLines to colors
    val fieldModifier = if (shape == null) {
        Modifier.fillMaxWidth()
    } else {
        Modifier
            .fillMaxWidth()
            .clip(shape)
    }
    LedgerMiuixTextFieldLayout(
        modifier = modifier,
        label = label,
        supportingText = supportingText,
        valueIsEmpty = value.text.isEmpty(),
        placeholder = placeholder,
        content = {
            MiuixTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = fieldModifier,
                colors = MiuixTextFieldDefaults.textFieldColors(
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
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                textStyle = textStyle,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                leadingIcon = leadingIcon ?: prefix,
                trailingIcon = trailingIcon,
                visualTransformation = visualTransformation,
            )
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
                    LocalContentColor provides if (valueIsEmpty) {
                        MiuixTheme.colorScheme.onSurfaceSecondary
                    } else {
                        MiuixTheme.colorScheme.onSurfaceSecondary
                    },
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

@Composable
fun LedgerMiuixFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    MiuixFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        content = {
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onPrimary,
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
            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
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

/**
 * Compact page-local mode tabs. The stock Miuix TabRow owns a page-width
 * shell; this keeps Miuix surfaces, theme colors, semantics, and selection
 * motion while allowing a centered compact geometry for statistics.
 */
@Composable
fun LedgerMiuixCompactTabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 240.dp,
    height: Dp = 40.dp,
) {
    val safeTabCount = tabs.size.coerceAtLeast(1)
    val selectedIndex = selectedTabIndex.coerceIn(0, safeTabCount - 1)
    BoxWithConstraints(
        modifier = modifier
            .width(width)
            .height(height)
            .padding(2.dp),
    ) {
        val spacing = 2.dp
        val tabWidth = ((maxWidth - spacing * (safeTabCount - 1)) / safeTabCount)
            .coerceAtLeast(0.dp)
        val indicatorOffset by animateDpAsState(
            targetValue = (tabWidth + spacing) * selectedIndex,
            animationSpec = tween(HyperOs4Tokens.Motion.selectionDurationMillis),
            label = "compactTabSelectionOffset",
        )

        MiuixSurface(
            modifier = Modifier
                .width(tabWidth)
                .fillMaxHeight()
                .offset(x = indicatorOffset),
            color = MiuixTheme.colorScheme.primary,
            shape = RoundedCornerShape(HyperOs4Tokens.Shape.capsule),
        ) {}

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember(label) { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onTabSelected(index) },
                        )
                        .semantics {
                            selected = index == selectedIndex
                            role = Role.Tab
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    MiuixText(
                        text = label,
                        color = if (index == selectedIndex) {
                            MiuixTheme.colorScheme.onPrimary
                        } else {
                            MiuixTheme.colorScheme.onSurfaceSecondary
                        },
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

/**
 * Miuix's contour tab row is the library component intended for compact
 * categorization controls. It keeps the selected indicator and its transition
 * inside Miuix instead of turning the category switch into a custom segmented
 * control.
 */
@Composable
fun LedgerMiuixTabRowWithContour(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    MiuixTabRowWithContour(
        tabs = tabs,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = onTabSelected,
        modifier = modifier,
        colors = MiuixTabRowDefaults.tabRowColors(
            backgroundColor = MiuixTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
            contentColor = MiuixTheme.colorScheme.onSurfaceSecondary,
            selectedBackgroundColor = MiuixTheme.colorScheme.surfaceVariant,
            selectedContentColor = MiuixTheme.colorScheme.onSurfaceContainer,
        ),
    )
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
) {
    val indicatorColors = MiuixProgressIndicatorDefaults.progressIndicatorColors(
        foregroundColor = color ?: MiuixTheme.colorScheme.primary,
        backgroundColor = MiuixTheme.colorScheme.surfaceVariant,
    )
    MiuixCircularProgressIndicator(
        modifier = modifier,
        strokeWidth = strokeWidth,
        colors = indicatorColors,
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
    Box(
        modifier = modifier
            .width(thickness)
            .background(color),
    )
}

@Composable
fun LedgerMiuixNavigationBar(
    modifier: Modifier = Modifier,
    selectedIndex: Int = 0,
    itemCount: Int = 3,
    color: Color = MiuixTheme.colorScheme.surface.copy(alpha = HyperOs4Tokens.Surface.floatingBarAlpha),
    content: @Composable RowScope.() -> Unit,
) {
    // Miuix FloatingNavigationBar provides the right family of component but
    // its stock geometry remains a generic toolbar. The reference has a single
    // detached capsule with a four-corner selected capsule, so keep the
    // Miuix Surface/theme/inset primitives and own only this product geometry.
    val navigationBottomInset = maxOf(
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        WindowInsets.captionBar.asPaddingValues().calculateBottomPadding(),
    )
    MiuixSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = HyperOs4Tokens.Spacing.floatingBarHorizontal,
                end = HyperOs4Tokens.Spacing.floatingBarHorizontal,
                bottom = 26.dp + navigationBottomInset,
            )
            .height(56.dp),
        color = color,
        contentColor = MiuixTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(HyperOs4Tokens.Shape.capsule),
        shadowElevation = 6.dp,
        border = BorderStroke(
            1.dp,
            MiuixTheme.colorScheme.outline.copy(alpha = HyperOs4Tokens.Surface.floatingBarBorderAlpha),
        ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            val safeItemCount = itemCount.coerceAtLeast(1)
            val itemSpacing = 4.dp
            val itemWidth = ((maxWidth - itemSpacing * (safeItemCount - 1)) / safeItemCount)
                .coerceAtLeast(0.dp)
            val targetIndex = selectedIndex.coerceIn(0, safeItemCount - 1)
            val indicatorOffset by animateDpAsState(
                targetValue = (itemWidth + itemSpacing) * targetIndex,
                animationSpec = tween(HyperOs4Tokens.Motion.selectionDurationMillis),
                label = "navigationSelectionOffset",
            )

            // A single shared indicator travels between tabs. This preserves
            // the Miuix surface/theme primitives while giving the bar the
            // HyperOS-style horizontal selection transition.
            MiuixSurface(
                modifier = Modifier
                    .width(itemWidth)
                    .fillMaxHeight()
                    .offset(x = indicatorOffset),
                color = MiuixTheme.colorScheme.surfaceVariant.copy(
                    alpha = HyperOs4Tokens.Surface.selectedItemAlpha
                ),
                shape = RoundedCornerShape(HyperOs4Tokens.Shape.capsule),
            ) {}

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                content()
            }
        }
    }
}

@Composable
fun RowScope.LedgerMiuixNavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
) {
    val contentColor = MiuixTheme.colorScheme.onSurfaceContainer
    val iconAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.45f,
        animationSpec = tween(HyperOs4Tokens.Motion.selectionDurationMillis),
        label = "navigationItemIconAlpha",
    )
    val labelAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.72f,
        animationSpec = tween(HyperOs4Tokens.Motion.selectionDurationMillis),
        label = "navigationItemLabelAlpha",
    )
    MiuixSurface(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            // Miuix Surface's default press indication briefly paints a gray
            // layer over the whole item. The shared indicator below owns the
            // selected transition, so the item uses a silent tab click path.
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics {
                this.selected = selected
                role = Role.Tab
            },
        color = Color.Transparent,
        contentColor = contentColor,
        shape = RoundedCornerShape(HyperOs4Tokens.Shape.capsule),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            MiuixIcon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor.copy(alpha = iconAlpha),
                modifier = Modifier.size(28.dp),
            )
            MiuixText(
                text = label,
                color = contentColor.copy(alpha = labelAlpha),
                fontSize = 12.sp,
                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal,
            )
        }
    }
}
