import org.jetbrains.changelog.Changelog
import org.jetbrains.changelog.markdownToHTML
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask.FailureLevel
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

fun properties(key: String) = providers.gradleProperty(key)
fun environment(key: String) = providers.environmentVariable(key)

plugins {
    id("java")
    alias(libs.plugins.kotlin)
    alias(libs.plugins.gradleIntelliJPlugin)
    alias(libs.plugins.changelog)
    alias(libs.plugins.kover)
}

group = properties("pluginGroup").get()
version = properties("pluginVersion").get()

repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}

dependencies {
    implementation(libs.annotations)
    implementation(libs.retrofit)
    implementation(libs.gsonConverter)
    implementation(libs.scalarsConverter)
    testImplementation("junit:junit:4.13.2")

    intellijPlatform {
        testFramework(TestFrameworkType.Platform)
        val localPath = properties("platformLocalPath")
        if (localPath.isPresent) {
            local(localPath.get())
        } else {
            create(properties("platformType"), properties("platformVersion"))
        }
        bundledPlugins(properties("platformBundledPlugins").map { it.split(',').map(String::trim) })
        val localPlugins = properties("platformLocalPlugins")
        if (localPlugins.isPresent) {
            localPlugins.get().split(',').map(String::trim).forEach { localPlugin(it) }
        } else {
            plugins(properties("platformPlugins").map { it.split(',').map(String::trim) })
        }
        pluginVerifier()
        zipSigner()
    }
}

// 2026.1 runs on Java 21; keep the output compatible when building with a newer JDK.
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}
kotlin {
    jvmToolchain(properties("javaVersion").get().toInt())
    compilerOptions { jvmTarget = JvmTarget.JVM_21 }
}

intellijPlatform {
    pluginConfiguration {
        name = properties("pluginName")
        version = properties("pluginVersion")
        ideaVersion {
            sinceBuild = properties("pluginSinceBuild")
            untilBuild = provider { null }
        }
        description = providers.fileContents(layout.projectDirectory.file("README.md")).asText.map {
            val start = "<!-- Plugin description -->"
            val end = "<!-- Plugin description end -->"
            with(it.lines()) {
                require(containsAll(listOf(start, end))) { "Plugin description section not found in README.md" }
                subList(indexOf(start) + 1, indexOf(end)).joinToString("\n").let(::markdownToHTML)
            }
        }
        val changelog = project.changelog
        changeNotes = properties("pluginVersion").map { pluginVersion ->
            with(changelog) {
                renderItem(
                    (getOrNull(pluginVersion) ?: getUnreleased()).withHeader(false).withEmptySections(false),
                    Changelog.OutputType.HTML,
                )
            }
        }
    }
    signing {
        certificateChain = environment("CERTIFICATE_CHAIN")
        privateKey = environment("PRIVATE_KEY")
        password = environment("PRIVATE_KEY_PASSWORD")
    }
    publishing {
        token = environment("PUBLISH_TOKEN")
        channels = properties("pluginVersion").map { listOf(it.split('-').getOrElse(1) { "default" }.split('.').first()) }
    }
    pluginVerification {
        failureLevel = listOf(
            FailureLevel.COMPATIBILITY_PROBLEMS,
            FailureLevel.INVALID_PLUGIN,
            FailureLevel.MISSING_DEPENDENCIES,
            FailureLevel.INTERNAL_API_USAGES,
            FailureLevel.OVERRIDE_ONLY_API_USAGES,
        )
        ides {
            val localPath = properties("verificationLocalPath")
            if (localPath.isPresent) {
                localPath.get().split(',').map(String::trim).forEach { local(it) }
            } else {
                create("IU", "2026.1.5.1")
                create("IU", "2026.2.4")
                create("IU", "2026.3")
            }
        }
    }
}

changelog {
    groups.empty()
    repositoryUrl = properties("pluginRepositoryUrl")
}

kover { reports { total { xml { onCheck = true } } } }

// Ship the exact corresponding source and build files with every GPL release.
val sourceDistribution by tasks.registering(Zip::class) {
    archiveFileName = "flutter-suite-source.zip"
    destinationDirectory = layout.buildDirectory.dir("sourceDistribution")
    from(layout.projectDirectory) {
        include("src/**", "gradle/**", "gradlew", "gradlew.bat")
        include("build.gradle.kts", "settings.gradle.kts", "gradle.properties")
        include("LICENSE", "README.md", "CHANGELOG.md", "SNIPPETS.md")
    }
}

tasks {
    processResources {
        from(sourceDistribution) { into("META-INF") }
        from("LICENSE") { into("META-INF") }
    }
    wrapper { gradleVersion = properties("gradleVersion").get() }
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile>().configureEach {
        compilerOptions.jvmTarget = JvmTarget.JVM_21
    }
    test { useJUnit() }
    publishPlugin { dependsOn("patchChangelog") }
}
