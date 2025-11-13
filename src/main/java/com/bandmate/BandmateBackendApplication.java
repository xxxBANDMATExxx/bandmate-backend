package com.bandmate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BandmateBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BandmateBackendApplication.class, args);
	}

}
