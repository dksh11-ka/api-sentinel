package com.apisentinel.api_sentinal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ApiSentinalApplication {

	public static void main(String[] args) {
        SpringApplication.run(ApiSentinalApplication.class, args);
	}

}
