plugins {
    application
}

dependencies {
    implementation(project(":common"))
}

application {
    mainClass = "main.ServerMain"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}