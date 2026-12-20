import java.io.File

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// 正式签名参数：优先环境变量（CI 注入 Secrets），其次 gradle 属性（本地 ~/.gradle/gradle.properties）
fun signingValue(name: String): String? =
    (System.getenv(name) ?: (project.findProperty(name) as String?))?.takeIf { it.isNotBlank() }

val keystorePath = signingValue("LB_KEYSTORE_PATH")
val keystorePassword = signingValue("LB_KEYSTORE_PASSWORD")
val keyAlias = signingValue("LB_KEY_ALIAS")
val keyPassword = signingValue("LB_KEY_PASSWORD")

android {
    namespace = "com.linkbridge.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.linkbridge.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 3
        versionName = "0.3.0"

        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }

        externalNativeBuild {
            cmake {
                // 与 Windows 端一致：C++20 + 共享 STL（核心库使用异常/RTTI 之外的常规特性）
                cppFlags += listOf("-std=c++20", "-fexceptions", "-frtti")
                arguments += listOf("-DANDROID_STL=c++_shared")
            }
        }
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    signingConfigs {
        val path = keystorePath
        val storePwd = keystorePassword
        val alias = keyAlias
        if (path != null) {
            check(storePwd != null && alias != null) {
                "已提供 LB_KEYSTORE_PATH，但缺少 LB_KEYSTORE_PASSWORD 或 LB_KEY_ALIAS；" +
                    "请检查签名 Secrets，避免误出 debug 签名的发布包"
            }
            create("release") {
                storeFile = file(path)
                storePassword = storePwd
                this.keyAlias = alias
                this.keyPassword = keyPassword ?: storePwd
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            val releaseSigning = signingConfigs.findByName("release")
            if (releaseSigning != null) {
                signingConfig = releaseSigning
            } else {
                // 没有密钥时仍可本地出包，但只能用于自测
                signingConfig = signingConfigs.getByName("debug")
                logger.warn("未配置 LB_KEYSTORE_PATH/密码，release 包回退为 debug 签名")
            }
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

// 许可文件以仓库根目录为准，构建时复制进 assets，避免出现两份不一致的文本
abstract class SyncLegalAssets : DefaultTask() {
    @get:InputFiles
    abstract val sources: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun run() {
        val out = outputDir.get().asFile
        out.deleteRecursively()
        out.mkdirs()
        this.sources.files.forEach { file ->
            val target = File(out, file.name)
            if (file.isDirectory) {
                file.copyRecursively(target, overwrite = true)
            } else {
                file.copyTo(target, overwrite = true)
            }
        }
    }
}

val syncLegalAssets = tasks.register<SyncLegalAssets>("syncLegalAssets") {
    sources.from(
        rootProject.file("../EULA.md"),
        rootProject.file("../LICENSE"),
        rootProject.file("../THIRD-PARTY-NOTICES.md"),
        rootProject.file("../licenses"),
    )
}

// 交给 AGP 注册为「生成的 assets 目录」，mergeAssets、lint 等消费者会自动依赖该任务
androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(syncLegalAssets) { it.outputDir }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.0")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
