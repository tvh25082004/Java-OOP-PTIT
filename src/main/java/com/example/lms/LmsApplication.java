package com.example.lms;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import java.util.Optional;

@SpringBootApplication
@EnableJpaAuditing
public class LmsApplication {

	public static void main(String[] args) {
		// Load .env variables into Spring Boot properties
		Dotenv dotenv = Dotenv.configure()
				.directory("./")
				.ignoreIfMalformed()
				.ignoreIfMissing()
				.load();

		dotenv.entries().forEach(entry -> {
			if (System.getProperty(entry.getKey()) == null) {
				System.setProperty(entry.getKey(), entry.getValue());
			}
		});

		// Fallback defaults if env vars are missing
		System.setProperty("DB_TYPE", Optional.ofNullable(System.getProperty("DB_TYPE")).orElse("postgresql"));
		System.setProperty("DB_HOST", Optional.ofNullable(System.getProperty("DB_HOST")).orElse("localhost"));
		System.setProperty("DB_PORT", Optional.ofNullable(System.getProperty("DB_PORT")).orElse("5432"));
		System.setProperty("DB_NAME", Optional.ofNullable(System.getProperty("DB_NAME")).orElse("lms_db"));
		System.setProperty("DB_USER", Optional.ofNullable(System.getProperty("DB_USER")).orElse("postgres"));
		System.setProperty("DB_PASSWORD", Optional.ofNullable(System.getProperty("DB_PASSWORD")).orElse("postgres"));

		SpringApplication.run(LmsApplication.class, args);
	}
}
