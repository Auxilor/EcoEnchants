import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import wiki.ecohub.gradle.modules.EcoModulesExtension

plugins {
    kotlin("jvm") version "2.5.0"
    id("java")
    id("java-library")
    id("maven-publish")
    id("com.gradleup.shadow") version "9.6.1"
    id("wiki.ecohub.eco-modules") version "1.0.0"
}

group = "wiki.ecohub"
version = findProperty("version")!!
val ecoApiVersion = findProperty("eco-api-version")

base {
    archivesName.set(project.name)
}

dependencies {
    implementation(project(":eco-core:core-plugin"))
}

configure<EcoModulesExtension> {
    use("menus", "recipe", "effects-system")
}

publishing {
    publications {
        // releases: only the shaded jar
        create<MavenPublication>("private") {
            // Not the API jar's name: EcoHub allows a version in only one of api/ and releases/.
            artifactId = "${rootProject.name}-plugin"
        }
        // api: the API jar
        create<MavenPublication>("release") {
            artifactId = rootProject.name
        }
    }
    repositories {
        maven {
            name = "EcoHub"
            // Uploads take no folder: RELEASE on the end of the username puts them in releases/.
            url = uri("https://ecohub.wiki/maven/")
            credentials {
                username = (findProperty("ecohubUsername") as String?)?.let { "${it}RELEASE" }
                password = findProperty("ecohubKey") as String?
            }
        }
        maven {
            name = "EcoHubApi"
            // The plain username puts them in api/.
            url = uri("https://ecohub.wiki/maven/")
            credentials {
                username = findProperty("ecohubUsername") as String?
                password = findProperty("ecohubKey") as String?
            }
        }
    }
}

// Neither publication is attached to a software component, so only the single jar
// and its pom are published - no sources, javadoc, or classified variants.
afterEvaluate {
    // shadowJar has the "all" classifier, but EcoHub looks for the jar without one.
    publishing.publications.named<MavenPublication>("private") {
        artifact(tasks.named("shadowJar")) {
            classifier = ""
        }
    }
    // The public artifact is what other plugins compile against, so it must be the
    // plain jar, not shadowJar: shadowJar drops META-INF (taking the .kotlin_module
    // with it, which hides every top-level declaration from the Kotlin compiler) and
    // relocates kotlin.* into wiki.ecohub.libs.kotlin, which rewrites @kotlin.Metadata
    // and makes the whole API read as Java. Only core-api is published: it has no
    // eco-priv or implementation types on its classpath.
    publishing.publications.named<MavenPublication>("release") {
        artifact(project(":eco-core:core-api").tasks.named<Jar>("jar")) {
            classifier = ""
        }
    }
}

tasks.matching { it.name.startsWith("generatePomFileFor") }.configureEach {
    mustRunAfter(tasks.named("clean"))
}
tasks.register("publishToEcoHub") {
    dependsOn(
        "publishPrivatePublicationToEcoHubRepository",
        "publishReleasePublicationToEcoHubApiRepository",
    )
}

allprojects {
    apply(plugin = "java")
    apply(plugin = "kotlin")
    apply(plugin = "maven-publish")
    apply(plugin = "com.gradleup.shadow")

    repositories {
        mavenLocal()
        mavenCentral()

        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://ecohub.wiki/maven/api/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.codemc.org/repository/nms/")
        maven("https://repo.essentialsx.net/releases/")
        maven("https://jitpack.io") {
            content { includeGroupByRegex("com\\.github\\..*") }
        }
    }

    dependencies {
        compileOnly("org.jetbrains:annotations:26.1.0")
        compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.5.0")
        compileOnly("com.github.ben-manes.caffeine:caffeine:3.3.1")
    }

    tasks {
        shadowJar {
            exclude("META-INF/**")
            relocate("kotlin", "wiki.ecohub.libs.kotlin") {
                exclude("kotlin.kotlin_builtins")
            }
        }

        compileKotlin {
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_21)
            }
        }

        compileTestKotlin {
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_21)
            }
        }

        compileJava {
            options.isDeprecation = true
            options.encoding = "UTF-8"

            dependsOn(clean)
        }

        processResources {
            filesMatching(listOf("**plugin.yml", "**eco.yml")) {
                expand(
                    "version" to project.version,
                    "ecoApiVersion" to ecoApiVersion!!,
                    "pluginName" to rootProject.name
                )
            }
        }

        build {
            dependsOn(shadowJar)
        }

        withType<JavaCompile>().configureEach {
            options.release = 21
        }
    }

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }
}
