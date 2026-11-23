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

import io.github.hvogel.clientes.config.PadariaCatalogo.SeedItem;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.service.ProdutoImagemService;
import io.github.hvogel.clientes.service.ProdutoService;

@Component
@Order(100)
@ConditionalOnProperty(name = "app.seed.padaria.enabled", havingValue = "true")
public class PadariaSeedRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(PadariaSeedRunner.class);

	private final ProdutosRepository produtosRepository;
	private final ProdutoService produtoService;
	private final ProdutoImagemService produtoImagemService;

	public PadariaSeedRunner(ProdutosRepository produtosRepository, ProdutoService produtoService,
			ProdutoImagemService produtoImagemService) {
		this.produtosRepository = produtosRepository;
		this.produtoService = produtoService;
		this.produtoImagemService = produtoImagemService;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (produtosRepository.count() > 0) {
			log.info("Seed padaria ignorado: ja existem {} produtos cadastrados.", produtosRepository.count());
			return;
		}

		log.info("Iniciando seed de produtos da padaria...");
		List<SeedItem> itens = PadariaCatalogo.catalogoBase();
		int imagens = 0;
		for (SeedItem item : itens) {
			Produto produto = new Produto();
			produto.setDescricao(item.descricao());
			produto.setCategoria(item.categoria());
			produto.setTamanho(item.tamanho());
			produto.setSabor(item.sabor());
			produto.setPreco(item.preco());
			produto.setEstoque(item.estoque());
			produto.setLancamento(Boolean.FALSE);
			Produto salvo = produtoService.salvar(produto);
			imagens += carregarImagens(salvo.getId(), item.imagePrefix());
		}
		log.info("Seed padaria concluido: {} produtos e {} imagens.", itens.size(), imagens);
	}

	private int carregarImagens(Integer produtoId, String imagePrefix) {
		PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
		int count = 0;
		try {
			Resource[] resources = resolver.getResources("classpath:seed/padaria/" + imagePrefix + "-*.jpg");
			int ordem = 0;
			for (Resource resource : resources) {
				if (!resource.exists() || !resource.isReadable()) {
					continue;
				}
				byte[] data = readAll(resource);
				boolean principal = ordem == 0;
				produtoImagemService.salvarBytes(produtoId, resource.getFilename(), "image/jpeg", data, ordem, principal);
				ordem++;
				count++;
			}
		} catch (IOException e) {
			log.warn("Falha ao carregar imagens do prefixo {}: {}", imagePrefix, e.getMessage());
		}
		return count;
	}

	private byte[] readAll(Resource resource) throws IOException {
		try (InputStream in = resource.getInputStream()) {
			return in.readAllBytes();
		}
	}
}
