import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

kotlin {
    // Gemeinsamer Code (Daten, Logik, UI) für Android und Desktop
    sourceSets["main"].kotlin.srcDir("../shared/src/main/kotlin")
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0")
    implementation("io.coil-kt.coil3:coil-compose:3.0.4")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.0.4")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jsoup:jsoup:1.18.3")
    // Auf Android im System enthalten, auf dem Desktop als Bibliothek:
    implementation("org.json:json:20240303")
    implementation("net.sf.kxml:kxml2:2.3.0")
}

val appVersion = "0.2.0"

compose.desktop {
    application {
        mainClass = "com.newsfeed.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Deb)
            packageName = "NewsFeed"
            packageVersion = appVersion
            description = "Moderner News-Reader – alle Nachrichtenportale in einem Feed"
            vendor = "NewsFeed"
            // Komplette Java-Laufzeit beilegen (u. a. TLS/Krypto für HTTPS-Feeds)
            includeAllModules = true

            windows {
                iconFile.set(project.file("icons/icon.ico"))
                menu = true
                shortcut = true
                perUserInstall = true
                upgradeUuid = "7c1f3f0e-6a51-4d1c-9b0a-6f0b8d2c4e11"
            }
            linux {
                iconFile.set(project.file("icons/icon.png"))
                shortcut = true
                packageName = "newsfeed"
                debMaintainer = "newsfeed@example.com"
                appCategory = "Network"
            }
        }
    }
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
