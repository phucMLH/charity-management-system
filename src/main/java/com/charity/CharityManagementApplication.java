package com.charity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class CharityManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(CharityManagementApplication.class, args);
    }
}
