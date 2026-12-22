plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

// What this build is, for code that reports it (an About page, a server's client list). Generated from the one
// declared version (docs/release/VERSIONING.md), so no source file declares a version of its own.
val generateBuildInfo by tasks.registering {
    val version = providers.gradleProperty("reflux.version")
    val output = layout.buildDirectory.dir("generated/buildInfo")
    inputs.property("version", version)
    outputs.dir(output)
    doLast {
        val file = output.get().file("dev/reflux/core/RefluxBuild.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package dev.reflux.core
            |
            |/** What this build of Reflux is (docs/release/VERSIONING.md). Generated from `reflux.version`; never edited. */
            |object RefluxBuild {
            |    const val VERSION: String = "${version.get()}"
            |}
            |""".trimMargin(),
        )
    }
}

kotlin {
    jvmToolchain(21)
    jvm()

    sourceSets {
        commonMain {
            kotlin.srcDir(generateBuildInfo)
        }
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json) // reading the signed release information (SEC-03)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// A packaged release must carry two real, different public update keys (SEC-03, D-37): no key is in the repository until
// the developer puts them there (docs/release/UPDATES.md). Development and tests are not asked; a rehearsal that goes to no
// one passes -Preflux.allowPlaceholderUpdateKey=true, which lets the two placeholders through and nothing else that is
// wrong. The rules are ReleaseKeysCheck's, run on the compiled constants. `desktop:app`'s release packaging depends on this.
val verifyReleaseKeys by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Fails unless ReleaseKeys.kt holds two usable public update keys."
    val main = kotlin.jvm().compilations.getByName("main")
    classpath(main.output.allOutputs, main.runtimeDependencyFiles)
    mainClass.set("dev.reflux.core.update.ReleaseKeysCheck")
    args(providers.gradleProperty("reflux.allowPlaceholderUpdateKey").getOrElse("false"))
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
}
