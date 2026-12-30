package com.opensung.launcher

import android.app.Activity
import com.android.launcher3.util.TaskbarHider
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class OpensungSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OpensungTheme {
                OpensungSettingsScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
private fun OpensungSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    var rev by remember { mutableIntStateOf(0) }
    fun refresh() { rev++ }
    BackHandler { onBack() }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(Modifier.weight(1f)) {
                    Text("Opensung Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Everything in Launcher3 is customizable here",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item("mode") {
                    val mode = remember(rev) { OpensungPrefs.mode(context) }
                    OpensungCard(
                        title = "Mode & setup",
                        subtitle = "Current mode: ${when (mode) { OpensungPrefs.MODE_VANILLA -> "Vanilla Launcher3"; OpensungPrefs.MODE_OPENSUng -> "Opensung"; else -> "Not set (Vanilla defaults)" }}",
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            OutlinedButton(
                                onClick = { OpensungPrefs.applyModePreset(context, OpensungPrefs.MODE_OPENSUng); refresh() },
                                modifier = Modifier.weight(1f),
                            ) { Text("Opensung preset") }
                            OutlinedButton(
                                onClick = { OpensungPrefs.applyModePreset(context, OpensungPrefs.MODE_VANILLA); refresh() },
                                modifier = Modifier.weight(1f),
                            ) { Text("Vanilla preset") }
                        }
                        ActionRow("Replay setup wizard", "Walk through mode, grid, icons and taskbar again", Icons.Rounded.Refresh) {
                            OpensungPrefs.resetSetup(context)
                            context.startActivity(
                                Intent(context, OpensungSetupActivity::class.java)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            )
                            activity?.finish()
                        }
                    }
                }
                item("grid") {
                    val grids = remember(rev) { OpensungPrefs.gridChoices(context) }
                    val current = remember(rev) { OpensungPrefs.currentGridName(context) }
                    OpensungCard(title = "Home layout", subtitle = "Grid and Launcher3 workspace/drawer behaviour") {
                        Text(
                            "Home grid",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 18.dp, top = 6.dp),
                        )
                        OpensungChipRow(
                            options = grids.map { it.label },
                            selectedIndex = grids.indexOfFirst { it.name == current }.coerceAtLeast(0),
                            onSelect = { idx -> OpensungPrefs.setGrid(context, grids[idx].name); refresh() },
                        )
                        OpensungSwitchRow(
                            title = "Show app labels on Home",
                            checked = remember(rev) { OpensungPrefs.showDesktopLabels(context) },
                            onChange = { OpensungPrefs.setShowDesktopLabels(context, it); refresh() },
                        )
                        OpensungSwitchRow(
                            title = "Show app labels in app drawer",
                            checked = remember(rev) { OpensungPrefs.showDrawerLabels(context) },
                            onChange = { OpensungPrefs.setShowDrawerLabels(context, it); refresh() },
                        )
                        OpensungSwitchRow(
                            title = "Lock Home layout",
                            detail = "Prevent moving, removing or rearranging icons and widgets",
                            checked = remember(rev) { OpensungPrefs.workspaceLock(context) },
                            onChange = { OpensungPrefs.setWorkspaceLock(context, it); refresh() },
                        )
                        OpensungSwitchRow(
                            title = "Allow home screen rotation",
                            detail = "Rotate the Home screen when the device is rotated",
                            checked = remember(rev) { OpensungPrefs.allowRotation(context) },
                            onChange = { OpensungPrefs.setAllowRotation(context, it); refresh() },
                        )
                        OpensungSwitchRow(
                            title = "Add new apps to Home screen",
                            checked = remember(rev) { OpensungPrefs.autoAddIcons(context) },
                            onChange = { OpensungPrefs.setAutoAddIcons(context, it); refresh() },
                        )
                        OpensungSwitchRow(
                            title = "Open keyboard when app drawer opens",
                            checked = remember(rev) { OpensungPrefs.drawerOpenKeyboard(context) },
                            onChange = { OpensungPrefs.setDrawerOpenKeyboard(context, it); refresh() },
                        )
                    }
                }
                item("icons") {
                    val shapes = remember { OpensungPrefs.shapeChoices() }
                    val currentShape = remember(rev) { OpensungPrefs.iconShape(context) }
                    OpensungCard(title = "Icon shapes • ${shapes.size - 1}", subtitle = "Adaptive icon masking applied live by Launcher3") {
                        shapes.chunked(4).forEach { row ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                            ) {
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
                }
                item("themes") {
                    OpensungCard(title = "Theme & Material You", subtitle = "Themed icons and launcher themes") {
                        OpensungSwitchRow(
                            title = "Themed icons (Home & theme)",
                            detail = "Monochrome Material You icons from Launcher3 ThemeManager",
                            checked = remember(rev) { OpensungPrefs.themedIcons(context) },
                            onChange = { OpensungPrefs.setThemedIcons(context, it); refresh() },
                        )
                        OpensungSwitchRow(
                            title = "Themed icons in app drawer",
                            detail = "Apply themed icons to all-apps search results and drawer",
                            checked = remember(rev) { OpensungPrefs.themedDrawerIcons(context) },
                            onChange = { OpensungPrefs.setThemedDrawerIcons(context, it); refresh() },
                        )
                        ActionRow("Open system Wallpaper & style", "Material You colours and system icon settings", Icons.Rounded.Refresh) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_SET_WALLPAPER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                        }
                    }
                }
                item("packs") {
                    val packs = remember(rev) { OpensungPrefs.installedPacks(context) }
                    val currentPack = remember(rev) { OpensungPrefs.iconPack(context) }
                    OpensungCard(
                        title = "Icon packs • ${packs.size - 1} installed",
                        subtitle = "ADW / Nova / Lawnchair appfilter.xml packs",
                    ) {
                        packs.forEach { pack ->
                            OpensungRadioRow(
                                title = pack.label,
                                detail = if (pack.packageName.isBlank()) "Use each app's own icon (shaped + themeable)"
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
                                OpensungPrefs.reloadModel(context)
                                refresh()
                            }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Rescan packs & rebuild icons")
                            }
                        }
                    }
                }
                item("taskbar") {
                    val hide = remember(rev) { OpensungPrefs.hideTaskbar(context) }
                    OpensungCard(title = "Samsung-style taskbar & display", subtitle = "Android 12L+ tablet taskbar") {
                        OpensungSwitchRow(
                            title = "Hide Android tablet taskbar",
                            detail = "Default ON. Tablets only: non-root hides taskbar on Home with transient swipe; Opensung module 7.1.0+ disables it everywhere via root policy (no prompt). Phones are unaffected.",
                            checked = hide,
                            onChange = {
                                OpensungPrefs.setHideTaskbar(context, it)
                                activity?.let { a -> TaskbarHider.apply(a) }
                                refresh()
                            },
                        )
                        Text(
                            if (hide) "Taskbar hidden by default. Swipe from the bottom edge on Home to reveal transient bars."
                            else "Taskbar visible — stock Android tablet behavior.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                        )
                    }
                }
                item("companions") {
                    OpensungCard(title = "Opensung & companion features", subtitle = "Integrations from LineageOS Launcher3 and the Opensung suite") {
                        ActionRow("Hidden & protected apps", "LineageOS Trust: hide or protect apps with your screen lock", Icons.Rounded.ChevronRight) {
                            runCatching {
                                context.startActivity(
                                    Intent().setClassName(context.packageName, "com.android.launcher3.lineage.trust.TrustAppsActivity")
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                        ActionRow("System Home settings", "Default Home app, home screen and system launcher options", Icons.Rounded.ChevronRight) {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                        }
                        ActionRow("Opensung Manager", "Palm rejection, S Pen tools, Edge panel and module 7.1.0+ root grant", Icons.Rounded.ChevronRight) {
                            val launch = context.packageManager.getLaunchIntentForPackage("com.smileyface.opensung")
                            if (launch != null) context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    }
                }
                item("about") {
                    OpensungCard(title = "About Opensung Launcher", subtitle = "Version ${BuildConfigVersion.value}") {
                        Text(
                            "Opensung Launcher is a universal Android 12+ non-Quickstep build of official LineageOS Launcher3 (lineage-23.0), packaged as com.opensung.launcher. Real Launcher3 workspace, folders, widgets, provider and model with added Opensung setup, icon packs, 14 icon shapes, themed icons, grid picker, label and taskbar controls.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        )
                    }
                }
                item("footer") {
                    Text(
                        "Opensung Launcher · built on LineageOS Launcher3 · no ads, no tracking",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

private object BuildConfigVersion {
    val value: String = "2.0.0"
}

@Composable
private fun ActionRow(title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(10.dp))
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}
