rootProject.name = "delivery"
include(":common-libs")
include(":delivery-service")
include(":order-service")
include(":payment-service")

pluginManagement {
    repositories {
        mavenCentral()
        maven { url = uri("https://repo.spring.io/milestone") }
        maven { url = uri("https://repo.spring.io/snapshot") }
        gradlePluginPortal()
    }
}

rootProject.name = "delivery"
include(":common-libs")
include(":delivery-service")
include(":order-service")
include(":payment-service")