package com.tientien.application;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication(scanBasePackages = "com.tientien")
public class TnttApplication {

    public static void main(String[] args) {
        // Must run before SpringApplication.run() — the JVM default timezone has to be
        // correct before Hikari/Flyway open any JDBC connections, otherwise connections
        // established during the early part of context refresh (e.g. Flyway migration,
        // pool warm-up) pick up the container's default timezone (often UTC) instead of
        // Asia/Ho_Chi_Minh. A @PostConstruct on this bean does NOT guarantee it runs
        // before those connections are created, causing MySQL DATE columns to be read
        // off by hours depending on which pooled connection services a given request.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        SpringApplication.run(TnttApplication.class, args);
    }
}
