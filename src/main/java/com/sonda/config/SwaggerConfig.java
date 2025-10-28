package com.sonda.config;

import java.util.Collections;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@Configuration
@EnableSwagger2
public class SwaggerConfig {

	@Bean
    public Docket api() {
        return new Docket(DocumentationType.SWAGGER_2)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.sonda.controller"))
                .paths(PathSelectors.any())
                .build();
    }

	private ApiInfo apiInfo() {
	    return new ApiInfo(
	            "API Prueba Sonda",
	            "Documentación de la API REST del proyecto Prueba Sonda.",
	            "1.0",
	            "Términos de servicio",
	            new Contact("Equipo Sonda", "https://www.sonda.com", "soporte@sonda.com"),
	            "Licencia API", "https://www.sonda.com/licencia", Collections.emptyList());
	}
}
