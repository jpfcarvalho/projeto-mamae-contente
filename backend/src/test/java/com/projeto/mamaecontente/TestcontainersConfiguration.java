package com.projeto.mamaecontente;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.oracle.OracleContainer;

import java.time.Duration;

public abstract class TestcontainersConfiguration {

	static final OracleContainer ORACLE;

	static {
		ORACLE = new OracleContainer("gvenzl/oracle-free:23.4-slim-faststart")
				.withStartupTimeout(Duration.ofMinutes(3));
		ORACLE.start();
	}

	@DynamicPropertySource
	static void overrideProps(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", ORACLE::getJdbcUrl);
		registry.add("spring.datasource.username", ORACLE::getUsername);
		registry.add("spring.datasource.password", ORACLE::getPassword);
		registry.add("spring.datasource.driver-class-name", () -> "oracle.jdbc.OracleDriver");
	}
}
