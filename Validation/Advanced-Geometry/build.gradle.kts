plugins {
    kotlin("jvm") version "2.0.21"
}

repositories {
    google()
    mavenCentral()
}

dependencies {
    implementation("androidx.compose.runtime:runtime:1.7.6")
    implementation("androidx.compose.ui:ui-graphics:1.7.6")
    testImplementation(kotlin("test-junit5"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    sourceSets {
        main {
            kotlin.srcDirs(
                "../../Marlin Lab/Code-Library/Geometry",
                "../../Marlin Lab/Code-Library/Boolean-Geometry",
                "../../Marlin Lab/Code-Library/Path-Engine",
                "../../Marlin Lab/Code-Library/Pen-Tool",
                "../../Marlin Lab/Code-Library/Node-Editor",
                "../../Marlin Lab/Code-Library/Shape-Recognition",
                "../../Marlin Lab/Code-Library/Brush-Engine",
                "../../Marlin Lab/Code-Library/Color-Management",
                "../../Marlin Lab/Code-Library/Pattern-Engine",
                "../../Marlin Lab/Code-Library/Gradient-Engine",
                "../../Marlin Lab/Code-Library/Effects",
                "../../Marlin Lab/Code-Library/Effects-Renderer",
                "../../Marlin Lab/Code-Library/Third-Party/PolyBool-Kotlin/src/commonMain/kotlin",
            )
        }
        test {
            kotlin.srcDirs(
                "../../Marlin Lab/Code-Library/Tests/Advanced-Geometry",
                "../../Marlin Lab/Code-Library/Tests/Design-Systems",
            )
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
