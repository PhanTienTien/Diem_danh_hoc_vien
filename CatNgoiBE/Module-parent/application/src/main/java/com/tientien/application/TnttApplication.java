package com.tientien.application;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.tientien")
public class TnttApplication {

    public static void main(String[] args) {
        SpringApplication.run(TnttApplication.class, args);
    }
}
