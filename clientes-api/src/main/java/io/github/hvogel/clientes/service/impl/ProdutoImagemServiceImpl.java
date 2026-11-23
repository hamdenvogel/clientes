package io.github.hvogel.clientes.service.impl;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.entity.ProdutoImagem;
import io.github.hvogel.clientes.model.repository.ProdutoImagemRepository;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.service.ProdutoImagemService;
import io.github.hvogel.clientes.util.Messages;

@Service
public class ProdutoImagemServiceImpl implements ProdutoImagemService {

	private static final List<String> MIME_TYPES_PERMITIDOS = Arrays.asList("image/jpeg", "image/png", "image/webp");
	/** Limite por imagem na galeria do produto (alinhado ao multipart do Spring). */
	public static final long TAMANHO_MAXIMO_BYTES = 5L * 1024L * 1024L; // 5 MB

	private final ProdutoImagemRepository repository;
	private final ProdutosRepository produtosRepository;

	public ProdutoImagemServiceImpl(ProdutoImagemRepository repository, ProdutosRepository produtosRepository) {
		this.repository = repository;
		this.produtosRepository = produtosRepository;
	}

	@Override
	@Transactional
	public ProdutoImagem salvar(Integer produtoId, MultipartFile file, boolean principal) throws IOException {
		validarArquivo(file);
		byte[] data = file.getBytes();
		String mimeType = file.getContentType() == null ? "image/jpeg" : file.getContentType();
		String fileName = file.getOriginalFilename() == null ? "produto.png" : file.getOriginalFilename();
		int ordem = (int) repository.countByProdutoId(produtoId);
		boolean tornarPrincipal = principal || ordem == 0;
		return salvarBytes(produtoId, fileName, mimeType, data, ordem, tornarPrincipal);
	}

	@Override
	@Transactional
	public ProdutoImagem salvarBytes(Integer produtoId, String fileName, String mimeType, byte[] data, int ordem,
			boolean principal) {
		Produto produto = produtosRepository.findById(produtoId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.PRODUTO_NAO_ENCONTRADO));

		if (principal) {
			repository.limparPrincipal(produtoId);
		}

		ProdutoImagem imagem = new ProdutoImagem();
		imagem.setProduto(produto);
		imagem.setFileName(fileName);
		imagem.setMimeType(mimeType);
		imagem.setSizeBytes((long) data.length);
		imagem.setOrdem(ordem);
		imagem.setPrincipal(principal);
		imagem.setData(data);
		return repository.save(imagem);
	}

	@Override
	public List<ProdutoImagem> listarPorProduto(Integer produtoId) {
		garantirProduto(produtoId);
		return repository.findByProdutoIdOrderByOrdemAscIdAsc(produtoId);
	}

	@Override
	public Optional<ProdutoImagem> obterPorId(Integer produtoId, Integer imagemId) {
		garantirProduto(produtoId);
		return repository.findByIdAndProdutoId(imagemId, produtoId);
	}

	@Override
	public Optional<ProdutoImagem> obterPrincipal(Integer produtoId) {
		garantirProduto(produtoId);
		return repository.findFirstByProdutoIdAndPrincipalTrue(produtoId)
				.or(() -> repository.findByProdutoIdOrderByOrdemAscIdAsc(produtoId).stream().findFirst());
	}

	@Override
	@Transactional
	public void deletar(Integer produtoId, Integer imagemId) {
		ProdutoImagem imagem = repository.findByIdAndProdutoId(imagemId, produtoId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagem nao encontrada."));
		boolean eraPrincipal = imagem.isPrincipal();
		repository.delete(imagem);
		if (eraPrincipal) {
			List<ProdutoImagem> restantes = repository.findByProdutoIdOrderByOrdemAscIdAsc(produtoId);
			if (!restantes.isEmpty()) {
				ProdutoImagem novaPrincipal = restantes.get(0);
				novaPrincipal.setPrincipal(true);
				repository.save(novaPrincipal);
			}
		}
	}

	@Override
	@Transactional
	public void deletarTodasDoProduto(Integer produtoId) {
		repository.deleteByProdutoId(produtoId);
	}

	@Override
	@Transactional
	public void definirPrincipal(Integer produtoId, Integer imagemId) {
		ProdutoImagem imagem = repository.findByIdAndProdutoId(imagemId, produtoId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagem nao encontrada."));
		repository.limparPrincipal(produtoId);
		imagem.setPrincipal(true);
		repository.save(imagem);
	}

	private void garantirProduto(Integer produtoId) {
		if (!produtosRepository.existsById(produtoId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.PRODUTO_NAO_ENCONTRADO);
		}
	}

	private void validarArquivo(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("Arquivo de imagem e obrigatorio");
		}
		String mimeType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
		if (!MIME_TYPES_PERMITIDOS.contains(mimeType)) {
			throw new IllegalArgumentException("Formato de imagem nao permitido. Use JPG, PNG ou WEBP.");
		}
		if (file.getSize() > TAMANHO_MAXIMO_BYTES) {
			throw new IllegalArgumentException("Imagem excede o tamanho maximo de 5 MB.");
		}
	}
}
