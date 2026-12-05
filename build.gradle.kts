plugins {
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kover)
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.cyclonedx) apply false
}

// Merged coverage: only the library counts, the sample is demo code.
dependencies {
    kover(project(":cardstackview"))
}

kover {
    reports {
        verify {
            rule {
                // WHY 80: the project's quality target, CI fails below it.
                minBound(80)
            }
        }
    }
}
