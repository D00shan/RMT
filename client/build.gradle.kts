plugins {
    application
}

repositories {
    mavenCentral()
    maven("https://www.jetbrains.com/intellij-repository/releases")
    maven("https://cache-redirector.jetbrains.com/intellij-dependencies")
}

val formCompiler by configurations.creating {
    isCanBeConsumed = false
}
val ideaVersion = "253.33813.25"

dependencies {
    implementation(project(":common"))
    implementation("com.jetbrains.intellij.java:java-gui-forms-rt:$ideaVersion")
    formCompiler("com.jetbrains.intellij.java:java-compiler-ant-tasks:$ideaVersion")
}

application {
    mainClass = "main.ClientMain"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

// Compile the Swing Designer forms into the same classes used by run and installDist.
tasks.compileJava {
    val sourceRoot = layout.projectDirectory.dir("src/main/java")
    inputs.files(sourceRoot.asFileTree.matching { include("**/*.form") })
    inputs.files(formCompiler).withNormalizer(ClasspathNormalizer::class.java)
    // Always start from fresh bytecode when a form changes.
    options.isIncremental = false
    doLast {
        ant.withGroovyBuilder {
            "taskdef"("name" to "instrumentForms",
                      "classname" to "com.intellij.ant.InstrumentIdeaExtensions",
                      "classpath" to formCompiler.asPath)
            "instrumentForms"("srcdir" to sourceRoot.asFile,
                              "destdir" to destinationDirectory.get().asFile,
                              "classpath" to classpath.asPath,
                              "includeantruntime" to false,
                              "instrumentNotNull" to false)
        }
    }
}
