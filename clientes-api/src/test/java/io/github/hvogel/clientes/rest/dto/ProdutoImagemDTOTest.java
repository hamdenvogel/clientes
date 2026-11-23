package io.github.hvogel.clientes.rest.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.entity.ProdutoImagem;

class ProdutoImagemDTOTest {

	@Test
	void construtor_mapeiaEntityEMontaUrl() {
		Produto produto = new Produto();
		produto.setId(15);

		ProdutoImagem imagem = new ProdutoImagem();
		imagem.setId(3);
		imagem.setProduto(produto);
		imagem.setFileName("pao-de-queijo-1.jpg");
		imagem.setMimeType("image/jpeg");
		imagem.setOrdem(0);
		imagem.setPrincipal(true);
		imagem.setSizeBytes(1024L);

		ProdutoImagemDTO dto = new ProdutoImagemDTO(imagem);

		assertEquals(3, dto.getId());
		assertEquals(15, dto.getProdutoId());
		assertEquals("pao-de-queijo-1.jpg", dto.getFileName());
		assertEquals("image/jpeg", dto.getMimeType());
		assertEquals(0, dto.getOrdem());
		assertTrue(dto.isPrincipal());
		assertEquals(1024L, dto.getSizeBytes());
		assertEquals("/api/produtos/15/imagens/3", dto.getUrl());
	}

	@Test
	void gettersAndSetters() {
		ProdutoImagemDTO dto = new ProdutoImagemDTO();
		dto.setId(1);
		dto.setProdutoId(2);
		dto.setFileName("foto.jpg");
		dto.setMimeType("image/jpeg");
		dto.setOrdem(1);
		dto.setPrincipal(false);
		dto.setSizeBytes(200L);
		dto.setUrl("/api/produtos/2/imagens/1");

		assertEquals(1, dto.getId());
		assertEquals(2, dto.getProdutoId());
		assertEquals("foto.jpg", dto.getFileName());
		assertEquals("image/jpeg", dto.getMimeType());
		assertEquals(1, dto.getOrdem());
		assertEquals(false, dto.isPrincipal());
		assertEquals(200L, dto.getSizeBytes());
		assertEquals("/api/produtos/2/imagens/1", dto.getUrl());
	}
}
