import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kilua.rpc)
    alias(libs.plugins.kilua)
    alias(libs.plugins.vite.kotlin)
}

extra["mainClassName"] = "website.MainKt"

kotlin {
    jvmToolchain(25)
    jvm {
        compilerOptions {
            freeCompilerArgs = listOf("-Xjsr305=strict")
        }
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        mainRun {
            mainClass.set(project.extra["mainClassName"]!!.toString())
        }
    }
    js {
        useEsModules()
        browser {
            commonWebpackConfig {
                cssSupport {
                    enabled = true
                }
                sourceMaps = false
            }
        }
        binaries.executable()
        compilerOptions {
            target.set("es2020")
        }
    }
    wasmJs {
        useEsModules()
        browser {
            commonWebpackConfig {
                cssSupport {
                    enabled = true
                }
                sourceMaps = false
            }
        }
        binaries.executable()
        compilerOptions {
            target.set("es2020")
        }
    }
    applyDefaultHierarchyTemplate()
    sourceSets {
        getByName("commonMain") {
            dependencies {
            }
        }
        getByName("jvmMain") {
            dependencies {
                implementation(libs.kilua.ssr.server)
                implementation(libs.ktor.server.cio)
                implementation(libs.ktor.server.compression)
            }
        }
        getByName("webMain") {
            dependencies {
                npm("daisyui", libs.versions.daisyui.get())
                npm("@tailwindcss/typography", libs.versions.tailwindcss.typography.get())
                npm("marked-alert", libs.versions.marked.alert.get())
                npm("marked-gfm-heading-id", libs.versions.marked.gfm.heading.id.get())
                npm("marked-highlight", libs.versions.marked.highlight.get())
                npm("highlight.js", libs.versions.highlightjs.get())
                implementation(libs.kilua)
                implementation(libs.kilua.tailwindcss)
                implementation(libs.kilua.routing)
                implementation(libs.kilua.marked)
                implementation(libs.kilua.svg)
                implementation(libs.kilua.rest)
                implementation(libs.kilua.ssr)
                implementation(libs.koin.core)
                implementation(libs.ballast.core)
                implementation(libs.ballast.saved.state)
                implementation(libs.ballast.repository)
                implementation(libs.ballast.sync)
                implementation(libs.ballast.undo)
            }
        }
    }
}

composeCompiler {
    targetKotlinPlatforms.set(
        KotlinPlatformType.entries
            .filterNot { it == KotlinPlatformType.jvm }
            .asIterable()
    )
}

vite {
    autoRewriteIndex.set(true)
    plugin("@tailwindcss/vite", "tailwindcss", libs.versions.tailwindcss.asProvider().get())
    build {
        target = "es2020"
    }
    server {
        port = 3000
    }
}
