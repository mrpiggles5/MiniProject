// Project-level build.gradle.kts

plugins {
    id("com.android.application") version "8.5.0" apply false
    id("com.google.gms.google-services") version "4.3.15" apply false
}

task<Delete>("clean") {
    delete(rootProject.buildDir)
}
