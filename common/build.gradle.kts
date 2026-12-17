plugins {
    `java-library`
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

val domainTest by tasks.registering(JavaExec::class) {
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "common.domain.DomainTest"
    enableAssertions = true
}

tasks.test {
    dependsOn(domainTest)
    exclude("common/domain/DomainTest.class")
}
