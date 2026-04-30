package com.shoppinglist.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

	@Bean
	public OpenAPI shoppingListOpenApi() {
		return new OpenAPI()
			.info(new Info()
				.title("Shopping List Backend API")
				.version("v1")
				.description("REST API documentation for the Shopping List backend service."));
	}
}

