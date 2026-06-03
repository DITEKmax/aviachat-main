package ru.rutmiit.aviachat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AviaChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(AviaChatApplication.class, args);
    }
}
