import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpack

plugins {
    kotlin("multiplatform")
}

// GH-218: Mordie's search as a Web Worker script. It depends on the search alone, so the file
// holds none of the game's UI, and web.js's main() can't start inside it.
kotlin {
    jvmToolchain(17)
    js {
        browser {
            commonWebpackConfig { outputFileName = "mordie-worker.js" }
            testTask { enabled = false }
        }
        binaries.executable()
    }

    sourceSets {
        jsMain {
            dependencies {
                implementation(project(":shared:mordie"))
            }
        }
    }
}

// GH-376: under -t, KotlinWebpack only starts webpack in the background, as a Gradle deployment
// named "webpack", the dev server's name too. For the worker that left shipToWeb nothing to copy
// yet and :web's dev server never started. There is no setting for it, so the plugin's private
// flag is cleared and this webpack finishes within its task. If a Kotlin upgrade renames the
// field, or a newer JDK refuses to write a final one, every -t build fails here;
// scripts/web/serve_check.sh checks the result.
if (gradle.startParameter.isContinuous) {
    // This task alone: the worker's own webpack run tasks are servers and must stay in the background.
    tasks.withType<KotlinWebpack>().matching { it.name == "jsBrowserProductionWebpack" }.configureEach {
        KotlinWebpack::class.java.getDeclaredField("isContinuous").apply { isAccessible = true }.setBoolean(this, false)
    }
}

// Copies the bundle into :web's resources (see workerResources there).
tasks.register<Sync>("shipToWeb") {
    from(tasks.named<KotlinWebpack>("jsBrowserProductionWebpack").flatMap { it.outputDirectory }) { include("mordie-worker.js") }
    into(project(":web").layout.buildDirectory.dir("generated/worker/resources"))
}
