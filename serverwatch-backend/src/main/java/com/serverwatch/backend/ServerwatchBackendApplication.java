package com.serverwatch.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ServerwatchBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServerwatchBackendApplication.class, args);
    }

}
