package io.github.hvogel.clientes.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import io.github.hvogel.clientes.config.BrindeCatalogo.SeedItem;
import io.github.hvogel.clientes.model.entity.Brinde;
import io.github.hvogel.clientes.model.repository.BrindeRepository;
import io.github.hvogel.clientes.service.BrindeService;

@Component
@Order(110)
@ConditionalOnProperty(name = "app.seed.brindes.enabled", havingValue = "true")
public class BrindeSeedRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(BrindeSeedRunner.class);

	private final BrindeRepository brindeRepository;
	private final BrindeService brindeService;

	public BrindeSeedRunner(BrindeRepository brindeRepository, BrindeService brindeService) {
		this.brindeRepository = brindeRepository;
		this.brindeService = brindeService;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (brindeRepository.count() > 0) {
			log.info("Seed brindes ignorado: ja existem {} brindes cadastrados.", brindeRepository.count());
			return;
		}

		log.info("Iniciando seed de brindes da padaria...");
		List<SeedItem> itens = BrindeCatalogo.catalogoBase();
		int imagens = 0;
		for (SeedItem item : itens) {
			Brinde brinde = new Brinde();
			brinde.setNome(item.nome());
			brinde.setDescricao(item.descricao());
			brinde.setEstoque(item.estoque());
			brinde.setAtivo(Boolean.TRUE);
			Brinde salvo = brindeService.salvar(brinde);
			imagens += carregarFoto(salvo.getId(), item.imagePrefix());
		}
		log.info("Seed brindes concluido: {} brindes e {} fotos.", itens.size(), imagens);
	}

	private int carregarFoto(Integer brindeId, String imagePrefix) {
		PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
		try {
			Resource[] resources = resolver.getResources("classpath:seed/brindes/" + imagePrefix + "-*.jpg");
			for (Resource resource : resources) {
				if (!resource.exists() || !resource.isReadable()) {
					continue;
				}
				byte[] data = readAll(resource);
				brindeService.salvarFotoBytes(brindeId, resource.getFilename(), "image/jpeg", data);
				return 1;
			}
		} catch (IOException e) {
			log.warn("Falha ao carregar foto do brinde {}: {}", imagePrefix, e.getMessage());
		}
		return 0;
	}

	private byte[] readAll(Resource resource) throws IOException {
		try (InputStream in = resource.getInputStream()) {
			return in.readAllBytes();
		}
	}
}
