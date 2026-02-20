package com.iset;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient

public class UserServiceFitBerryApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServiceFitBerryApplication.class, args);
	}

}
