plugins {
    idea
}

ext {
    set("javafxVersion",   "21.0.2")
    set("moquetteVersion", "0.17")
    set("pahoVersion",     "1.2.5")
    set("opencsvVersion",  "5.9")
    set("jacksonVersion",  "2.17.2")
    set("jacksonJsr310Version", "2.17.2")
    set("slf4jVersion",    "2.0.13")
    set("logbackVersion",  "1.5.6")
    set("junitVersion",    "5.10.3")
}

subprojects {
    apply(plugin = "java")

    repositories {
        mavenCentral()
        maven { url = uri("https://repo.eclipse.org/content/repositories/paho-releases/") }
    }

    configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(17))
        }
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}

tasks.register("runBroker") {
    group = "application"
    description = "Run the Broker / Data Producer app"
    dependsOn(":broker-app:run")
}

tasks.register("runClient") {
    group = "application"
    description = "Run the Client Visualizer app"
    dependsOn(":client-app:run")
}
