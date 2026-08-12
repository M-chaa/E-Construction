package com.econstruction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class BuildingPermitBackendApplication {

    private static final Logger log = LoggerFactory.getLogger(BuildingPermitBackendApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(BuildingPermitBackendApplication.class, args);
    }

    @Bean
    CommandLineRunner afficherDatasourceUrl(Environment environment) {
        return args -> log.info("spring.datasource.url={}", environment.getProperty("spring.datasource.url"));
    }
}
