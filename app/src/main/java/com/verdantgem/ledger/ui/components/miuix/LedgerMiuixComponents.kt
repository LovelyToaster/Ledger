package com.verdantgem.ledger.ui.components.miuix

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.FloatingActionButton as MiuixFloatingActionButton
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarDisplayMode
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults as MiuixProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.RadioButton as MiuixRadioButton
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar as MiuixSmallTopAppBar
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.TabRow as MiuixTabRow
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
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
    colors: Any? = null,
    windowInsets: WindowInsets = WindowInsets.statusBars,
    titleStartPadding: Dp? = null,
    titleEndPadding: Dp? = null,
) {
    // colors and windowInsets are accepted for source compatibility with the old
    // Material 3 call sites. Layout and painting are provided by Miuix itself.
    @Suppress("UNUSED_VARIABLE")
    val ignoredParameters = colors to windowInsets
    Box(
        modifier = modifier.fillMaxWidth(),
    ) {
        MiuixSmallTopAppBar(
            title = "",
            navigationIcon = navigationIcon ?: {},
            actions = actions,
            color = MiuixTheme.colorScheme.background,
            titleColor = MiuixTheme.colorScheme.onBackground,
            defaultWindowInsetsPadding = true,
        )
        // Miuix's public TopAppBar API accepts a String title while Ledger has a
        // few contextual titles (search and selection mode). Overlay the existing
        // composable title on the real Miuix bar instead of falling back to M3.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(windowInsets)
                .height(56.dp)
                .padding(
                    start = titleStartPadding ?: if (navigationIcon == null) 16.dp else 72.dp,
                    end = titleEndPadding ?: 72.dp,
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            title()
        }
    }
}

@Composable
fun LedgerMiuixSurface(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    cornerRadius: Dp = 20.dp,
    shape: Shape? = null,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    // Material 3's tonalElevation has no direct Miuix equivalent. Miuix's
    // surface/shadow model is used instead; the parameter stays for source
    // compatibility while the actual renderer remains Miuix.
    @Suppress("UNUSED_VARIABLE")
    val ignoredTonalElevation = tonalElevation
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
            shadowElevation = shadowElevation,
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
            shadowElevation = shadowElevation,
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
 * Miuix dialog shell backed by the platform Dialog and a Miuix
 * Surface. This keeps the existing AlertDialog call shape while removing the
 * Material 3 container, elevation, and dark-mode color behavior.
 */
@Composable
fun LedgerMiuixAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(28.dp),
    containerColor: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    tonalElevation: Dp = 0.dp,
    properties: DialogProperties = DialogProperties(),
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        LedgerMiuixSurface(
            modifier = modifier.widthIn(max = 420.dp),
            shape = shape,
            color = containerColor,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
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
    val ignoredCompatibilityParameters = maxLines to minLines to shape to colors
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
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isError) {
                    MiuixTheme.colorScheme.error
                } else {
                    MiuixTheme.colorScheme.outline
                },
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
    val ignoredCompatibilityParameters = maxLines to minLines to shape to colors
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
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isError) {
                    MiuixTheme.colorScheme.error
                } else {
                    MiuixTheme.colorScheme.outline
                },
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
    cornerRadius: Dp = 20.dp,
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
    val ignoredMaterialParameters = shape to colors to elevation to border
    MiuixButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        cornerRadius = 16.dp,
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
    val buttonShape = shape ?: RoundedCornerShape(16.dp)
    val outlineColor = if (enabled) {
        MiuixTheme.colorScheme.outline
    } else {
        MiuixTheme.colorScheme.disabledOnSurface
    }
    MiuixButton(
        onClick = onClick,
        modifier = modifier.border(1.dp, outlineColor, buttonShape),
        enabled = enabled,
        cornerRadius = 16.dp,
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
    content: @Composable () -> Unit,
) {
    MiuixIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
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
) {
    val rowModifier = if (onClick == null) {
        modifier
    } else {
        modifier.clickable(enabled = enabled, onClick = onClick)
    }
    MiuixSurface(
        modifier = rowModifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        color = MiuixTheme.colorScheme.background,
        contentColor = MiuixTheme.colorScheme.onBackground,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (leadingContent != null) {
                Box(
                    modifier = Modifier.size(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides MiuixTheme.colorScheme.primary,
                        content = leadingContent,
                    )
                }
            }
            ColumnScopeRow(
                modifier = Modifier.weight(1f),
                headlineContent = headlineContent,
                supportingContent = supportingContent,
            )
            if (trailingContent != null) {
                Box(contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(
                        LocalContentColor provides MiuixTheme.colorScheme.onSurfaceSecondary,
                        content = trailingContent,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScopeRow(
    modifier: Modifier,
    headlineContent: @Composable () -> Unit,
    supportingContent: (@Composable () -> Unit)?,
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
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
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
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
fun LedgerMiuixFloatingNavigationBar(
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surfaceContainer,
    content: @Composable () -> Unit,
) {
    // Miuix's navigation bar measures to its content width. Give it a full
    // width host so the visual pill is centered on phones and remains stable
    // when the number of items or labels changes.
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        FloatingNavigationBar(
            modifier = Modifier.wrapContentWidth(),
            color = color,
            cornerRadius = 24.dp,
            shadowElevation = 8.dp,
            showDivider = false,
            defaultWindowInsetsPadding = true,
            mode = FloatingNavigationBarDisplayMode.IconAndText,
            content = content,
        )
    }
}

@Composable
fun LedgerMiuixFloatingNavigationItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
) {
    FloatingNavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = icon,
        label = label,
    )
}
