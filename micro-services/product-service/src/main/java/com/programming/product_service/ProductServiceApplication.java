package com.programming.product_service;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
//@EnableEurekaClient
public class ProductServiceApplication {



	public static void main(String[] args) {

		SpringApplication.run(ProductServiceApplication.class, args);
	}

	@Bean
	public MongoClient mongoClient() {
		return MongoClients.create("mongodb+srv://abhijeetgajare96_db_user:Abhijeet@cluster0.0hb1wmd.mongodb.net/product?retryWrites=true&w=majority");
	}

}
