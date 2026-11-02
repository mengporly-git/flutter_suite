package de.mariushoefler.flutterenhancementsuite.utils

import com.intellij.openapi.application.ApplicationInfo
import com.intellij.openapi.extensions.PluginId
import de.mariushoefler.flutterenhancementsuite.exceptions.FlutterVersionNotFoundException
import io.flutter.FlutterUtils
import io.flutter.sdk.FlutterSdk
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

const val OUTPUT_STREAM_SIZE = 4096
const val FLUTTER_VERSION_TIMEOUT = 3L

fun fetchThisPluginVersion(builder: StringBuilder) {
    val plugin = findPluginVersion(PluginId.getId("com.mengporly.flutter_suite"))
    if (plugin != null) {
        builder.append(" • Flutter Suite plugin `").append(plugin).append("`")
    }
}

fun fetchDartPluginVersion(builder: StringBuilder) {
    val dartPlugin = findPluginVersion(PluginId.getId("Dart"))
    if (dartPlugin != null) {
        builder.append(" • Dart plugin `").append(dartPlugin).append("`")
    }
}

fun fetchFlutterPluginVersion(builder: StringBuilder) {
    val pid = FlutterUtils.getPluginId()
    val flutterPlugin = findPluginVersion(pid)
    if (flutterPlugin != null) {
        builder.append(" • Flutter plugin `").append(pid.idString).append(' ').append(flutterPlugin)
            .append("`")
    }
}

// PluginDetailsService is public starting in 2026.2. Resolve it lazily so the
// 2026.1 baseline can load the plugin without linking to a class it doesn't have.
// Version details are optional diagnostic information on older IDEs.
private fun findPluginVersion(id: PluginId): String? {
    return try {
        val serviceClass = Class.forName("com.intellij.ide.plugins.PluginDetailsService")
        val service = serviceClass.getMethod("getInstance").invoke(null)
        val details = serviceClass.getMethod("findDetails", PluginId::class.java).invoke(service, id)
        details?.javaClass?.getMethod("getVersion")?.invoke(details) as? String
    } catch (_: ReflectiveOperationException) {
        null
    }
}

fun fetchIntelliJVersion(builder: StringBuilder) {
    val applicationInfo = ApplicationInfo.getInstance()
    builder.append(applicationInfo.versionName).append(" `").append(applicationInfo.fullVersion).append("`")
}

fun getFlutterVersion(sdk: FlutterSdk): String? {
    return try {
        val flutterPath = sdk.homePath + "/bin/flutter"
        val builder = ProcessBuilder(flutterPath, "--version")
        val process = builder.start()
        if (!process.waitFor(FLUTTER_VERSION_TIMEOUT, TimeUnit.SECONDS)) {
            null
        } else {
            String(readFully(process.inputStream), StandardCharsets.UTF_8)
        }
    } catch (e: IOException) {
        throw FlutterVersionNotFoundException(e)
    }
}

@Throws(IOException::class)
private fun readFully(inputStream: InputStream): ByteArray {
    val out = ByteArrayOutputStream()
    val temp = ByteArray(OUTPUT_STREAM_SIZE)
    var count = inputStream.read(temp)
    while (count > 0) {
        out.write(temp, 0, count)
        count = inputStream.read(temp)
    }
    return out.toByteArray()
}
