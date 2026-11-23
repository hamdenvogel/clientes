package io.github.hvogel.clientes.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import io.github.hvogel.clientes.model.entity.ProdutoImagem;

public interface ProdutoImagemService {

	ProdutoImagem salvar(Integer produtoId, MultipartFile file, boolean principal) throws IOException;

	ProdutoImagem salvarBytes(Integer produtoId, String fileName, String mimeType, byte[] data, int ordem,
			boolean principal);

	List<ProdutoImagem> listarPorProduto(Integer produtoId);

	Optional<ProdutoImagem> obterPorId(Integer produtoId, Integer imagemId);

	Optional<ProdutoImagem> obterPrincipal(Integer produtoId);

	void deletar(Integer produtoId, Integer imagemId);

	void deletarTodasDoProduto(Integer produtoId);

	void definirPrincipal(Integer produtoId, Integer imagemId);
}
