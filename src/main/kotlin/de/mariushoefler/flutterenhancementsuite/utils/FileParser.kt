package de.mariushoefler.flutterenhancementsuite.utils

import com.intellij.openapi.progress.ProgressManager
import com.intellij.psi.PsiFile
import com.intellij.util.text.SemVer
import de.mariushoefler.flutterenhancementsuite.exceptions.GetLatestPackageVersionException
import de.mariushoefler.flutterenhancementsuite.exceptions.PubApiCouldNotBeReachedException
import de.mariushoefler.flutterenhancementsuite.models.DependencyConstraint
import de.mariushoefler.flutterenhancementsuite.models.VersionDescription
import org.jetbrains.yaml.psi.YAMLFile
import org.jetbrains.yaml.psi.YAMLMapping
import org.jetbrains.yaml.psi.YAMLScalar
import java.io.IOException

object FileParser {
    private val dependencySections = listOf("dependencies", "dev_dependencies")
    private val versionConstraint =
        Regex("""(['"]?)(?:\^|[<>]=?\s*|=\s*)?([0-9]+\.[0-9]+\.[0-9]+(?:-[\w.-]+)?(?:\+[\w.-]+)?)\1""")

    fun collectDependencies(file: PsiFile): Map<DependencyConstraint, YAMLScalar> {
        val root = (file as? YAMLFile)?.documents?.singleOrNull()?.topLevelValue as? YAMLMapping
            ?: return emptyMap()
        return buildMap {
            for (section in dependencySections) {
                val mapping = root.getKeyValueByKey(section)?.value as? YAMLMapping ?: continue
                for (entry in mapping.keyValues) {
                    val scalar = entry.value as? YAMLScalar ?: continue
                    val text = scalar.text
                    val version = versionConstraint.matchEntire(text)?.groupValues?.get(2) ?: continue
                    put(DependencyConstraint(section, entry.keyText, text, version), scalar)
                }
            }
        }
    }

    fun checkVersions(
        dependencies: Collection<DependencyConstraint>,
        getLatestVersion: (String) -> String = PubApi::getPackageLatestVersion
    ): List<VersionDescription> = dependencies.mapNotNull { dependency ->
        ProgressManager.checkCanceled()
        val current = SemVer.parseFromText(dependency.version) ?: return@mapNotNull null
        val latestVersion = try {
            getLatestVersion(dependency.name)
        } catch (_: GetLatestPackageVersionException) {
            return@mapNotNull null
        } catch (_: PubApiCouldNotBeReachedException) {
            return@mapNotNull null
        } catch (_: IOException) {
            return@mapNotNull null
        }
        val latest = SemVer.parseFromText(latestVersion) ?: return@mapNotNull null
        val comparison = latest.compareTo(current)
        val newer = comparison > 0 || comparison == 0 && compareValues(latest.buildVersion(), current.buildVersion()) > 0
        if (newer) VersionDescription(dependency, latestVersion) else null
    }

    // Pub orders build identifiers using the same rules as prerelease identifiers.
    private fun SemVer.buildVersion(): SemVer? = buildMeta?.let { SemVer(it, 0, 0, 0, it) }
}
