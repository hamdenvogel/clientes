package io.github.hvogel.clientes.rest.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class ProdutoDTOTest {

	@Test
	void testGettersAndSetters() {
		ProdutoDTO dto = new ProdutoDTO();

		dto.setId(1);
		dto.setDescricao("Pizza Margherita");
		dto.setCategoria("Pizza");
		dto.setTamanho("M");
		dto.setSabor("Margherita");
		dto.setPreco(new BigDecimal("45.90"));
		dto.setEstoque(20);
		dto.setLancamento(true);

		assertEquals(1, dto.getId());
		assertEquals("Pizza Margherita", dto.getDescricao());
		assertEquals("Pizza", dto.getCategoria());
		assertEquals("M", dto.getTamanho());
		assertEquals("Margherita", dto.getSabor());
		assertEquals(new BigDecimal("45.90"), dto.getPreco());
		assertEquals(20, dto.getEstoque());
		assertEquals(Boolean.TRUE, dto.getLancamento());
	}

	@Test
	void testEquals() {
		ProdutoDTO dto1 = new ProdutoDTO();
		dto1.setId(1);
		dto1.setDescricao("Produto");

		ProdutoDTO dto2 = new ProdutoDTO();
		dto2.setId(1);
		dto2.setDescricao("Produto");

		ProdutoDTO dto3 = new ProdutoDTO();
		dto3.setId(2);

		assertEquals(dto1, dto2);
		assertNotEquals(dto1, dto3);
	}

	@Test
	void testHashCode() {
		ProdutoDTO dto1 = new ProdutoDTO();
		dto1.setId(1);

		ProdutoDTO dto2 = new ProdutoDTO();
		dto2.setId(1);

		assertEquals(dto1.hashCode(), dto2.hashCode());
	}

	@Test
	void testToString() {
		ProdutoDTO dto = new ProdutoDTO();
		dto.setDescricao("Produto Teste");
		dto.setCategoria("Bebida");

		String result = dto.toString();
		assertNotNull(result);
		assertTrue(result.contains("Produto Teste"));
		assertTrue(result.contains("Bebida"));
	}
}
