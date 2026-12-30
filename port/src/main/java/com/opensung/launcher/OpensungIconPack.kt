package com.opensung.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.util.Log
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.util.concurrent.ConcurrentHashMap

/**
 * ADW / Nova / Lawnchair-compatible icon pack support for the Launcher3 icon pipeline.
 * Reads appfilter.xml from res/xml, res/raw or assets and maps package/component -> drawable.
 */
object OpensungIconPack {
    private const val TAG = "OpensungIconPack"

    data class PackInfo(val packageName: String, val label: String, val mappedCount: Int)
    data class PackData(
        val components: Map<String, String>,
        val packageFallback: Map<String, String>,
    )

    private val cache = ConcurrentHashMap<String, PackData?>()

    @JvmStatic
    fun installedPacks(c: Context): List<PackInfo> {
        val pm = c.packageManager
        val found = LinkedHashMap<String, PackInfo>()
        val actions = listOf("org.adw.launcher.THEMES", "com.novalauncher.THEME", "com.gau.go.launcherex.theme")
        for (action in actions) {
            val intents = listOf(Intent(action), Intent(action).addCategory(Intent.CATEGORY_DEFAULT))
            for (intent in intents) {
                val resolved = runCatching { pm.queryIntentActivities(intent, PackageManager.GET_META_DATA) }.getOrDefault(emptyList())
                for (ri in resolved) {
                    val pkg = ri.activityInfo?.packageName ?: continue
                    if (pkg == c.packageName) continue
                    if (pkg in found) continue
                    val label = runCatching { ri.loadLabel(pm).toString() }.getOrNull()
                        ?: runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
                    val data = load(c, pkg)
                    found[pkg] = PackInfo(pkg, label, data?.components?.size ?: 0)
                }
            }
        }
        val selected = OpensungPrefs.iconPack(c)
        if (selected.isNotBlank() && selected !in found) {
            val label = runCatching { pm.getApplicationLabel(pm.getApplicationInfo(selected, 0)).toString() }.getOrDefault(selected)
            val data = load(c, selected)
            found[selected] = PackInfo(selected, label, data?.components?.size ?: 0)
        }
        return found.values.sortedBy { it.label.lowercase() }
    }

    @JvmStatic
    fun load(c: Context, pkg: String): PackData? {
        if (pkg.isBlank()) return null
        cache[pkg]?.let { return it }
        if (cache.containsKey(pkg)) return null
        val data = runCatching { loadInternal(c, pkg) }.getOrNull()
        cache[pkg] = data
        return data
    }

    @JvmStatic
    fun invalidate() = cache.clear()

    private fun loadInternal(c: Context, pkg: String): PackData? {
        val res = c.packageManager.getResourcesForApplication(pkg)
        var parser: XmlPullParser? = null
        val xmlId = res.getIdentifier("appfilter", "xml", pkg)
        if (xmlId != 0) parser = runCatching { res.getXml(xmlId) }.getOrNull()
        if (parser == null) {
            val rawId = res.getIdentifier("appfilter", "raw", pkg)
            if (rawId != 0) {
                runCatching {
                    val p = Xml.newPullParser()
                    p.setInput(res.openRawResource(rawId), "utf-8")
                    parser = p
                }
            }
        }
        if (parser == null) {
            runCatching {
                val p = Xml.newPullParser()
                p.setInput(res.assets.open("appfilter.xml"), "utf-8")
                parser = p
            }
        }
        val p = parser ?: return null
        val components = HashMap<String, String>()
        val packageMap = HashMap<String, String>()
        var event = p.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && p.name?.equals("item", ignoreCase = true) == true) {
                val rawComp = p.getAttributeValue(null, "component")
                val drawable = p.getAttributeValue(null, "drawable")?.trim()?.takeIf { it.isNotEmpty() }
                if (!rawComp.isNullOrBlank() && drawable != null) {
                    val comp = normalize(rawComp)
                    if (comp != null) {
                        components.putIfAbsent(comp, drawable)
                        val pkgName = comp.substringBefore('/')
                        packageMap.putIfAbsent(pkgName, drawable)
                    }
                }
            }
            event = p.next()
        }
        return PackData(components, packageMap)
    }

    private fun normalize(raw: String): String? {
        val s = raw.trim().removePrefix("ComponentInfo{").removeSuffix("}")
        val slash = s.indexOf('/')
        if (slash <= 0) return null
        val pkg = s.substring(0, slash).trim()
        var cls = s.substring(slash + 1).trim()
        if (cls.startsWith(".")) cls = pkg + cls
        return "$pkg/$cls"
    }

    /** Called from LauncherIconProvider.getIcon(ComponentInfo, int) for launcher activities. */
    @JvmStatic
    fun iconForComponent(c: Context, packageName: String, className: String?): Drawable? {
        val selected = OpensungPrefs.iconPack(c)
        if (selected.isBlank()) return null
        val data = runCatching { load(c, selected) }.getOrNull() ?: return null
        val comp = normalizeComponent(packageName, className)
        val drawableName = (comp?.let { data.components[it] })
            ?: data.packageFallback[packageName]
            ?: return null
        return loadPackDrawable(c, selected, drawableName)
    }

    /** Called from LauncherIconProvider.loadAppInfoIcon. */
    @JvmStatic
    fun iconForApp(c: Context, info: ApplicationInfo): Drawable? {
        val selected = OpensungPrefs.iconPack(c)
        if (selected.isBlank()) return null
        val data = runCatching { load(c, selected) }.getOrNull() ?: return null
        val pm = c.packageManager
        val launchComp = runCatching {
            pm.getLaunchIntentForPackage(info.packageName)?.component?.let {
                normalizeComponent(it.packageName, it.className)
            }
        }.getOrNull()
        val drawableName = (launchComp?.let { data.components[it] })
            ?: data.packageFallback[info.packageName]
            ?: return null
        return loadPackDrawable(c, selected, drawableName)
    }

    private fun normalizeComponent(packageName: String, className: String?): String? {
        if (packageName.isBlank() || className.isNullOrBlank()) return null
        var cls = className.trim()
        if (cls.startsWith(".")) cls = packageName + cls
        else if (!cls.contains(".")) cls = "$packageName.$cls"
        return "$packageName/$cls"
    }

    private fun loadPackDrawable(c: Context, packPkg: String, drawableName: String): Drawable? {
        return try {
            val pm = c.packageManager
            val res = pm.getResourcesForApplication(packPkg)
            val id = res.getIdentifier(drawableName, "drawable", packPkg).takeIf { it != 0 }
                ?: res.getIdentifier(drawableName, "mipmap", packPkg)
            if (id == 0) null
            else runCatching { res.getDrawable(id, c.theme) }.getOrNull()
                ?: runCatching { @Suppress("DEPRECATION") res.getDrawable(id) }.getOrNull()
        } catch (t: Throwable) {
            Log.d(TAG, "pack drawable failed: ${t.message}")
            null
        }
    }

    @JvmStatic
    fun selectedPack(c: Context): String = OpensungPrefs.iconPack(c)
}
