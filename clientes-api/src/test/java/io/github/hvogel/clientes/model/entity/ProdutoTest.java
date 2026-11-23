package io.github.hvogel.clientes.model.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class ProdutoTest {

	@Test
	void testGettersAndSetters() {
		Produto p = new Produto();
		Integer id = 1;
		String descricao = "Pizza Calabresa";
		String categoria = "Pizza";
		String tamanho = "G";
		String sabor = "Calabresa";
		BigDecimal preco = BigDecimal.TEN;
		Integer estoque = 15;

		p.setId(id);
		p.setDescricao(descricao);
		p.setCategoria(categoria);
		p.setTamanho(tamanho);
		p.setSabor(sabor);
		p.setPreco(preco);
		p.setEstoque(estoque);
		p.setLancamento(true);

		assertEquals(id, p.getId());
		assertEquals(descricao, p.getDescricao());
		assertEquals(categoria, p.getCategoria());
		assertEquals(tamanho, p.getTamanho());
		assertEquals(sabor, p.getSabor());
		assertEquals(preco, p.getPreco());
		assertEquals(estoque, p.getEstoque());
		assertEquals(Boolean.TRUE, p.getLancamento());
	}

	@Test
	void testEqualsAndHashCode() {
		Produto p1 = new Produto();
		p1.setId(1);
		p1.setDescricao("A");

		Produto p2 = new Produto();
		p2.setId(1);
		p2.setDescricao("A");

		assertEquals(p1, p2);
		assertEquals(p1.hashCode(), p2.hashCode());

		p2.setId(2);
		assertNotEquals(p1, p2);

		p2.setId(1);
		p2.setDescricao("B");
		assertEquals(p1, p2);

		p2.setDescricao("A");
		p2.setPreco(BigDecimal.TEN);
		assertEquals(p1, p2);
	}
}
