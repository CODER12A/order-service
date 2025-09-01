package com.allCombined.bootcamp6;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// By placing this class in the root package "com.allcombined.bootcamp6" and
// having the correct directory structure, this single annotation is all that's
// needed. It automatically enables component scanning for all sub-packages.
@SpringBootApplication
public class Bootcamp6Application {

	public static void main(String[] args) {
		SpringApplication.run(Bootcamp6Application.class, args);
	}

}

