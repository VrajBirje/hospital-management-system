package com.vraj.vraj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class VrajApplication {

	public static void main(String[] args) {
		SpringApplication.run(VrajApplication.class, args);
	}
	@GetMapping("/health")  // Another example endpoint
    public String health() {
        return "Application is healthy!";
    }
	
}
