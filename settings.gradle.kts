rootProject.name = "saga-camunda"

// Shared modules
include("shared:common")

// Microservices
include("services:sales-service")
include("services:payment-service")
include("services:inventory-service")

// Configure project directories
project(":shared:common").projectDir = file("shared/common")
project(":services:sales-service").projectDir = file("services/sales-service")
project(":services:payment-service").projectDir = file("services/payment-service")
project(":services:inventory-service").projectDir = file("services/inventory-service")
