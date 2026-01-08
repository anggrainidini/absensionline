// Hapus semua isinya, ganti dengan ini
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        // Plugin untuk Firebase
        classpath("com.google.gms:google-services:4.4.0")
    }
}

plugins {
    id("com.android.application") version "8.1.3" apply false
    id("org.jetbrains.kotlin.android") version "1.8.10" apply false
}