plugins {
    id("saga.java-conventions")
}

description = "Sales Microservice - SAGA Orchestrator"

dependencies {
    // Project dependencies
    implementation(project(":shared:common"))

    // Camunda
    implementation("org.camunda.bpm.springboot:camunda-bpm-spring-boot-starter-webapp:7.21.0")
    implementation("org.camunda.bpm.springboot:camunda-bpm-spring-boot-starter-rest:7.21.0")
    implementation("org.camunda.bpm:camunda-engine-plugin-spin:7.21.0")
    implementation("org.camunda.spin:camunda-spin-dataformat-json-jackson:1.18.5")

    // Testing - Camunda
    testImplementation("org.camunda.bpm.assert:camunda-bpm-assert:15.0.0")
    testImplementation("org.camunda.bpm:camunda-bpm-junit5:7.21.0")
}
