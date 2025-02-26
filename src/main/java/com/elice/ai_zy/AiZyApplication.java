package com.elice.ai_zy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AiZyApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiZyApplication.class, args);
	}

}
