package tech.giro.gtvarejo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GtvarejoCreditBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(GtvarejoCreditBackendApplication.class, args);
	}

}
