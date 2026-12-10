import java.net.URL

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.zenlichkrim.chesstrainer"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.zenlichkrim.chesstrainer"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "1.1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.webkit:webkit:1.12.1")
}

val engineAssets = listOf(
    "stockfish-19-lite-single.js",
    "stockfish-19-lite-single.wasm",
    "chess.min.js"
)
val downloadEngineAssets by tasks.registering {
    val assetsDir = file("src/main/assets")
    outputs.files(engineAssets.map { assetsDir.resolve(it) })
    doLast {
        engineAssets.forEach { name ->
            val target = assetsDir.resolve(name)
            if (!target.exists() || target.length() == 0L) {
                target.parentFile.mkdirs()
                val urls = when (name) {
                    "chess.min.js" -> listOf(
                        "https://cdnjs.cloudflare.com/ajax/libs/chess.js/0.10.3/chess.min.js"
                    )
                    else -> listOf(
                        "https://github.com/nmrugg/stockfish.js/releases/download/v19.0.1/$name",
                        "https://unpkg.com/stockfish@19.0.1/bin/$name",
                        "https://cdn.jsdelivr.net/npm/stockfish@19.0.1/bin/$name"
                    )
                }
                var downloaded = false
                val failures = mutableListOf<String>()
                for (url in urls) {
                    try {
                        val connection = URL(url).openConnection()
                        connection.setRequestProperty("User-Agent", "ChessTrainer-Android-Build")
                        connection.connectTimeout = 20000
                        connection.readTimeout = 60000
                        connection.getInputStream().use { input ->
                            target.outputStream().use { output -> input.copyTo(output) }
                        }
                        if (target.length() > 0L) {
                            downloaded = true
                            break
                        }
                    } catch (error: Exception) {
                        target.delete()
                        failures.add("$url: ${error.message}")
                    }
                }
                if (!downloaded) {
                    throw GradleException("Could not download $name. Tried: " + failures.joinToString(" | "))
                }
            }
        }
    }
}
tasks.named("preBuild").configure { dependsOn(downloadEngineAssets) }
