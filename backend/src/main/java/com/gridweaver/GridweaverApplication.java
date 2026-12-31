package com.gridweaver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GridweaverApplication {

	public static void main(String[] args) {
		SpringApplication.run(GridweaverApplication.class, args);
	}

}
