package com.example.order.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan; // <-- YENİ IMPORT
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories; // <-- YENİ IMPORT

@ComponentScan(basePackages = {
		"com.example.order.service",
		"com.example.common.logging.publisher",
		"com.example.common.security.config",
		"com.example.common.error.publisher"
})
@EnableJpaRepositories(basePackages = {
		"com.example.order.service.repository"
})
@SpringBootApplication
public class OrderServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderServiceApplication.class, args);
	}
	@Bean
	public MessageSource messageSource() {
		ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
		messageSource.setBasename("classpath:order_error_messages");
		messageSource.setDefaultEncoding("UTF-8");
		return messageSource;
	}


}