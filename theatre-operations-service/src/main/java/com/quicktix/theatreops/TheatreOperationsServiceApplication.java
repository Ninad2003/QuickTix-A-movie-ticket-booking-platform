package com.quicktix.theatreops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.quicktix.theatreops.theatre.feign")
@EnableJpaRepositories(basePackages = "com.quicktix.theatreops.theatre.repository")
@EntityScan(basePackages = "com.quicktix.theatreops.theatre.entity")
@EnableMongoRepositories(basePackages = "com.quicktix.theatreops.showseat.repository")
@EnableMongoAuditing
@EnableScheduling
public class TheatreOperationsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TheatreOperationsServiceApplication.class, args);
    }
}
