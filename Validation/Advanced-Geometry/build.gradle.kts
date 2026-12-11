plugins {
    kotlin("jvm") version "2.0.21"
}

repositories {
    mavenCentral()
}

dependencies {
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
                "../../Marlin Lab/Code-Library/Third-Party/PolyBool-Kotlin/src/commonMain/kotlin",
            )
        }
        test {
            kotlin.srcDir("../../Marlin Lab/Code-Library/Tests/Advanced-Geometry")
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
