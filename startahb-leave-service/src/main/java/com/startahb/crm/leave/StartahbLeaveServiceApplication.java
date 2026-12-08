package com.startahb.crm.leave;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableDiscoveryClient
@SpringBootApplication
@EnableFeignClients
public class StartahbLeaveServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(StartahbLeaveServiceApplication.class, args);
	}

}
