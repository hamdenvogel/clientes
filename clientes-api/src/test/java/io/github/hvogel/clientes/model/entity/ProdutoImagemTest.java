package io.github.hvogel.clientes.model.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class ProdutoImagemTest {

	@Test
	void gettersAndSetters() {
		Produto produto = new Produto();
		produto.setId(1);

		ProdutoImagem imagem = new ProdutoImagem();
		imagem.setId(10);
		imagem.setProduto(produto);
		imagem.setFileName("coxinha-1.jpg");
		imagem.setMimeType("image/jpeg");
		imagem.setSizeBytes(2048L);
		imagem.setOrdem(0);
		imagem.setPrincipal(true);
		imagem.setData(new byte[] { 1, 2, 3 });
		LocalDateTime agora = LocalDateTime.now();
		imagem.setCreatedAt(agora);

		assertEquals(10, imagem.getId());
		assertEquals(produto, imagem.getProduto());
		assertEquals("coxinha-1.jpg", imagem.getFileName());
		assertEquals("image/jpeg", imagem.getMimeType());
		assertEquals(2048L, imagem.getSizeBytes());
		assertEquals(0, imagem.getOrdem());
		assertTrue(imagem.isPrincipal());
		assertEquals(3, imagem.getData().length);
		assertEquals(agora, imagem.getCreatedAt());
	}

	@Test
	void prePersist_preencheDefaults() {
		ProdutoImagem imagem = new ProdutoImagem();
		imagem.setOrdem(null);
		imagem.prePersist();

		assertNotNull(imagem.getCreatedAt());
		assertEquals(0, imagem.getOrdem());
		assertFalse(imagem.isPrincipal());
	}
}
