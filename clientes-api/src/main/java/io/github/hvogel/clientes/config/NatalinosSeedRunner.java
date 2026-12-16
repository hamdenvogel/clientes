package io.github.hvogel.clientes.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO;
import io.github.hvogel.clientes.service.NatalinosCardapioService;

@Component
@Order(110)
@ConditionalOnProperty(name = "app.seed.natalinos.enabled", havingValue = "true")
public class NatalinosSeedRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(NatalinosSeedRunner.class);

	private final NatalinosCardapioService natalinosCardapioService;

	public NatalinosSeedRunner(NatalinosCardapioService natalinosCardapioService) {
		this.natalinosCardapioService = natalinosCardapioService;
	}

	@Override
	public void run(ApplicationArguments args) {
		log.info("Iniciando seed do cardápio natalino...");
		try {
			PadariaEnriquecerResultadoDTO resultado = natalinosCardapioService.enriquecer(50, true);
			log.info("Seed natalinos: {}", resultado.getMensagem());
		} catch (Exception e) {
			// Seed nunca deve impedir a subida da API (ex.: itens já cadastrados).
			log.warn("Seed natalinos ignorado/com falha: {}", e.getMessage());
		}
	}
}
