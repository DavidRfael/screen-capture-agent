package br.com.chamado.chamado_crawler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChamadoCrawlerApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(ChamadoCrawlerApplication.class);
		app.setHeadless(false);
		app.run(args);
	}

}
