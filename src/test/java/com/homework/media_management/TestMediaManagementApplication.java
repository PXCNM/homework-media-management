package com.homework.media_management;

import org.springframework.boot.SpringApplication;

public class TestMediaManagementApplication {

	public static void main(String[] args) {
		SpringApplication.from(MediaManagementApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
