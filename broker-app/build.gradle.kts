plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

application {
    mainClass.set("com.mntools.mqttsuite.broker.BrokerLauncher")
}

javafx {
    version = rootProject.extra["javafxVersion"] as String
    modules = listOf("javafx.controls", "javafx.fxml")
}

dependencies {
    implementation(project(":shared"))

    // Embedded MQTT Broker
    implementation("io.moquette:moquette-broker:${rootProject.extra["moquetteVersion"]}") {
        exclude(group = "log4j", module = "log4j")
        exclude(group = "org.slf4j", module = "slf4j-log4j12")
    }

    // MQTT Client (for internal publisher)
    implementation("org.eclipse.paho:org.eclipse.paho.client.mqttv3:${rootProject.extra["pahoVersion"]}")

    // CSV
    implementation("com.opencsv:opencsv:${rootProject.extra["opencsvVersion"]}")

    // JSON
    implementation("com.fasterxml.jackson.core:jackson-databind:${rootProject.extra["jacksonVersion"]}")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:${rootProject.extra["jacksonJsr310Version"]}")

    // Logging
    implementation("org.slf4j:slf4j-api:${rootProject.extra["slf4jVersion"]}")
    runtimeOnly("ch.qos.logback:logback-classic:${rootProject.extra["logbackVersion"]}")

    // Test
    testImplementation("org.junit.jupiter:junit-jupiter:${rootProject.extra["junitVersion"]}")
}
