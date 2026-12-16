plugins {
    application
    //id("org.openjfx.javafxplugin") version "0.1.0"
}
repositories {
    mavenCentral()
}

//javafx {
//    version = "25"
//    modules = listOf("javafx.controls", "javafx.fxml")
//}

dependencies {
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}
application {
    mainClass = "interpreter.Main"
}
tasks.named<JavaExec>("run") {
    standardInput = System.`in` // keyboard input for the text menu
    workingDir = rootDir
}
tasks.named<Test>("test") {
    useJUnitPlatform()
}