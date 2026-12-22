package com.homework.media_management;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Media Management API", version = "1.0"))
public class MediaManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(MediaManagementApplication.class, args);
	}

}
