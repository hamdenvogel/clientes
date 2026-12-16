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

import io.github.hvogel.clientes.config.NatalinosCatalogo;
import io.github.hvogel.clientes.config.NatalinosCatalogo.SeedItem;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO;
import io.github.hvogel.clientes.service.NatalinosCardapioService;
import io.github.hvogel.clientes.service.ProdutoImagemService;
import io.github.hvogel.clientes.service.ProdutoService;

@Service
public class NatalinosCardapioServiceImpl implements NatalinosCardapioService {

	private static final Logger log = LoggerFactory.getLogger(NatalinosCardapioServiceImpl.class);
	private static final int QUANTIDADE_MIN = 1;
	private static final int QUANTIDADE_MAX = 50;

	private final ProdutosRepository produtosRepository;
	private final ProdutoService produtoService;
	private final ProdutoImagemService produtoImagemService;

	public NatalinosCardapioServiceImpl(ProdutosRepository produtosRepository, ProdutoService produtoService,
			ProdutoImagemService produtoImagemService) {
		this.produtosRepository = produtosRepository;
		this.produtoService = produtoService;
		this.produtoImagemService = produtoImagemService;
	}

	@Override
	@Transactional
	public PadariaEnriquecerResultadoDTO enriquecer(int quantidade, boolean atualizarImagens) {
		int qtd = Math.max(QUANTIDADE_MIN, Math.min(QUANTIDADE_MAX, quantidade));

		// Mesma regra de ProdutoServiceImpl.capitalizarDescricao — senão existsByDescricao
		// não acha o registro já salvo e o seed tenta inserir de novo (400).
		List<SeedItem> faltantes = NatalinosCatalogo.catalogoCompleto().stream()
				.filter(item -> !produtosRepository.existsByDescricao(normalizarDescricao(item.descricao())))
				.collect(Collectors.toList());

		List<SeedItem> selecionados = faltantes.stream().limit(qtd).collect(Collectors.toList());
		List<String> inseridos = new ArrayList<>();
		int imagens = 0;

		for (SeedItem item : selecionados) {
			String descricao = normalizarDescricao(item.descricao());
			if (produtosRepository.existsByDescricao(descricao)) {
				continue;
			}
			Produto produto = new Produto();
			produto.setDescricao(descricao);
			produto.setCategoria(item.categoria());
			produto.setTamanho(item.tamanho());
			produto.setSabor(item.sabor());
			produto.setPreco(item.preco());
			produto.setEstoque(item.estoque());
			produto.setCodigoReferencia(item.codigoReferencia());
			produto.setDetalhes(item.detalhes());
			produto.setServePessoas(item.servePessoas());
			produto.setLancamento(Boolean.TRUE);
			produto.setGourmet(item.kit());
			produto.setFavorito(item.kit());
			produto.setSobremesaEspecial(NatalinosCatalogo.CAT_DOCES.equals(item.categoria()));
			Produto salvo = produtoService.salvar(produto);
			imagens += carregarImagens(salvo.getId(), item.imagePrefix());
			inseridos.add(descricao);
		}

		int imagensAtualizadas = 0;
		if (atualizarImagens) {
			imagensAtualizadas = sincronizarImagens();
		}

		int restantes = faltantes.size() - selecionados.size();
		String mensagem;
		if (inseridos.isEmpty() && imagensAtualizadas == 0) {
			mensagem = "Cardápio natalino já está completo — nenhum item novo para inserir.";
		} else if (inseridos.isEmpty()) {
			mensagem = String.format("Fotos natalinas atualizadas (%d imagem(ns)).", imagensAtualizadas);
		} else {
			mensagem = String.format(
					"Natalinos carregados: %d produto(s) e %d imagem(ns). Restam %d no catálogo.",
					inseridos.size(), imagens, Math.max(0, restantes));
			if (imagensAtualizadas > 0) {
				mensagem += String.format(" Também atualizadas %d foto(s) de itens já existentes.",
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

	/** Substitui fotos seed dos natalinos já cadastrados (por descrição). */
	private int sincronizarImagens() {
		int total = 0;
		for (SeedItem item : NatalinosCatalogo.catalogoCompleto()) {
			Optional<Produto> opt = produtosRepository.findByDescricao(normalizarDescricao(item.descricao()));
			if (opt.isEmpty()) {
				continue;
			}
			Integer produtoId = opt.get().getId();
			produtoImagemService.deletarTodasDoProduto(produtoId);
			total += carregarImagens(produtoId, item.imagePrefix());
		}
		return total;
	}

	/** Alinhado a ProdutoServiceImpl.capitalizarDescricao. */
	private static String normalizarDescricao(String descricao) {
		if (descricao == null || descricao.isBlank()) {
			return descricao;
		}
		String trimada = descricao.trim();
		return trimada.substring(0, 1).toUpperCase() + trimada.substring(1).toLowerCase();
	}

	private int carregarImagens(Integer produtoId, String imagePrefix) {
		if (imagePrefix == null || imagePrefix.isBlank()) {
			return 0;
		}
		PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
		int count = 0;
		try {
			Resource[] resources = resolver.getResources("classpath:seed/natalinos/" + imagePrefix + "-*.jpg");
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
			log.warn("Falha ao carregar imagens natalinas do prefixo {}: {}", imagePrefix, e.getMessage());
		}
		return count;
	}

	private byte[] readAll(Resource resource) throws IOException {
		try (InputStream in = resource.getInputStream()) {
			return in.readAllBytes();
		}
	}
}
