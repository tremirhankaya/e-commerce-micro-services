package com.example.product.service;

import com.example.product.service.service.ProductService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.context.MessageSource; // <-- YENİ IMPORT

@ComponentScan(basePackages = {
		"com.example.product.service",
		"com.example.common.logging.publisher",
		"com.example.common.security.config",
		"com.example.common.error.publisher"
})
@SpringBootApplication
public class ProductServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProductServiceApplication.class, args);
	}

	@Bean
	CommandLineRunner seedData(ProductService productService) {
		return args -> {
		};
	}

	// YENİ EKLENDİ: Hata mesajı properties dosyasını Spring'e tanıt
	@Bean
	public MessageSource messageSource() {
		ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
		// "classpath:" kök dizini (src/main/resources) temsil eder
		// .properties uzantısını yazmıyoruz
		messageSource.setBasename("classpath:product_error_messages");
		messageSource.setDefaultEncoding("UTF-8"); // Türkçe karakterler için
		return messageSource;
	}
}