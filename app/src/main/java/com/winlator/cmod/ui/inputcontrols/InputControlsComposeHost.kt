package com.winlator.cmod.ui.inputcontrols

import com.winlator.cmod.ui.theme.accentSliderColors
import com.winlator.cmod.ui.uiStr
import com.winlator.cmod.ui.theme.tabularNumbers
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import com.winlator.cmod.ui.theme.WinZSectionTitle
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.winlator.cmod.MainActivity
import com.winlator.cmod.R
import com.winlator.cmod.ui.LandscapeScreenHeader
import com.winlator.cmod.ui.PortraitMainHeader
import com.winlator.cmod.ui.theme.controlAccentColor
import kotlin.math.roundToInt
import com.winlator.cmod.ui.theme.WinZShapes
import com.winlator.cmod.ui.theme.hairlineColor
import com.winlator.cmod.ui.theme.TablerIcons
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import com.winlator.cmod.inputcontrols.StickTuning
import com.winlator.cmod.ui.theme.ThemedDialog
import com.winlator.cmod.ui.theme.ThemedDialogTitle
import androidx.compose.ui.graphics.vector.ImageVector

@Immutable
data class InputProfileItem(val id: Int, val name: String)

@Immutable
data class InputControllerItem(
    val index: Int,
    val name: String,
    val bindings: Int,
    val connected: Boolean,
    val blocked: Boolean
)

@Immutable
data class InputControlsModel(
    val profiles: List<InputProfileItem>,
    val selectedProfileId: Int,
    val opacityPercent: Int,
    val controllers: List<InputControllerItem>
)

@Stable
interface InputControlsCallbacks {
    fun onProfileSelected(profileId: Int)
    fun onOpacityChanged(percent: Int)
    fun onAddProfile()
    fun onEditProfile()
    fun onDuplicateProfile()
    fun onRemoveProfile()
    fun onImportProfile()
    fun onExportProfile()
    fun onOpenEditor()
    fun getStickTuning(): StickTuning
    fun onStickTuningChanged(tuning: StickTuning)
    fun onOpenController(index: Int)
    fun onToggleControllerBlocked(index: Int)
    fun onRemoveController(index: Int)
}

// The screen itself. Hosted directly by MainShell through InputControlsRoute
// (InputControlsRoute.kt), which owns the state and actions that InputControlsFragment used to.
// There is no view/fragment bridge for this screen anymore.
@Composable
internal fun InputControlsScreen(model: InputControlsModel, callbacks: InputControlsCallbacks) {
    val selectedName = model.profiles.firstOrNull { it.id == model.selectedProfileId }?.name ?: uiStr(R.string.ui_select_profile)
    val configuration = LocalConfiguration.current
    val landscape = configuration.screenWidthDp > configuration.screenHeightDp
    val activity = LocalContext.current as? MainActivity
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (landscape) {
            LandscapeScreenHeader()
        } else {
            PortraitMainHeader(uiStr(R.string.ui_input_controls))
        }
        if (landscape) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { ProfileSection(model, selectedName, callbacks) }
                    item { OpacityCard(model.opacityPercent, callbacks::onOpacityChanged) }
                    item { TransferActions(callbacks) }
                    item { EditorButton(callbacks) }
        item { StickSettingsButton(model, callbacks) }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    controllerItems(model.controllers, callbacks)
                }
            }
        } else {
            PortraitContent(model, selectedName, callbacks)
        }
    }
}

@Composable
private fun PortraitContent(model: InputControlsModel, selectedName: String, callbacks: InputControlsCallbacks) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // BottomNavigation floats over this list (64dp + 12dp margin) instead of sitting in
        // its own row, so it needs room to scroll its last item clear of the nav.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp + 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ProfileSection(model, selectedName, callbacks) }
        item { OpacityCard(model.opacityPercent, callbacks::onOpacityChanged) }
        item { TransferActions(callbacks) }
        item { EditorButton(callbacks) }
        item { StickSettingsButton(model, callbacks) }
        controllerItems(model.controllers, callbacks)
    }
}

private fun LazyListScope.controllerItems(
    controllers: List<InputControllerItem>,
    callbacks: InputControlsCallbacks
) {
    item {
        WinZSectionTitle(
            uiStr(R.string.ui_external_controllers),
            Modifier.padding(start = 3.dp, top = 4.dp, bottom = 2.dp)
        )
    }
    if (controllers.isEmpty()) {
        item(key = "no-controllers") {
            Box(Modifier.animateItem(fadeInSpec = null)) { EmptyControllers() }
        }
    } else {
        items(controllers, key = { controller -> "controller-${controller.index}-${controller.name}" }) { controller ->
            Box(Modifier.animateItem(fadeInSpec = null)) { ControllerCard(controller, callbacks) }
        }
    }
}

@Composable
private fun ProfileSection(model: InputControlsModel, selectedName: String, callbacks: InputControlsCallbacks) {
    SettingsCard(title = uiStr(R.string.profile)) {
        ProfilePicker(model, selectedName, callbacks)
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            RoundAction(TablerIcons.Plus, uiStr(R.string.ui_add_profile), callbacks::onAddProfile)
            Spacer(Modifier.width(10.dp))
            RoundAction(TablerIcons.Pencil, uiStr(R.string.ui_edit_profile), callbacks::onEditProfile)
            Spacer(Modifier.width(10.dp))
            RoundAction(TablerIcons.Copy, uiStr(R.string.ui_duplicate_profile), callbacks::onDuplicateProfile)
            Spacer(Modifier.width(10.dp))
            RoundAction(TablerIcons.Trash, uiStr(R.string.ui_remove_profile), callbacks::onRemoveProfile)
        }
    }
}

@Composable
private fun TransferActions(callbacks: InputControlsCallbacks) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = callbacks::onImportProfile,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = WinZShapes.Medium,
            colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
            border = BorderStroke(1.dp, hairlineColor())
        ) { Icon(TablerIcons.Download, null); Spacer(Modifier.width(8.dp)); Text(uiStr(R.string.ui_import)) }
        OutlinedButton(
            onClick = callbacks::onExportProfile,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = WinZShapes.Medium,
            colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
            border = BorderStroke(1.dp, hairlineColor())
        ) { Icon(TablerIcons.Upload, null); Spacer(Modifier.width(8.dp)); Text(uiStr(R.string.export)) }
    }
}

@Composable
private fun EditorButton(callbacks: InputControlsCallbacks) {
    Button(
        onClick = callbacks::onOpenEditor,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = WinZShapes.Medium,
        colors = ButtonDefaults.buttonColors(containerColor = controlAccentColor(), contentColor = Color.White)
    ) {
        Icon(TablerIcons.DeviceGamepad2, null)
        Spacer(Modifier.width(10.dp))
        Text(uiStr(R.string.ui_controls_editor), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun SettingsCard(
    title: String,
    trailing: (@Composable () -> Unit)? = null,
    contentSpacing: androidx.compose.ui.unit.Dp = 12.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = WinZShapes.Medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, hairlineColor())
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                trailing?.invoke()
            }
            Spacer(Modifier.height(contentSpacing))
            content()
        }
    }
}

@Composable
private fun ProfilePicker(model: InputControlsModel, selectedName: String, callbacks: InputControlsCallbacks) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = WinZShapes.Medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, hairlineColor())
        ) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(selectedName, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(TablerIcons.ChevronDown, null)
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.82f),
            shape = WinZShapes.Medium,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            val accent = controlAccentColor()
            val nonePicked = selectedName.isBlank() || model.profiles.none { it.name == selectedName }
            DropdownMenuItem(
                text = {
                    Text(
                        uiStr(R.string.ui_select_profile),
                        color = if (nonePicked) accent else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (nonePicked) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                trailingIcon = { if (nonePicked) Icon(TablerIcons.Check, null, tint = accent) },
                onClick = { expanded = false; callbacks.onProfileSelected(0) }
            )
            model.profiles.forEach { profile ->
                val isSelected = profile.name == selectedName
                DropdownMenuItem(
                    text = {
                        Text(
                            profile.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    trailingIcon = { if (isSelected) Icon(TablerIcons.Check, null, tint = accent) },
                    onClick = { expanded = false; callbacks.onProfileSelected(profile.id) }
                )
            }
        }
    }
}

@Composable
private fun RoundAction(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, hairlineColor())
    ) {
        IconButton(onClick = onClick) { Icon(icon, description, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun OpacityCard(initialPercent: Int, onOpacityChanged: (Int) -> Unit) {
    var opacity by remember(initialPercent) { mutableFloatStateOf(initialPercent.toFloat()) }
    SettingsCard(
        title = uiStr(R.string.overlay_opacity),
        trailing = { Text("${opacity.roundToInt()}%", style = MaterialTheme.typography.titleMedium.tabularNumbers(), color = MaterialTheme.colorScheme.onSurfaceVariant) },
        contentSpacing = 2.dp
    ) {
        Slider(
            value = opacity,
            onValueChange = { opacity = it },
            onValueChangeFinished = { onOpacityChanged(opacity.roundToInt()) },
            modifier = Modifier.fillMaxWidth(), valueRange = 0f..100f,
            colors = accentSliderColors()
        )
    }
}

@Composable
private fun EmptyControllers() {
    Surface(
        modifier = Modifier.fillMaxWidth(), shape = WinZShapes.Medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, hairlineColor())
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(TablerIcons.DeviceGamepad, null, modifier = Modifier.size(30.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Text(uiStr(R.string.ui_no_controllers_connected), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ControllerCard(controller: InputControllerItem, callbacks: InputControlsCallbacks) {
    Surface(
        onClick = { if (!controller.blocked) callbacks.onOpenController(controller.index) },
        modifier = Modifier.fillMaxWidth(), shape = WinZShapes.Medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, hairlineColor())
    ) {
        Row(modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(42.dp), shape = WinZShapes.Medium, color = MaterialTheme.colorScheme.surfaceVariant) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(TablerIcons.DeviceGamepad, null, tint = if (controller.connected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(controller.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(uiStr(R.string.ui_bindings_2, controller.bindings), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { callbacks.onToggleControllerBlocked(controller.index) }) {
                Text(uiStr(if (controller.blocked) R.string.ui_allow_controller else R.string.ui_block_controller))
            }
            if (controller.bindings > 0) IconButton(onClick = { callbacks.onRemoveController(controller.index) }) { Icon(TablerIcons.Trash, uiStr(R.string.ui_remove_controller)) }
            Icon(TablerIcons.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(8.dp))
        }
    }
}


// ---------- Analog stick settings (per profile) ----------

@Composable
private fun StickSettingsButton(model: InputControlsModel, callbacks: InputControlsCallbacks) {
    var open by remember { mutableStateOf(false) }
    val enabled = model.selectedProfileId > 0
    OutlinedButton(
        onClick = { open = true },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = WinZShapes.Medium,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, hairlineColor())
    ) {
        Icon(TablerIcons.DeviceGamepad, null)
        Spacer(Modifier.width(10.dp))
        Text(if (enabled) "Configure Analog Sticks" else "Configure Analog Sticks (select a profile)")
    }
    if (open) {
        StickSettingsDialog(
            initial = callbacks.getStickTuning(),
            onDismiss = { open = false },
            onSave = { callbacks.onStickTuningChanged(it); open = false }
        )
    }
}

@Composable
private fun StickSettingsDialog(initial: StickTuning, onDismiss: () -> Unit, onSave: (StickTuning) -> Unit) {
    var leftDz by remember { mutableFloatStateOf(initial.leftDeadzone * 100f) }
    var leftSens by remember { mutableFloatStateOf(initial.leftSensitivity * 100f) }
    var leftSquare by remember { mutableStateOf(initial.leftSquareDeadzone) }
    var leftInvX by remember { mutableStateOf(initial.invertLeftX) }
    var leftInvY by remember { mutableStateOf(initial.invertLeftY) }
    var rightDz by remember { mutableFloatStateOf(initial.rightDeadzone * 100f) }
    var rightSens by remember { mutableFloatStateOf(initial.rightSensitivity * 100f) }
    var rightInvX by remember { mutableStateOf(initial.invertRightX) }
    var rightInvY by remember { mutableStateOf(initial.invertRightY) }

    ThemedDialog(onDismissRequest = onDismiss) {
        ThemedDialogTitle("Configure Analog Sticks")
        Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            WinZSectionTitle("Left Analog Stick", Modifier.padding(top = 4.dp, bottom = 2.dp))
            StickSliderRow("Deadzone", leftDz, 0f, 90f) { leftDz = it }
            StickSliderRow("Sensitivity", leftSens, 0f, 100f) { leftSens = it }
            StickCheckRow("Use Square Deadzone", leftSquare) { leftSquare = it }
            StickCheckRow("Invert X Axis", leftInvX) { leftInvX = it }
            StickCheckRow("Invert Y Axis", leftInvY) { leftInvY = it }

            WinZSectionTitle("Right Analog Stick", Modifier.padding(top = 12.dp, bottom = 2.dp))
            StickSliderRow("Deadzone", rightDz, 0f, 90f) { rightDz = it }
            StickSliderRow("Sensitivity", rightSens, 0f, 100f) { rightSens = it }
            StickCheckRow("Invert X Axis", rightInvX) { rightInvX = it }
            StickCheckRow("Invert Y Axis", rightInvY) { rightInvY = it }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f).height(44.dp),
                shape = WinZShapes.Medium,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(1.dp, hairlineColor())
            ) { Text("Cancel") }
            Button(
                onClick = {
                    val t = StickTuning()
                    t.leftDeadzone = leftDz.roundToInt() / 100f
                    t.leftSensitivity = leftSens.roundToInt() / 100f
                    t.leftSquareDeadzone = leftSquare
                    t.invertLeftX = leftInvX
                    t.invertLeftY = leftInvY
                    t.rightDeadzone = rightDz.roundToInt() / 100f
                    t.rightSensitivity = rightSens.roundToInt() / 100f
                    t.invertRightX = rightInvX
                    t.invertRightY = rightInvY
                    onSave(t)
                },
                modifier = Modifier.weight(1f).height(44.dp),
                shape = WinZShapes.Medium,
                colors = ButtonDefaults.buttonColors(containerColor = controlAccentColor(), contentColor = Color.White)
            ) { Text("Save") }
        }
    }
}

@Composable
private fun StickSliderRow(label: String, value: Float, min: Float, max: Float, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(
            "${value.roundToInt()}%",
            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Slider(
        value = value,
        onValueChange = onChange,
        valueRange = min..max,
        modifier = Modifier.fillMaxWidth(),
        colors = accentSliderColors()
    )
}

@Composable
private fun StickCheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
