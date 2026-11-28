package ca.keyin.vipgolfclub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI golfApi() {
		return new OpenAPI().info(new Info().title("VIP Golf Club API")
			.version("1.0.0")
			.description("Virginia Park Golf Club members, tournaments and registrations"));
	}

}
