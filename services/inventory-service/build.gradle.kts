plugins {
    id("saga.java-conventions")
}

description = "Inventory Microservice - External Task Worker"

dependencies {
    // Project dependencies
    implementation(project(":shared:common"))

    // Camunda External Task Client
    implementation("org.camunda.bpm:camunda-external-task-client:7.20.0")
}
