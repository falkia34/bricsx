plugins {
    application
    alias(libs.plugins.spotless)
    alias(libs.plugins.graalvm.native)
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation(libs.guava)
    implementation(libs.vavr)
    implementation(libs.picocli)
    annotationProcessor(libs.picocli.codegen)
    implementation(libs.jackson.databind)
    implementation(libs.jackson.datatype.jsr310)
    implementation(libs.jackson.parameter.names)
    implementation(libs.dagger)
    annotationProcessor(libs.dagger.compiler)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

sourceSets {
    main {
        java {
            srcDir("build/generated/sources/annotationProcessor/java/main")
        }
    }
}

application {
    mainClass = "dev.falkia34.bricsx.App"
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf(
        "-parameters",
        "-Aproject=${project.group}/${project.name}"
    ))
}

tasks.named<JavaExec>("run") {
    jvmArgs("-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
}

spotless {
    java {
        target("src/**/*.java")
        googleJavaFormat(libs.versions.google.java.format.get())
        importOrder()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
}

graalvmNative {
    toolchainDetection.set(true)

    binaries.named("main") {
        imageName.set("bricsx")
        mainClass.set("dev.falkia34.bricsx.App")
        javaLauncher.set(javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(21))
            vendor.set(JvmVendorSpec.matching("GraalVM"))
        })
        buildArgs.addAll(
            "--no-fallback",
            "--enable-url-protocols=http,https",
            "-H:+ReportExceptionStackTraces"
        )
    }
}
