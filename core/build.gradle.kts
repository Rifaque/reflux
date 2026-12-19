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

// A packaged release must not carry the placeholder update keys (SEC-03, D-37): no real key is in the repository, so a
// release replaces them first (docs/release/UPDATES.md). Development and tests are not asked; a rehearsal that is not
// going to anyone passes -Preflux.allowPlaceholderUpdateKey=true. `desktop:app`'s release packaging depends on this.
val verifyReleaseKeys by tasks.registering {
    group = "verification"
    description = "Fails while ReleaseKeys.kt still holds the placeholder update keys."
    val source = layout.projectDirectory.file("src/commonMain/kotlin/dev/reflux/core/update/ReleaseKeys.kt")
    val allowed = providers.gradleProperty("reflux.allowPlaceholderUpdateKey").map { it == "true" }.orElse(false)
    inputs.file(source)
    inputs.property("allowed", allowed)
    doLast {
        val held = source.asFile.readLines().count { it.trimStart().startsWith("const val CURRENT") || it.trimStart().startsWith("const val NEXT") }
        val placeholders = source.asFile.readLines().count { (it.trimStart().startsWith("const val CURRENT") || it.trimStart().startsWith("const val NEXT")) && "PLACEHOLDER" in it }
        check(held == 2) { "ReleaseKeys.kt no longer declares CURRENT and NEXT as expected; update verifyReleaseKeys" }
        if (placeholders > 0 && !allowed.get()) {
            throw GradleException("ReleaseKeys.kt still holds the placeholder update keys ($placeholders of 2). Put the release's public keys in it (docs/release/UPDATES.md), or pass -Preflux.allowPlaceholderUpdateKey=true for a rehearsal that goes to no one.")
        }
    }
}
