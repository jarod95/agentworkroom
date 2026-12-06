package com.jarod.agentworkroom;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AgentworkroomServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(AgentworkroomServerApplication.class, args);
	}

}
