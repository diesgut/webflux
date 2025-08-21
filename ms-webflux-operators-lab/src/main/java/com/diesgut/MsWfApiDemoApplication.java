package com.diesgut;

import com.diesgut.error_handlers.retry.ControlFlowRetry;
import com.diesgut.error_handlers.retry.RetryBackoff;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import reactor.tools.agent.ReactorDebugAgent;

@Slf4j
@SpringBootApplication
public class MsWfApiDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsWfApiDemoApplication.class, args);
		ReactorDebugAgent.init(); //for debug
		try {
			CommandLineRunner commandLineRunner = new RetryBackoff();
			commandLineRunner.run();
		}catch (Exception e) {
			log.error("Error", e);
		}
	}

}
