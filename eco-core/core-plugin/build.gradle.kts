import wiki.ecohub.gradle.modules.EcoModulesExtension

apply(plugin = "wiki.ecohub.eco-modules")

group = "wiki.ecohub"
version = rootProject.version

dependencies {
    api(project(":eco-core:core-api"))

    compileOnly(fileTree("../../lib") {
        include("*.jar")
    }
    )
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly("net.essentialsx:EssentialsX:2.21.2") {
        exclude("*", "*")
    }

    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testImplementation("io.mockk:mockk:1.14.12")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:6.1.3")
}

configure<EcoModulesExtension> {
    use("menus", "recipe", "effects-system")
}

configurations.testImplementation.get().extendsFrom(configurations.compileOnly.get())

tasks {
    test {
        useJUnitPlatform()
    }

    build {
        dependsOn(publishToMavenLocal)
    }
}

publishing {
    publications {
        create<MavenPublication>("shadow") {
            from(components["java"])
            artifactId = rootProject.name
        }
    }

    publishing {
        repositories {
            maven {
                name = "Auxilor"
                url = uri("https://repo.auxilor.io/repository/maven-releases/")
                credentials {
                    username = System.getenv("MAVEN_USERNAME")
                    password = System.getenv("MAVEN_PASSWORD")
                }
            }
        }
    }
}
