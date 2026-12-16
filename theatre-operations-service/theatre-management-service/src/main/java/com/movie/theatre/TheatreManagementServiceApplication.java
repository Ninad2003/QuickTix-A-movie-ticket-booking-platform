package com.movie.theatre;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication(scanBasePackages = { "com.movie.theatre", "com.quicktix.showseat_service" })
@EnableFeignClients(basePackages = "com.movie.theatre.feign")
@EnableJpaRepositories(basePackages = "com.movie.theatre.repository")
@EntityScan(basePackages = "com.movie.theatre.entity")
@EnableMongoRepositories(basePackages = "com.quicktix.showseat_service.repository")
@EnableMongoAuditing
@EnableScheduling
public class TheatreManagementServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TheatreManagementServiceApplication.class, args);
	}
}
