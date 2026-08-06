repositories {
    google()
    mavenCentral()
}

val config = configurations.create("versionCheck")
dependencies {
    config("com.google.dagger:hilt-android:+")
}

tasks.register("checkVersions") {
    doLast {
        println("Latest Hilt version: " + config.resolvedConfiguration.firstLevelModuleDependencies.first().moduleVersion)
    }
}
