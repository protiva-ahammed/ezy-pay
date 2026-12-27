// Shared settings for every backend module.
plugins {
	id("org.springframework.boot") version "4.2.1" apply false
	id("io.spring.dependency-management") version "1.1.7" apply false
}

subprojects {
	apply(plugin = "java")

	group = "com.ezyPay"
	version = "0.0.1-SNAPSHOT"

	repositories {
		mavenCentral()
	}

	extensions.configure<JavaPluginExtension> {
		toolchain {
			languageVersion = JavaLanguageVersion.of(21)
		}
	}

	tasks.withType<Test>().configureEach {
		useJUnitPlatform()
	}
}
