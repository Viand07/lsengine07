plugins { alias(libs.plugins.agp.lib) }

android {
    buildFeatures { aidl = true }

    buildTypes { release { isMinifyEnabled = false } }

    namespace = "com.yans.LsEngine.managerservice"
}

dependencies { api(libs.rikkax.parcelablelist) }
