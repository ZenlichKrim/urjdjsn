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
                val url = when (name) {
                    "chess.min.js" -> "https://cdnjs.cloudflare.com/ajax/libs/chess.js/0.10.3/chess.min.js"
                    else -> "https://cdn.jsdelivr.net/npm/stockfish@19.0.1/bin/$name"
                }
                URL(url).openStream().use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
            }
        }
    }
}
tasks.named("preBuild").configure { dependsOn(downloadEngineAssets) }
