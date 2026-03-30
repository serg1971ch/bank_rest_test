plugins {
	java
	id("org.springframework.boot") version "3.5.13"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
	}
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}

dependencies {
	// Spring Boot стартеры
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-validation")

	// Базы данных и миграции
	implementation("org.liquibase:liquibase-core")
	runtimeOnly("org.postgresql:postgresql")
	runtimeOnly("com.h2database:h2")

	// Thymeleaf
	implementation("org.thymeleaf.extras:thymeleaf-extras-springsecurity6")

	// JWT
	implementation("io.jsonwebtoken:jjwt-api:0.12.5")
	runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.5")
	runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.5")

	// Bouncy Castle для криптографии
	implementation("org.bouncycastle:bcprov-jdk18on:1.77")

	// OAuth2
	implementation("org.springframework.security:spring-security-oauth2-resource-server:6.5.7")

	// SpringDoc OpenAPI (актуальная версия для Spring Boot 3)
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.2.0")

	// Lombok
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")

	// Docker Compose (development only)
	developmentOnly("org.springframework.boot:spring-boot-docker-compose")

	// Тестовые зависимости
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")

	implementation("org.slf4j:slf4j-api:2.0.12")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
