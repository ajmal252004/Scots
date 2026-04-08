package com.scots.scots_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.scots")
@EntityScan("com.scots.entity")
@EnableJpaRepositories("com.scots.repository")
public class ScotsBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(ScotsBackendApplication.class, args);
	}

}

