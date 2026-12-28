package com.harshkumar.banking.accounts;

import com.harshkumar.banking.accounts.dto.AccountsContactInfoDto;
import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.harshkumar.banking.accounts.service.client.CardsClient;
import com.harshkumar.banking.accounts.service.client.LoansClient;
import org.springframework.web.service.registry.ImportHttpServices;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@ImportHttpServices(group = "loans", types = LoansClient.class)
@ImportHttpServices(group = "cards", types = CardsClient.class)
/*@ComponentScans({ @ComponentScan("com.harshkumar.banking.accounts.controller") })
@EnableJpaRepositories("com.harshkumar.banking.accounts.repository")
@EntityScan("com.harshkumar.banking.accounts.model")*/
@EnableJpaAuditing(auditorAwareRef = "auditAwareImpl")
@EnableConfigurationProperties(value = {AccountsContactInfoDto.class})
@OpenAPIDefinition(
		info = @Info(
				title = "Accounts microservice REST API Documentation",
				description = "HarshBank Accounts microservice REST API Documentation",
				version = "v1",
				contact = @Contact(
						name = "Harsh Kumar"
				),
				license = @License(
						name = "Apache 2.0",
						url = "https://example.com/harsh-kumar"
				)
		),
		externalDocs = @ExternalDocumentation(
				description =  "HarshBank Accounts microservice REST API Documentation",
				url = "https://example.com/docs/banking-platform"
		)
)
public class AccountsApplication {

	public static void main(String[] args) {
		SpringApplication.run(AccountsApplication.class, args);
	}

}
