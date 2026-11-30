package com.charmatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CharMatchApplication {
    public static void main(String[] args) {
        SpringApplication.run(CharMatchApplication.class, args);
    }
}
