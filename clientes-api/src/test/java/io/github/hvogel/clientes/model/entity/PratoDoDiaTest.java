package io.github.hvogel.clientes.model.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class PratoDoDiaTest {

	@Test
	void gettersAndSetters() {
		Produto produto = new Produto();
		produto.setId(10);

		PratoDoDia prato = new PratoDoDia();
		prato.setId(1);
		prato.setDiaSemana(3);
		prato.setTitulo("Quarta-feira: Dia da Pizza");
		prato.setDescricao("Promo da semana");
		prato.setProduto(produto);
		prato.setDescontoPercentual(new BigDecimal("20.00"));
		prato.setAtivo(true);

		assertEquals(1, prato.getId());
		assertEquals(3, prato.getDiaSemana());
		assertEquals("Quarta-feira: Dia da Pizza", prato.getTitulo());
		assertEquals("Promo da semana", prato.getDescricao());
		assertEquals(produto, prato.getProduto());
		assertEquals(new BigDecimal("20.00"), prato.getDescontoPercentual());
		assertTrue(prato.getAtivo());
	}

	@Test
	void equalsAndHashCode_porId() {
		PratoDoDia a = new PratoDoDia();
		a.setId(1);
		a.setTitulo("A");

		PratoDoDia b = new PratoDoDia();
		b.setId(1);
		b.setTitulo("B");

		PratoDoDia c = new PratoDoDia();
		c.setId(2);

		assertEquals(a, b);
		assertEquals(a.hashCode(), b.hashCode());
		assertNotEquals(a, c);
	}
}
