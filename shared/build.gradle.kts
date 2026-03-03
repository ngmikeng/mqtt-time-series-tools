plugins {
    `java-library`
}

dependencies {
    api("com.fasterxml.jackson.core:jackson-databind:${rootProject.extra["jacksonVersion"]}")
    api("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:${rootProject.extra["jacksonJsr310Version"]}")

    testImplementation("org.junit.jupiter:junit-jupiter:${rootProject.extra["junitVersion"]}")
}
