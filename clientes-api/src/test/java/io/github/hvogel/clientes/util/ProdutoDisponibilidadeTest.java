package io.github.hvogel.clientes.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import io.github.hvogel.clientes.enums.StatusProduto;
import io.github.hvogel.clientes.model.entity.Produto;

class ProdutoDisponibilidadeTest {

	@Test
	void descontinuadoNaoApareceNoCardapio() {
		Produto p = produto(StatusProduto.DESCONTINUADO, null);
		assertFalse(ProdutoDisponibilidade.visivelNoCardapio(p));
		assertFalse(ProdutoDisponibilidade.disponivelParaOferta(p));
	}

	@Test
	void esgotadoDeixaVagaNoPratoDoDia() {
		Produto p = produto(StatusProduto.ESGOTADO, null);
		assertTrue(ProdutoDisponibilidade.visivelNoCardapio(p));
		assertFalse(ProdutoDisponibilidade.disponivelParaOferta(p));
		assertTrue(ProdutoDisponibilidade.mensagemVagaPratoDoDia(p).contains("disponível"));
	}

	@Test
	void estreiaFuturaNaoOferta() {
		Produto p = produto(StatusProduto.ESTREIA, LocalDateTime.now().plusDays(2));
		assertTrue(ProdutoDisponibilidade.estreiaFutura(p));
		assertFalse(ProdutoDisponibilidade.disponivelParaOferta(p));
	}

	@Test
	void estreiaPassadaOferta() {
		Produto p = produto(StatusProduto.ESTREIA, LocalDateTime.now().minusHours(1));
		assertFalse(ProdutoDisponibilidade.estreiaFutura(p));
		assertTrue(ProdutoDisponibilidade.disponivelParaOferta(p));
	}

	private Produto produto(StatusProduto status, LocalDateTime dataEstreia) {
		Produto p = new Produto();
		p.setStatus(status);
		p.setDataEstreia(dataEstreia);
		return p;
	}
}
