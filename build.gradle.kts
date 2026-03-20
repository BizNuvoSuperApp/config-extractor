plugins {
    id("java")
    id("com.gradleup.shadow") version "9.2.2"
}

group = "biznuvo"
version = "1.1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("info.picocli:picocli:4.7.7")
    implementation("org.yaml:snakeyaml:2.6")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

tasks.jar {
    manifest {
        attributes(
            mapOf(
                "Main-Class" to "biznuvo.ConfigExtractor"
            )
        )
    }
}

tasks.shadowJar {
    include("META-INF/MANIFEST.MF")
    include("picocli/CommandLine**.class")
    include("org/yaml/snakeyaml/**")
    include("biznuvo/**")

    minimize()
}

val createShellScriptTask = tasks.register("createShellScript") {
    dependsOn("build", "shadowJar")

    doLast {
        val execShell = layout.buildDirectory.file("libs/${rootProject.name}").get().asFile
        execShell.writeText("#!/bin/sh\n\nexec java -jar \"\$0\" \"\$@\"\n\n")
        execShell.appendBytes(tasks.shadowJar.get().outputs.files.singleFile.readBytes())
        execShell.setExecutable(true)
    }
}

tasks.register<Tar>("dist") {
    dependsOn(createShellScriptTask)

    compression = Compression.GZIP

    archiveBaseName.set(rootProject.name)
    archiveVersion.set(version.toString())
    archiveExtension.set("tar.gz")

    from(projectDir) {
        include("README.md")
    }

    from(layout.buildDirectory.dir("libs")) {
        include("**/${rootProject.name}")
        filePermissions { unix("rwxr-xr-x") }
    }

    into("${rootProject.name}-${version}")
}