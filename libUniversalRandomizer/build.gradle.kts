plugins {
	java
    `java-library`
}

group = "redactedrice"
version = "0.2.0"

repositories {
    // Use Maven Central for resolving dependencies.
    mavenCentral()
}

val congocc by configurations.creating

dependencies {
    // Use JUnit Jupiter & Mockito for testing.
    testImplementation("org.mockito:mockito-core:5.2.0")
    testImplementation("org.mockito:mockito-inline:5.2.0")
    testImplementation(libs.junit.jupiter)

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // This dependency is exported to consumers, that is to say found on their compile classpath.
    api(libs.commons.math3)

    // This dependency is used internally, and not exposed to consumers on their own compile classpath.
    implementation(libs.guava)
		
    implementation("redactedrice:libReflectionHelpers:0.8.0")
    implementation("redactedrice:libModularParser:0.8.0")
	    
    "congocc"("com.clickhouse:org.congocc:1.9.2")
}

val generateParser by tasks.registering(JavaExec::class) {
    group = "build"
    description = "Generate parser sources from .jj grammar"

    classpath = configurations["congocc"]
    mainClass.set("org.congocc.CCMain")

    args = listOf(
        "src/main/javacc/redactedrice/universalrandomizer/parser/MiniScript.jj",
        "-OUTPUT_DIRECTORY=build/generated-src/javacc/main"
    )
}

// Apply a specific Java toolchain to ease working on different environments.
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(20)
    }
}

sourceSets {
    main {
        java {
            srcDir("build/generated-src/javacc/main")
        }
    }
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}

tasks.compileJava {
    dependsOn(generateParser)
}