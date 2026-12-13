import nmcp.NmcpExtension
import org.gradle.kotlin.dsl.withType

plugins {
    `java-library`
    `maven-publish`
    signing
    id("com.gradleup.nmcp")
    id("com.gradleup.nmcp.aggregation")
}

interface PublishingEnvironmentExtension {
    val moduleName: Property<String>
}

val publishingEnvironment = project.extensions.create<PublishingEnvironmentExtension>("publishingEnvironment")

configure<NmcpExtension> {
    @Suppress("DEPRECATION") // this is deprecated, but the suggested alternative does not work
    publishAllPublicationsToCentralPortal {
        username = System.getenv("MAVENCENTRAL_USERNAME")
        password = System.getenv("MAVENCENTRAL_TOKEN")
    }
}

configure<JavaPluginExtension> {
    withJavadocJar()
    withSourcesJar()

    afterEvaluate {
        base.archivesName = publishingEnvironment.moduleName
    }

    dependencies {
        nmcpAggregation(project)
    }
}

tasks.withType<Javadoc>().configureEach {
    (options as? StandardJavadocDocletOptions)?.apply {
        addStringOption("Xdoclint:-missing", "-quiet")
    }
}

val stagingDirectory: Directory get() = layout.buildDirectory.dir("staging-deploy").get()

configure<PublishingExtension> {
    publications {
        register<MavenPublication>("Release") {
            from(components["java"])

            afterEvaluate {
                artifactId = publishingEnvironment.moduleName.get()
                pom.name.set(artifactId)
            }

            groupId = group.toString()
            version = version.toString()

            pom.apply {
                packaging = "jar"
                description.set("Discord Voice and Video End-to-End Encryption")
                url.set("https://github.com/MinnDevelopment/jdave")
                scm {
                    url.set("https://github.com/MinnDevelopment/jdave")
                    connection.set("scm:git:git://github.com/MinnDevelopment/jdave")
                    developerConnection.set("scm:git:ssh:git@github.com:MinnDevelopment/jdave")
                }
                licenses {
                    license {
                        name.set("The Apache Software License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        distribution.set("repo")
                    }
                }
                developers {
                    developer {
                        id.set("Minn")
                        name.set("Florian Spieß")
                        email.set("business@minn.dev")
                    }
                }
            }
        }
    }

    repositories.maven {
        url = stagingDirectory.asFile.toURI()
    }
}

private val secretKey = project.providers.environmentVariable("GPG_SECRET_KEY")

if (secretKey.isPresent) {
    configure<SigningExtension> {
        useInMemoryPgpKeys(secretKey.get(), null)
        sign(publishing.publications)
    }
}
