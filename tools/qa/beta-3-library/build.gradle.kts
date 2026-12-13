// Makes the Beta 3 library that migrations are tested with (README.md). It is a build of its own, never part of Reflux's:
// it compiles and runs against the jars of the published Beta 3 archive, so the library it writes is written by Beta 3.
plugins {
    id("org.jetbrains.kotlin.jvm") version "2.4.21"
    application
}

repositories { mavenCentral() }

val published = file(providers.gradleProperty("beta3").orNull ?: error("-Pbeta3=<the unpacked reflux-0.9.0-beta.3-windows-x64>"))

dependencies { implementation(fileTree(published.resolve("app")) { include("*.jar") }) }

kotlin { jvmToolchain(21) }

application { mainClass.set("MakeLibraryKt") }

tasks.named<JavaExec>("run") {
    // Beta 3's own libmpv, so that its files are probed as Beta 3 probes them.
    val native = fileTree(published) { include("**/libmpv-2.dll") }.files.firstOrNull()?.parentFile
    native?.let { systemProperty("jna.library.path", it.absolutePath) }
}
