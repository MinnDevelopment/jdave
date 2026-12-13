import java.time.temporal.ChronoUnit

plugins {
    id("com.gradleup.nmcp.settings") version "1.6.2"
}

rootProject.name = "jdave"

include("api", "native")


nmcpSettings {
    centralPortal {
        username = System.getenv("MAVENCENTRAL_USERNAME")
        password = System.getenv("MAVENCENTRAL_TOKEN")
    }
}