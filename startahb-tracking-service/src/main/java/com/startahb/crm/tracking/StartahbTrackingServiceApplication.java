package com.startahb.crm.tracking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class StartahbTrackingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(StartahbTrackingServiceApplication.class, args);
		System.out.println("Application has been Started.");
	}

}
