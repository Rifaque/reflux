plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.sqldelight)
}

kotlin {
    jvmToolchain(21)
    jvm()

    sourceSets {
        commonMain.dependencies {
            api(project(":core"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines)
        }
        jvmMain.dependencies {
            implementation(libs.sqldelight.sqlite.driver)
            // Only to compile against: Android takes this module without the driver, and the driver brings it on the desktop.
            compileOnly(libs.sqlite.jdbc)
        }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.sqlite.jdbc)
            implementation(project(":sources:local"))
        }
    }
}

sqldelight {
    databases {
        create("RefluxDatabase") {
            packageName.set("dev.reflux.library.db")
        }
    }
}

// -Preflux.perf=true runs the performance fixtures (B-006; docs/verification/VERIFICATION.md, "Phase 1"), which are skipped otherwise.
tasks.withType<Test>().configureEach {
    providers.gradleProperty("reflux.perf").orNull?.let { systemProperty("reflux.perf", it) }
}
