// The MVVM base every screen builds on.
plugins {
    id("kalaras.android.library")
}

dependencies {
    api(libs.androidx.lifecycle.viewmodel.ktx)
    api(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.lifecycle.runtime.compose)
}
