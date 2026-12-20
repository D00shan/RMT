plugins {
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":common"))
    implementation("org.xerial:sqlite-jdbc:3.53.2.1")
}

application {
    mainClass = "main.ServerMain"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}