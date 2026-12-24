plugins {
    `java-library`
    `maven-publish`
}

group = "net.fruitflymc"
version = "1.0.0"
description = "High-performance, embeddable Minecraft: Bedrock Edition server library for Java 25"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
    withJavadocJar()
}

repositories {
    mavenCentral()
    maven("https://repo.opencollab.dev/maven-snapshots/")
    maven("https://repo.opencollab.dev/maven-releases/")
}

sourceSets {
    create("demo") {
        compileClasspath += sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().output
    }
}

configurations.named("demoImplementation") {
    extendsFrom(configurations.implementation.get())
}
configurations.named("demoRuntimeOnly") {
    extendsFrom(configurations.runtimeOnly.get())
}

dependencies {
    api("org.cloudburstmc.protocol:bedrock-connection:3.0.0.Beta15-SNAPSHOT")
    api("org.cloudburstmc.netty:netty-transport-nethernet:2.0.0.CR6-SNAPSHOT")
    implementation("dev.opencollab:libdatachannel-java-arch-detect:0.24.6.0-SNAPSHOT")
    api("org.jetbrains:annotations:26.0.2")
    implementation("org.slf4j:slf4j-api:2.0.17")
    implementation("com.hivemc.leveldb:leveldb:1.1.0")
    implementation("com.hivemc.leveldb:leveldb-api:1.1.0")
    implementation("com.google.guava:guava:33.4.0-jre")

    "demoImplementation"("org.slf4j:slf4j-api:2.0.17")
    "demoRuntimeOnly"("ch.qos.logback:logback-classic:1.5.18")

    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testRuntimeOnly("ch.qos.logback:logback-classic:1.5.18")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
    (options as StandardJavadocDocletOptions).apply {
        windowTitle = "Fruitfly ${project.version} API"
        docTitle = "Fruitfly ${project.version} API"
        addStringOption("Xdoclint:all,-missing", "-quiet")
    }
}

tasks.jar {
    manifest {
        attributes(
            "Implementation-Title" to "Fruitfly",
            "Implementation-Version" to project.version.toString(),
            "Automatic-Module-Name" to "net.fruitflymc.server"
        )
    }
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}

tasks.register<JavaExec>("runDemo") {
    group = "application"
    description = "Runs the sample Fruitfly Bedrock server built against the library API"
    classpath = sourceSets["demo"].runtimeClasspath
    mainClass.set("net.fruitflymc.demo.DemoServer")
    standardInput = System.`in`
}

tasks.register<Jar>("demoJar") {
    group = "build"
    description = "Builds a runnable fat JAR for DemoServer"
    archiveBaseName.set("fruitfly-demo")
    archiveClassifier.set("all")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes(
            "Main-Class" to "net.fruitflymc.demo.DemoServer",
            "Implementation-Title" to "Fruitfly Demo Server",
            "Implementation-Version" to project.version.toString()
        )
    }

    from(sourceSets["demo"].output)
    from(sourceSets.main.get().output)
    from({
        configurations["demoRuntimeClasspath"].map { file ->
            if (file.isDirectory) file else zipTree(file)
        }
    }) {
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "META-INF/INDEX.LIST")
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            pom {
                name.set("Fruitfly")
                description.set(project.description)
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
            }
        }
    }
}
