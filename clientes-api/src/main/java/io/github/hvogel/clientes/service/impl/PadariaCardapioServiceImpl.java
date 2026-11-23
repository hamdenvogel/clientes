package io.github.hvogel.clientes.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.hvogel.clientes.config.PadariaCatalogo;
import io.github.hvogel.clientes.config.PadariaCatalogo.SeedItem;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO;
import io.github.hvogel.clientes.service.PadariaCardapioService;
import io.github.hvogel.clientes.service.ProdutoImagemService;
import io.github.hvogel.clientes.service.ProdutoService;

@Service
public class PadariaCardapioServiceImpl implements PadariaCardapioService {

	private static final Logger log = LoggerFactory.getLogger(PadariaCardapioServiceImpl.class);
	private static final int QUANTIDADE_MIN = 1;
	private static final int QUANTIDADE_MAX = 50;

	private final ProdutosRepository produtosRepository;
	private final ProdutoService produtoService;
	private final ProdutoImagemService produtoImagemService;

	public PadariaCardapioServiceImpl(ProdutosRepository produtosRepository, ProdutoService produtoService,
			ProdutoImagemService produtoImagemService) {
		this.produtosRepository = produtosRepository;
		this.produtoService = produtoService;
		this.produtoImagemService = produtoImagemService;
	}

	@Override
	@Transactional
	public PadariaEnriquecerResultadoDTO enriquecer(int quantidade, boolean atualizarImagens) {
		int qtd = Math.max(QUANTIDADE_MIN, Math.min(QUANTIDADE_MAX, quantidade));

		List<SeedItem> faltantes = PadariaCatalogo.catalogoCompleto().stream()
				.filter(item -> !produtosRepository.existsByDescricao(item.descricao()))
				.sorted((a, b) -> Boolean.compare(b.lancamento(), a.lancamento()))
				.collect(Collectors.toList());

		List<SeedItem> selecionados = faltantes.stream().limit(qtd).collect(Collectors.toList());
		List<String> inseridos = new ArrayList<>();
		int imagens = 0;

		for (SeedItem item : selecionados) {
			Produto produto = new Produto();
			produto.setDescricao(item.descricao());
			produto.setCategoria(item.categoria());
			produto.setTamanho(item.tamanho());
			produto.setSabor(item.sabor());
			produto.setPreco(item.preco());
			produto.setEstoque(item.estoque());
			produto.setLancamento(item.lancamento());
			Produto salvo = produtoService.salvar(produto);
			imagens += carregarImagens(salvo.getId(), item.imagePrefix());
			inseridos.add(item.descricao());
		}

		int imagensAtualizadas = 0;
		if (atualizarImagens) {
			imagensAtualizadas = sincronizarImagensLancamentos();
		}

		int restantes = faltantes.size() - selecionados.size();
		String mensagem;
		if (inseridos.isEmpty() && imagensAtualizadas == 0) {
			mensagem = "Nenhum produto novo para inserir: o cardápio já está completo.";
		} else if (inseridos.isEmpty()) {
			mensagem = String.format("Fotos dos lançamentos atualizadas (%d imagem(ns)).", imagensAtualizadas);
		} else {
			mensagem = String.format(
					"Cardápio enriquecido: %d produto(s) e %d imagem(ns). Restam %d no catálogo.",
					inseridos.size(), imagens, Math.max(0, restantes));
			if (imagensAtualizadas > 0) {
				mensagem += String.format(" Também atualizadas %d foto(s) de lançamentos já existentes.",
						imagensAtualizadas);
			}
		}

		log.info(mensagem);
		return PadariaEnriquecerResultadoDTO.builder()
				.solicitados(qtd)
				.inseridos(inseridos.size())
				.restantesNoCatalogo(Math.max(0, restantes))
				.descricoes(inseridos)
				.mensagem(mensagem)
				.build();
	}

	/**
	 * Substitui as fotos seed dos lançamentos já cadastrados (por descrição).
	 */
	private int sincronizarImagensLancamentos() {
		int total = 0;
		for (SeedItem item : PadariaCatalogo.catalogoLancamentos()) {
			Optional<Produto> opt = produtosRepository.findByDescricao(item.descricao());
			if (opt.isEmpty()) {
				continue;
			}
			Integer produtoId = opt.get().getId();
			produtoImagemService.deletarTodasDoProduto(produtoId);
			total += carregarImagens(produtoId, item.imagePrefix());
		}
		return total;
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
				produtoImagemService.salvarBytes(produtoId, resource.getFilename(), "image/jpeg", data, ordem,
						principal);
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
