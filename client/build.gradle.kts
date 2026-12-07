plugins {
    application
}

dependencies {
    implementation(project(":common"))
}

application {
    mainClass = "main.ClientMain"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}
