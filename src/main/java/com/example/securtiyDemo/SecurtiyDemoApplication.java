package com.example.securtiyDemo;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.security.Key;
import java.util.Base64;


@SpringBootApplication
public class SecurtiyDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecurtiyDemoApplication.class, args);
	}



}
