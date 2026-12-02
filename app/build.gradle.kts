plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp) // 应用 KSP 插件，Room 靠它生成 Dao 实现
}

android {
    namespace = "com.drojian.mathgamemini"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.drojian.mathgamemini"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    implementation("com.airbnb.android:lottie:6.6.0")

    implementation(libs.androidx.room.runtime) // Room 运行时，提供 RoomDatabase、Dao 注解等
    ksp(libs.androidx.room.compiler) // Room 编译器，通过 KSP 生成数据库实现代码
}