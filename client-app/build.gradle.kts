plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

application {
    mainClass.set("com.mntools.mqttsuite.client.ClientLauncher")
}

javafx {
    version = rootProject.extra["javafxVersion"] as String
    modules = listOf("javafx.controls", "javafx.fxml")
}

dependencies {
    implementation(project(":shared"))

    // MQTT Client
    implementation("org.eclipse.paho:org.eclipse.paho.client.mqttv3:${rootProject.extra["pahoVersion"]}")

    // JSON
    implementation("com.fasterxml.jackson.core:jackson-databind:${rootProject.extra["jacksonVersion"]}")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:${rootProject.extra["jacksonJsr310Version"]}")

    // Logging
    implementation("org.slf4j:slf4j-api:${rootProject.extra["slf4jVersion"]}")
    runtimeOnly("ch.qos.logback:logback-classic:${rootProject.extra["logbackVersion"]}")

    // Test
    testImplementation("org.junit.jupiter:junit-jupiter:${rootProject.extra["junitVersion"]}")
}
