package com.example.startahb_chat_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class StartahbChatServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(StartahbChatServiceApplication.class, args);
    }
}
