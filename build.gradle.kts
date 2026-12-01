import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.tasks.GenerateLexerTask
import org.jetbrains.intellij.platform.gradle.tasks.GenerateParserTask

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.intellij.platform")
    id("org.jetbrains.intellij.platform.grammarkit")
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
    testImplementation(kotlin("test-junit"))
    testImplementation("junit:junit:4.13.2")

    // --------------------------------------------------
    // IntelliJ Platform
    // --------------------------------------------------

    intellijPlatform {
        pycharm("2026.3")

        // IntelliJ Platform test framework
        testFramework(TestFrameworkType.Platform)

        // Python plugin, needed for Ren'Py/Python integration
        bundledModule("com.intellij.modules.python")
    }
}

tasks.generateLexer {
    sourceFile = file("src/main/grammar/RenPy.flex")
}

tasks.generateParser {
    sourceFile = file("src/main/grammar/RenPy.bnf")
}

val generateHighlightingLexer = tasks.register<GenerateLexerTask>("generateHighlightingLexer") {
    sourceFile = file("src/main/grammar/RenPyHighlighting.flex")
    targetRootOutputDir = layout.buildDirectory.dir("generated/sources/highlighting-lexer")
    classpath = tasks.generateLexer.get().classpath
}

val generateProofLexer = tasks.register<GenerateLexerTask>("generateProofLexer") {
    sourceFile = file("src/test/grammar/Proof.flex")
    targetRootOutputDir = layout.buildDirectory.dir("generated/sources/proof-lexer")
    classpath = tasks.generateLexer.get().classpath
}

val generateProofParser = tasks.register<GenerateParserTask>("generateProofParser") {
    sourceFile = file("src/test/grammar/Proof.bnf")
    targetRootOutputDir = layout.buildDirectory.dir("generated/sources/proof-parser")
    classpath = tasks.generateParser.get().classpath
}

sourceSets {
    main {
        java.srcDir(tasks.generateLexer)
        java.srcDir(generateHighlightingLexer)
        java.srcDir(tasks.generateParser)
    }
    test {
        java.srcDir(generateProofLexer)
        java.srcDir(generateProofParser)
    }
}
