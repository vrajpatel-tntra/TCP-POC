package com.example.tcpserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TcpServerApplication {

	public static void main(String[] args) throws Exception {
		SpringApplication.run(TcpServerApplication.class, args);
		// Keep the application running
		Thread.currentThread().join();
	}
}