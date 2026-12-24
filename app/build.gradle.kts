import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.instrumentation.AsmClassVisitorFactory
import com.android.build.api.instrumentation.ClassContext
import com.android.build.api.instrumentation.ClassData
import com.android.build.api.instrumentation.FramesComputationMode
import com.android.build.api.instrumentation.InstrumentationParameters
import com.android.build.api.instrumentation.InstrumentationScope
import com.android.build.api.variant.BuiltArtifactsLoader
import java.io.ByteArrayOutputStream
import java.io.FileInputStream
import java.util.Properties
import javax.inject.Inject
import org.gradle.process.ExecOperations
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.Label
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.baselineprofile)
    alias(libs.plugins.detekt)
    alias(libs.plugins.roborazzi)
}

// Local release signing. keystore.properties (gitignored) points at a keystore outside the repo.
// Without it, release builds fall back to the debug key so they still install.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) FileInputStream(f).use { load(it) }
}

android {
    namespace = "dev.nerzouille.koan"
    // AC 160 requires compiling against 37.2 (minor SDK release).
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "dev.nerzouille.koan"
        // Android 11: no live blur below 12 (DeviceProfile.liveBlur); arm64 only all the same.
        minSdk = 30
        targetSdk = 37
        // versionCode only goes up: 2 was the m3 build already on the phone, 7 the Android 11
        // preview (0.2.2-preview.1).
        versionCode = 13
        versionName = "1.0.0-beta.4"
        // GeckoView-omni ships every ABI; both owner phones are arm64. `-Pkoan.emulatorAbi` adds
        // x86_64 for emulator test runs only, never for a build that goes on a phone.
        ndk {
            abiFilters += "arm64-v8a"
            if (project.hasProperty("koan.emulatorAbi")) abiFilters += "x86_64"
        }
    }

    signingConfigs {
        if (keystoreProps["storeFile"] != null) {
            create("release") {
                storeFile = file(keystoreProps["storeFile"] as String)
                storePassword = keystoreProps["storePassword"] as String
                keyAlias = keystoreProps["keyAlias"] as String
                keyPassword = keystoreProps["keyPassword"] as String
            }
        }
    }

    // The friends build ("Koan Friends"): a key of its own, outside the repo, always the same so a
    // later test build updates over the last one. Never the release key, never the debug one.
    val testersKey = File(System.getProperty("user.home"), ".android/koan-testers.jks")
    val testersProps = File(testersKey.parentFile, "koan-testers.properties")
    if (testersKey.exists() && testersProps.exists()) {
        signingConfigs.create("testers") {
            val password = Properties().apply { FileInputStream(testersProps).use { load(it) } }.getProperty("storePassword")
            storeFile = testersKey
            storePassword = password
            keyAlias = "testers"
            keyPassword = password
        }
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
            proguardFiles("proguard-rules.pro")
            signingConfig = if (keystoreProps["storeFile"] != null) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
        debug {
            applicationIdSuffix = ".debug"
        }
        // Fast test installs (CLAUDE.md "Test builds"): release-signed, same id, so it installs over
        // the real app and its data; not debuggable; but no R8 and no resource shrinking, so an
        // incremental build is quick. Never for performance checks or releases.
        create("dev") {
            initWith(getByName("release"))
            optimization {
                enable = false
            }
            isDebuggable = false
            matchingFallbacks += "release"
        }
        // The release build under its own id ("Koan Test"), debug-signed: a side install with its
        // own data and account, for first-run checks and the two-way sync tests on the test
        // Mozilla account (docs/SYNC_WRITE.md "Test plan"). Never touches the real app's data.
        create("staging") {
            initWith(getByName("release"))
            applicationIdSuffix = ".staging"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }
    // For a few friends before a release: the release build under its own id and name, next to the
    // real Koan. Unsigned (so it won't install) without its key, rather than signed with another.
    buildTypes.create("friends") {
        initWith(buildTypes.getByName("release"))
        applicationIdSuffix = ".friends"
        signingConfig = signingConfigs.findByName("testers")
        matchingFallbacks += "release"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        // BuildConfig.DEBUG gates the dev menu items.
        buildConfig = true
    }
    testOptions {
        // Ported sync code calls android.util.Log; JVM tests get no-op stubs.
        unitTests.isReturnDefaultValues = true
        // Robolectric tests read the merged manifest and resources (and Room's schemas below).
        unitTests.isIncludeAndroidResources = true
        // Without reference/Z-Sync the fixture tests skip instead of failing (see README), except
        // with -Pkoan.requireContract=true (CI), where a missing clone fails the build (audit 9.4).
        val contractPresent = rootProject.file("reference/Z-Sync/shared/contract").isDirectory
        if (providers.gradleProperty("koan.requireContract").orNull == "true" && !contractPresent) {
            throw GradleException("koan.requireContract: clone Z-Sync into reference/Z-Sync first")
        }
        unitTests.all { it.systemProperty("koan.zsync.contract", contractPresent) }
    }
    sourceSets {
        // Room's exported schemas for MigrationTestHelper: unit tests only see the debug variant's
        // merged assets, so they go there (the rarely used `.debug` build; never dev, staging or release).
        getByName("debug") {
            assets.srcDir("$projectDir/schemas")
        }
        getByName("test") {
            // Z-Sync's golden fixtures, read in place (never copied or edited). Leaf dirs so the
            // JSON lands at the classpath root, as Z-Sync's FixtureLoader expects.
            val contract = rootProject.file("reference/Z-Sync/shared/contract")
            listOf("fixtures/crypto", "fixtures/wire", "fixtures/auth", "http")
                .forEach { resources.srcDir(contract.resolve(it)) }
        }
    }
    // CI runs lintDebug. Issues already in the baseline are ignored; only new ones fail.
    // Refresh it after fixing old ones: ./gradlew :app:updateLintBaselineDebug
    lint {
        baseline = file("lint-baseline.xml")
        abortOnError = true
        checkDependencies = false
    }
    // UI strings are English only (CLAUDE.md): the libraries' translations stay out.
    androidResources {
        localeFilters += "en"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        jniLibs {
            // Never loaded: megazord is Nimbus's native side (Koan runs no experiments; only its
            // Kotlin flag classes are used). ~22 MB off the APK and the install. Gecko's crash
            // libraries stay: GeckoView starts its CrashHelper process at every launch, and that
            // process crashes without libcrashhelper.so (tried 2026-10-29).
            excludes += "**/libmegazord.so"
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// Static analysis (CI). Plain `./gradlew :app:detekt` (no type resolution: fast, no compile).
// Findings already in the baseline are ignored; only new ones fail. After fixing old ones:
// ./gradlew :app:detektBaseline
detekt {
    source.setFrom("src/main/java", "src/test/java")
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    baseline = rootProject.file("config/detekt/baseline.xml")
    parallel = true
}

// Golden images (src/test/java/.../screenshots): `-Proborazzi.test.record=true` writes them,
// `-Proborazzi.test.verify=true` compares (CI); plain `testDebugUnitTest` only renders them.
roborazzi {
    outputDir.set(file("src/test/screenshots"))
}

/**
 * Fails a shrunk build (release, staging) whose APK lost Zen space icons: ZenIcon loads the zen_*
 * drawables by name, which the resource shrinker can't see (res/raw/keep.xml keeps them).
 */
abstract class CheckZenIcons : DefaultTask() {
    @get:InputFiles abstract val apkDir: DirectoryProperty
    @get:Internal abstract val loader: Property<BuiltArtifactsLoader>
    @get:InputFile abstract val aapt2: RegularFileProperty
    @get:Input abstract val expected: Property<Int>
    @get:OutputFile abstract val report: RegularFileProperty
    @get:Inject abstract val exec: ExecOperations

    @TaskAction fun check() {
        val apk = loader.get().load(apkDir.get())?.elements?.firstOrNull()?.outputFile
            ?: throw GradleException("checkZenIcons: no APK found")
        val out = ByteArrayOutputStream()
        exec.exec {
            commandLine(aapt2.get().asFile.absolutePath, "dump", "resources", apk)
            standardOutput = out
        }
        val found = Regex("""drawable/zen_\w+""").findAll(out.toString()).map { it.value }.toSet().size
        if (found < expected.get()) {
            throw GradleException("checkZenIcons: $found of ${expected.get()} zen_* drawables in $apk (res/raw/keep.xml?)")
        }
        report.get().asFile.writeText("zen_* drawables: $found of ${expected.get()}\n")
    }
}

/**
 * GeckoView parses a page's intent:// link before Koan sees it, and its IntentUtils.getSafeIntent only
 * expects URISyntaxException: any other parse error ends the app (GeckoView 161 and 162). This makes
 * that one method treat every parse error as an unsafe link, which GeckoView then refuses by itself.
 * Checked by GeckoIntentParseTest. If an update changes the method, the build fails here: look at
 * the new code, and drop this once GeckoView catches the error itself.
 */
abstract class GeckoIntentParseFix : AsmClassVisitorFactory<InstrumentationParameters.None> {
    override fun isInstrumentable(classData: ClassData) = classData.className == "org.mozilla.gecko.util.IntentUtils"

    override fun createClassVisitor(classContext: ClassContext, nextClassVisitor: ClassVisitor): ClassVisitor =
        object : ClassVisitor(Opcodes.ASM9, nextClassVisitor) {
            private var widened = 0

            override fun visitMethod(access: Int, name: String, descriptor: String, signature: String?, exceptions: Array<out String>?): MethodVisitor? {
                val method = super.visitMethod(access, name, descriptor, signature, exceptions)
                if (name != "getSafeIntent") return method
                return object : MethodVisitor(Opcodes.ASM9, method) {
                    override fun visitTryCatchBlock(start: Label, end: Label, handler: Label, type: String?) {
                        val wider = if (type == "java/net/URISyntaxException") "java/lang/Exception".also { widened++ } else type
                        super.visitTryCatchBlock(start, end, handler, wider)
                    }
                }
            }

            override fun visitEnd() {
                if (widened != 1) throw GradleException("GeckoIntentParseFix: IntentUtils.getSafeIntent changed ($widened catch blocks), see app/build.gradle.kts")
                super.visitEnd()
            }
        }
}

androidComponents {
    onVariants { variant ->
        // The app, and its unit tests (they load GeckoView's classes on their own classpath).
        listOfNotNull(variant.instrumentation, variant.hostTests.values.firstOrNull()?.instrumentation).forEach {
            it.transformClassesWith(GeckoIntentParseFix::class.java, InstrumentationScope.ALL) {}
            it.setAsmFramesComputationMode(FramesComputationMode.COMPUTE_FRAMES_FOR_INSTRUMENTED_METHODS)
        }
    }
    onVariants(selector().withBuildType("release")) { registerZenIconCheck(it) }
    onVariants(selector().withBuildType("staging")) { registerZenIconCheck(it) }
    onVariants(selector().withBuildType("friends")) { registerZenIconCheck(it) }
}

fun registerZenIconCheck(variant: com.android.build.api.variant.ApplicationVariant) {
    val name = variant.name.replaceFirstChar { it.uppercase() }
    val expectedIcons = fileTree("src/main/res/drawable") { include("zen_*.xml") }.files.size
    val check = tasks.register<CheckZenIcons>("check${name}ZenIcons") {
        apkDir.set(variant.artifacts.get(SingleArtifact.APK))
        loader.set(variant.artifacts.getBuiltArtifactsLoader())
        aapt2.set(
            androidComponents.sdkComponents.sdkDirectory.map {
                it.dir("build-tools/${android.buildToolsVersion}").file("aapt2")
            },
        )
        expected.set(expectedIcons)
        report.set(layout.buildDirectory.file("reports/zenIcons/${variant.name}.txt"))
    }
    tasks.matching { it.name == "assemble$name" }.configureEach { dependsOn(check) }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

// Baseline profile (docs/ARCHITECTURE.md "Performance"): generated on a phone by :baselineprofile,
// kept in src/main/generated so every build type (dev, staging, release) ships it, and installed
// on a sideloaded APK by profileinstaller. Generate it by hand: ./gradlew :app:generateBaselineProfile
baselineProfile {
    mergeIntoMain = true
    saveInSrc = true
    automaticGenerationDuringBuild = false
}

// The plugin's own build types (nonMinified…, benchmark…) get their own app id: generating or
// benchmarking never installs over the real app or its data on a phone.
androidComponents {
    // Those nonMinified… types copy release (initWith) and turn off only the old isMinifyEnabled,
    // not AGP 9's optimization block: without this, R8 renames the classes and the profile names
    // classes the real release build doesn't have. finalizeDsl runs after the plugin made them.
    finalizeDsl { android ->
        android.buildTypes.matching { it.name.startsWith("nonMinified") }.configureEach {
            optimization {
                enable = false
            }
        }
    }
    onVariants { variant ->
        val type = variant.buildType.orEmpty()
        if (type.startsWith("nonMinified") || type.startsWith("benchmark")) variant.applicationId.set("dev.nerzouille.koan.bp")
    }
}

dependencies {
    baselineProfile(project(":baselineprofile"))
    implementation(libs.androidx.profileinstaller)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.foundation)
    implementation(libs.compose.animation)
    implementation(libs.compose.material3)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.fragment)
    // Passwords: reveal/copy only after the fingerprint or the device PIN (approved for M5).
    implementation(libs.androidx.biometric)
    // The space sheet's emoji lists (emoji2-emojipicker's bundled Unicode categories, owner-approved
    // 2026-12-17) and EmojiCompat, which Compose already pulls in, to keep only drawable emoji.
    implementation(libs.androidx.emoji2.emojipicker)
    implementation(libs.androidx.emoji2)
    // Custom Tabs provider (KoanCustomTabsService); android-components already brings the same version.
    implementation(libs.androidx.browser)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidsvg)
    // QR sign-in: decodes the camera frames (no UI, no Play Services).
    implementation(libs.zxing.core)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.geckoview)
    implementation(libs.mozilla.browser.engine.gecko)
    implementation(libs.mozilla.browser.state)
    implementation(libs.mozilla.concept.engine)
    implementation(libs.mozilla.feature.session)
    implementation(libs.mozilla.feature.tabs)
    implementation(libs.mozilla.browser.session.storage)
    implementation(libs.mozilla.lib.state)
    implementation(libs.mozilla.feature.readerview)
    implementation(libs.mozilla.feature.downloads)
    // Background audio: the media notification and lock screen controls.
    implementation(libs.mozilla.feature.media)
    // Login prompts carry its Login types (approved for M5).
    implementation(libs.mozilla.concept.storage)
    // Already shipped with feature-downloads; declared to compile against its DownloadFileUtils.
    implementation(libs.mozilla.support.utils)
    // Already shipped with feature-readerview; declared for uBlock Origin (WebExtensionSupport).
    implementation(libs.mozilla.support.webextensions)

    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    testImplementation(libs.kotlinx.coroutines.test)
    // Robolectric: tests that need a real Context, Room or DataStore (migrations, two-way sync, Private).
    testImplementation(libs.robolectric)
    // Design-system rules as unit tests (architecture/DesignSystemRulesTest.kt).
    testImplementation(libs.konsist)
    // Golden images of key components (screenshots/), compared on CI (docs/HANDOFF.md "Screenshots").
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    // Compose's test clock, so golden images are taken after animations settle (from the BOM).
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
    testImplementation(libs.room.testing)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.junit)
}
