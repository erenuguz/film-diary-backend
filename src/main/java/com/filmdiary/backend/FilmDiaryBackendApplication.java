package com.filmdiary.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FilmDiaryBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(FilmDiaryBackendApplication.class, args);
    }
}