package com.polyexecute;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.polyexecute.configuration.PolyExecuteProperties;

@SpringBootApplication
@EnableConfigurationProperties(PolyExecuteProperties.class)
public class PolyExecuteApplication {

    public static void main(String[] args) {
        SpringApplication.run(PolyExecuteApplication.class, args);
    }
}
