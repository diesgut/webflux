package com.diesgut.bank;

import com.diesgut.bank.service.IDataGeneratorService;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

@Slf4j
@EnableReactiveMongoRepositories
@OpenAPIDefinition(
		info = @Info(
				title = "ms-wf-api-nosql",
				version = "v1",
				description = "This is the API for managing account movements",
				license = @License(
						name = "Apache 2.0",
						url = "https://www.apache.org/licenses/LICENSE-2.0"
				)
		),
		servers = @Server(url = "http://localhost:8080")
)
@SpringBootApplication
public class MsWfApiNosqlApplication implements CommandLineRunner {

	@Autowired
	IDataGeneratorService dataGeneratorService;

	public static void main(String[] args) {
		SpringApplication.run(MsWfApiNosqlApplication.class, args);
		log.debug("Total processors: {}", Runtime.getRuntime().availableProcessors());
	}

	@Override
	public void run(String... args) throws Exception {
		dataGeneratorService.deleteData();
		dataGeneratorService.generateData();
	}
}
