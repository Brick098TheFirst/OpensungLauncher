package com.opensung.launcher

import android.app.Activity
import com.android.launcher3.R
import com.android.launcher3.util.TaskbarHider
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class OpensungSetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OpensungTheme {
                SetupWizard()
            }
        }
    }
}

private const val SETUP_PAGES = 6

@Composable
private fun SetupWizard() {
    val context = LocalContext.current
    val activity = context as? Activity
    var step by remember { mutableIntStateOf(0) }
    var rev by remember { mutableIntStateOf(0) }
    fun refresh() { rev++ }
    readRevisiting(rev)

    val accent = MaterialTheme.colorScheme.primary
    fun finishSetup(openSettings: Boolean = false) {
        OpensungPrefs.finishSetup(context)
        OpensungPrefs.reloadModel(context)
        if (openSettings) {
            context.startActivity(
                Intent(context, OpensungSettingsActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        } else {
            context.startActivity(
                Intent(context, Class.forName("com.android.launcher3.Launcher"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
        activity?.finish()
    }

    BackHandler(enabled = step > 0) { step-- }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.16f),
                            MaterialTheme.colorScheme.background,
                        )
                    )
                )
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // top bar
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = accent.copy(alpha = 0.16f)) {
                            Text(
                                "OPENSUng SETUP  ${step + 1} / $SETUP_PAGES".uppercase(),
                                color = accent,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = {
                            if (OpensungPrefs.mode(context).isBlank()) {
                                OpensungPrefs.applyModePreset(context, OpensungPrefs.MODE_VANILLA)
                            }
                            finishSetup()
                        }) { Text("Skip") }
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (step + 1f) / SETUP_PAGES },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = accent,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f),
                    )
                }

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (slideInHorizontally(tween(300)) { it / 5 * dir } + fadeIn(tween(220))).togetherWith(
                            slideOutHorizontally(tween(220)) { -it / 6 * dir } + fadeOut(tween(140))
                        )
                    },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    label = "setup-page",
                ) { page ->
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                    ) {
                        when (page) {
                            0 -> SetupWelcome()
                            1 -> SetupMode(context, rev, ::refresh)
                            2 -> SetupLayout(context, rev, ::refresh)
                            3 -> SetupIcons(context, rev, ::refresh)
                            4 -> SetupTaskbar(context, rev, ::refresh)
                            else -> SetupDone(context, rev)
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    if (step > 0) {
                        OutlinedButton(onClick = { step-- }) { Text("Back") }
                    }
                    Spacer(Modifier.weight(1f))
                    if (step < SETUP_PAGES - 1) {
                        Button(onClick = {
                            if (step == 1 && OpensungPrefs.mode(context).isBlank()) {
                                OpensungPrefs.applyModePreset(context, OpensungPrefs.MODE_VANILLA)
                                refresh()
                            }
                            step++
                        }) {
                            Text("Next")
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        Button(onClick = { finishSetup() }) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open Launcher")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun readRevisiting(rev: Int) {
    // Reading the revision triggers recomposition after preference writes.
    @Suppress("UNUSED_VARIABLE")
    val ignored = rev
}

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SetupWelcome() {
    Surface(
        shape = RoundedCornerShape(34.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth().height(230.dp).padding(vertical = 8.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF21164A), Color(0xFF5B2EC4), Color(0xFFB53F8F))
                    )
                )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White.copy(alpha = 0.16f)),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_opensung_fg),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(68.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Opensung Launcher", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Built on LineageOS Launcher3 · Android 12+", color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    PageHeading(
        "Welcome",
        "This quick setup lets you choose a pure vanilla Launcher3 experience or the Opensung experience with One UI-inspired extras — then customize everything later in Opensung Launcher settings.",
    )
    OpensungCard(title = "What you can configure") {
        FeatureRow(Icons.Rounded.AutoAwesome, "Opensung or Vanilla", "Pick a starting point; change it any time.")
        FeatureRow(Icons.Rounded.Tune, "Grid & layout", "Home grid, labels, rotation, lock, auto-add apps.")
        FeatureRow(Icons.Rounded.Palette, "Icons & shapes", "ADW/Nova/Lawnchair icon packs, themed icons, 14 shapes.")
        FeatureRow(Icons.Rounded.Star, "Samsung-style taskbar", "Hide the Android tablet taskbar by default.")
        FeatureRow(Icons.Rounded.Settings, "Everything customizable", "Live settings backed by Launcher3 preferences.")
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, title: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SetupMode(context: android.content.Context, rev: Int, refresh: () -> Unit) {
    val mode = remember(rev) { OpensungPrefs.mode(context) }
    PageHeading(
        "Choose your starting point",
        "Vanilla keeps stock LineageOS Launcher3 defaults. Opensung enables the One UI-inspired preset: squircle icons, themed icons and all customization unlocked. You can change or fine-tune everything in the next pages and in settings.",
    )
    ModeCard(
        title = "Opensung",
        badge = "Recommended",
        detail = "Samsung / One UI inspired: squircle icon shape, themed icons (home + drawer), labels on, modern customization, taskbar hidden on Home. Every Opensung setting available.",
        selected = mode == OpensungPrefs.MODE_OPENSUng,
    ) {
        OpensungPrefs.applyModePreset(context, OpensungPrefs.MODE_OPENSUng)
        refresh()
    }
    Spacer(Modifier.height(10.dp))
    ModeCard(
        title = "Vanilla Launcher3",
        badge = "Stock defaults",
        detail = "Same look and behavior as default LineageOS Launcher3/Trebuchet: system icon shape, full-color icons, labels on. You can still enable any Opensung feature later.",
        selected = mode == OpensungPrefs.MODE_VANILLA,
    ) {
        OpensungPrefs.applyModePreset(context, OpensungPrefs.MODE_VANILLA)
        refresh()
    }
    Spacer(Modifier.height(10.dp))
    OpensungCard {
        Text(
            when (mode) {
                OpensungPrefs.MODE_VANILLA -> "Mode: Vanilla Launcher3 — stock LineageOS Launcher3 defaults. You can still fine-tune everything on the next pages and in settings."
                OpensungPrefs.MODE_OPENSUng -> "Mode: Opensung — One UI-inspired preset applied. Every switch on the following pages adjusts the real Launcher3 preference."
                else -> "Pick a mode above to continue. If you skip or press Next without choosing, Vanilla Launcher3 defaults are used."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun ModeCard(title: String, badge: String, detail: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
        border = androidx.compose.foundation.BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Surface(shape = CircleShape, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest) {
                    Text(
                        badge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (selected) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Selected", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SetupLayout(context: android.content.Context, rev: Int, refresh: () -> Unit) {
    val grids = remember(rev) { OpensungPrefs.gridChoices(context) }
    val currentGrid = remember(rev) { OpensungPrefs.currentGridName(context) }
    PageHeading("Home & app drawer", "Choose the home grid and what Launcher3 shows. Changes apply immediately.")
    OpensungCard(title = "Home grid", subtitle = "Workspace columns × rows available on this device") {
        val options = grids.map { it.label }
        val selected = grids.indexOfFirst { it.name == currentGrid }.coerceAtLeast(0)
        OpensungChipRow(options = options, selectedIndex = selected, onSelect = { idx ->
            OpensungPrefs.setGrid(context, grids[idx].name)
            refresh()
        })
        Text(
            "Current: ${grids.getOrNull(selected)?.label ?: currentGrid} — changing grid migrates your existing items automatically.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
        )
    }
    Spacer(Modifier.height(10.dp))
    OpensungCard(title = "Labels & behaviour") {
        OpensungSwitchRow(
            title = "Show app labels on Home",
            checked = remember(rev) { OpensungPrefs.showDesktopLabels(context) },
            onChange = { on -> OpensungPrefs.setShowDesktopLabels(context, on); refresh() },
        )
        OpensungSwitchRow(
            title = "Show app labels in app drawer",
            checked = remember(rev) { OpensungPrefs.showDrawerLabels(context) },
            onChange = { on -> OpensungPrefs.setShowDrawerLabels(context, on); refresh() },
        )
        OpensungSwitchRow(
            title = "Lock Home layout",
            checked = remember(rev) { OpensungPrefs.workspaceLock(context) },
            onChange = { on -> OpensungPrefs.setWorkspaceLock(context, on); refresh() },
        )
        OpensungSwitchRow(
            title = "Allow home screen rotation",
            checked = remember(rev) { OpensungPrefs.allowRotation(context) },
            onChange = { on -> OpensungPrefs.setAllowRotation(context, on); refresh() },
        )
        OpensungSwitchRow(
            title = "Add new apps to Home screen",
            checked = remember(rev) { OpensungPrefs.autoAddIcons(context) },
            onChange = { on -> OpensungPrefs.setAutoAddIcons(context, on); refresh() },
        )
        OpensungSwitchRow(
            title = "Open keyboard when app drawer opens",
            checked = remember(rev) { OpensungPrefs.drawerOpenKeyboard(context) },
            onChange = { on -> OpensungPrefs.setDrawerOpenKeyboard(context, on); refresh() },
        )
    }
}

@Composable
private fun SetupIcons(context: android.content.Context, rev: Int, refresh: () -> Unit) {
    val shapes = remember { OpensungPrefs.shapeChoices() }
    val currentShape = remember(rev) { OpensungPrefs.iconShape(context) }
    val packs = remember(rev) { OpensungPrefs.installedPacks(context) }
    val currentPack = remember(rev) { OpensungPrefs.iconPack(context) }
    PageHeading("Icons & shapes", "Pick an icon pack, icon shape and themed icons. All changes reload Launcher3 icons live.")
    OpensungCard(title = "Icon shape • ${shapes.size - 1} shapes") {
        shapes.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
                row.forEach { shape ->
                    OpensungShapePreview(
                        key = shape.key,
                        selected = shape.key == currentShape,
                        title = shape.title,
                        onClick = { OpensungPrefs.setIconShape(context, shape.key); refresh() },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    OpensungCard(title = "Themed icons") {
        OpensungSwitchRow(
            title = "Themed icons (Home & theme)",
            detail = "Monochrome Material You tinting via Launcher3 ThemeManager",
            checked = remember(rev) { OpensungPrefs.themedIcons(context) },
            onChange = { on -> OpensungPrefs.setThemedIcons(context, on); refresh() },
        )
        OpensungSwitchRow(
            title = "Themed icons in app drawer",
            detail = "Use themed icons inside the all-apps drawer",
            checked = remember(rev) { OpensungPrefs.themedDrawerIcons(context) },
            onChange = { on -> OpensungPrefs.setThemedDrawerIcons(context, on); refresh() },
        )
    }
    Spacer(Modifier.height(10.dp))
    OpensungCard(
        title = "Icon packs • ADW / Nova / Lawnchair compatible",
        subtitle = "${packs.size - 1} installed pack(s) detected",
    ) {
        packs.forEach { pack ->
            OpensungRadioRow(
                title = pack.label,
                detail = if (pack.packageName.isBlank()) "Use each app's own icon (still shaped and themeable)"
                else "${pack.packageName} · ${pack.mappedCount} mapped icons",
                selected = pack.packageName == currentPack,
                onClick = {
                    OpensungPrefs.setIconPack(context, pack.packageName)
                    refresh()
                },
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
            TextButton(onClick = {
                OpensungIconPack.invalidate()
                refresh()
            }) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Rescan icon packs")
            }
        }
    }
}

@Composable
private fun SetupTaskbar(context: android.content.Context, rev: Int, refresh: () -> Unit) {
    val hide = remember(rev) { OpensungPrefs.hideTaskbar(context) }
    PageHeading(
        "Samsung-style taskbar control",
        "Opensung hides the Android tablet taskbar by default, giving your Home screen a cleaner One UI-style canvas.",
    )
    OpensungCard(title = "Android tablet taskbar") {
        OpensungSwitchRow(
            title = "Hide Android tablet taskbar",
            detail = "Default ON. On tablets (Android 12L+) hides the taskbar/navigation inset on Home; with Opensung module 7.1.0+ (root) it is disabled across apps and reboots too. Phones are unaffected.",
            checked = hide,
            onChange = { on ->
                OpensungPrefs.setHideTaskbar(context, on)
                (context as? Activity)?.let { TaskbarHider.apply(it) }
                refresh()
            },
        )
        Text(
            if (hide) "Taskbar hiding is ON. On Home, swipe from the bottom edge to reveal transient bars. Without root no superuser prompt is ever shown; with the Opensung Manager module installed, root access is pre-granted and applied silently."
            else "Taskbar hiding is OFF — Launcher3 behaves like the stock Android tablet launcher.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
        )
    }
    Spacer(Modifier.height(10.dp))
    OpensungCard(title = "Samsung-inspired extras") {
        FeatureRow(Icons.Rounded.Palette, "One UI squircle & 14 shapes", "Change icon shapes live with full Launcher3 adaptive masking.")
        FeatureRow(Icons.Rounded.AutoAwesome, "Themed icons", "Material You monochrome icons on Home and drawer.")
        FeatureRow(Icons.Rounded.Tune, "Lightweight & fast", "Real Launcher3 model, DB, widgets and folders — nothing faked.")
        FeatureRow(Icons.Rounded.Star, "More in Settings", "Replay setup, icon packs, grid, labels, lock and taskbar any time.")
    }
}

@Composable
private fun SetupDone(context: android.content.Context, rev: Int) {
    val mode = remember(rev) { OpensungPrefs.mode(context) }
    val grid = remember(rev) { OpensungPrefs.currentGridName(context) }
    val shape = remember(rev) { OpensungPrefs.iconShape(context).ifBlank { "System default" } }
    val pack = remember(rev) { OpensungPrefs.iconPack(context).ifBlank { "System default" } }
    val hide = remember(rev) { OpensungPrefs.hideTaskbar(context) }
    val themed = remember(rev) { OpensungPrefs.themedIcons(context) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, Color(0xFF22A06B)))),
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("You're all set", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Opensung Launcher is ready. Everything can be changed later in Opensung Settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )
    }
    Spacer(Modifier.height(8.dp))
    OpensungCard(title = "Your setup") {
        SummaryRow("Mode", when (mode) {
            OpensungPrefs.MODE_VANILLA -> "Vanilla Launcher3"
            OpensungPrefs.MODE_OPENSUng -> "Opensung"
            else -> "Vanilla Launcher3 (default)"
        })
        SummaryRow("Grid", grid.ifBlank { "Default" })
        SummaryRow("Icon shape", shape)
        SummaryRow("Icon pack", pack)
        SummaryRow("Themed icons", if (themed) "On" else "Off")
        SummaryRow("Hide Android taskbar", if (hide) "On" else "Off")
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(130.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
    }
}
