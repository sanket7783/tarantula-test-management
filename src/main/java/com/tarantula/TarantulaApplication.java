package com.tarantula;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Tarantula Test Management Application
 * 
 * Spring Boot port of the Ruby on Rails Tarantula application.
 * Original: https://github.com/sanket7783/tarantula
 * 
 * A modern tool for managing software testing in agile software projects.
 * Licensed under GNU GPLv3
 * 
 * Java 11 Compatible Version
 */
@SpringBootApplication
@EnableJpaRepositories
@EnableJpaAuditing
public class TarantulaApplication {
    public static void main(String[] args) {
        SpringApplication.run(TarantulaApplication.class, args);
    }
}