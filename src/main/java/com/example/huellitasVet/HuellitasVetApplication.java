package com.example.huellitasVet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HuellitasVetApplication {

    @org.springframework.context.annotation.Bean
    java.time.Clock relojClinica() {
        return java.time.Clock.systemDefaultZone();
    }

    public static void main(String[] args) {
        SpringApplication.run(HuellitasVetApplication.class, args);
    }
}
