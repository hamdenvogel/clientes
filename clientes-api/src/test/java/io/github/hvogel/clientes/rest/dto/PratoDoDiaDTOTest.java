package io.github.hvogel.clientes.rest.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import io.github.hvogel.clientes.model.entity.PratoDoDia;
import io.github.hvogel.clientes.model.entity.Produto;

class PratoDoDiaDTOTest {

	@Test
	void construtor_mapeiaEntityECalculaPreco() {
		Produto produto = new Produto();
		produto.setId(7);
		produto.setDescricao("Coxinha de frango");
		produto.setCategoria("Salgados");
		produto.setPreco(new BigDecimal("10.00"));

		PratoDoDia entity = new PratoDoDia();
		entity.setId(3);
		entity.setDiaSemana(2);
		entity.setTitulo("Terça do salgado");
		entity.setDescricao("Coxinha com desconto");
		entity.setDescontoPercentual(new BigDecimal("15.00"));
		entity.setAtivo(true);
		entity.setProduto(produto);

		PratoDoDiaDTO dto = new PratoDoDiaDTO(entity);

		assertEquals(3, dto.getId());
		assertEquals(2, dto.getDiaSemana());
		assertEquals("Terça-feira", dto.getDiaSemanaLabel());
		assertEquals("Terça do salgado", dto.getTitulo());
		assertEquals("Coxinha com desconto", dto.getDescricao());
		assertEquals(7, dto.getProdutoId());
		assertEquals("Coxinha de frango", dto.getProdutoDescricao());
		assertEquals("Salgados", dto.getProdutoCategoria());
		assertEquals(new BigDecimal("10.00"), dto.getPrecoOriginal());
		assertEquals(new BigDecimal("15.00"), dto.getDescontoPercentual());
		assertEquals(new BigDecimal("8.50"), dto.getPrecoComDesconto());
		assertTrue(dto.getAtivo());
	}

	@Test
	void labelDiaSemana_todosOsDias() {
		assertEquals("Segunda-feira", PratoDoDiaDTO.labelDiaSemana(1));
		assertEquals("Terça-feira", PratoDoDiaDTO.labelDiaSemana(2));
		assertEquals("Quarta-feira", PratoDoDiaDTO.labelDiaSemana(3));
		assertEquals("Quinta-feira", PratoDoDiaDTO.labelDiaSemana(4));
		assertEquals("Sexta-feira", PratoDoDiaDTO.labelDiaSemana(5));
		assertEquals("Sábado", PratoDoDiaDTO.labelDiaSemana(6));
		assertEquals("Domingo", PratoDoDiaDTO.labelDiaSemana(7));
		assertEquals("", PratoDoDiaDTO.labelDiaSemana(null));
		assertEquals("Dia 9", PratoDoDiaDTO.labelDiaSemana(9));
	}

	@Test
	void calcularPrecoComDesconto_casosLimite() {
		assertNull(PratoDoDiaDTO.calcularPrecoComDesconto(null, new BigDecimal("10")));
		assertEquals(new BigDecimal("10.00"),
				PratoDoDiaDTO.calcularPrecoComDesconto(new BigDecimal("10.00"), null));
		assertEquals(new BigDecimal("10.00"),
				PratoDoDiaDTO.calcularPrecoComDesconto(new BigDecimal("10.00"), BigDecimal.ZERO));
		assertEquals(new BigDecimal("8.00"),
				PratoDoDiaDTO.calcularPrecoComDesconto(new BigDecimal("10.00"), new BigDecimal("20")));
		assertEquals(new BigDecimal("0.00"),
				PratoDoDiaDTO.calcularPrecoComDesconto(new BigDecimal("10.00"), new BigDecimal("100")));
	}

	@Test
	void gettersAndSetters() {
		PratoDoDiaDTO dto = new PratoDoDiaDTO();
		dto.setId(1);
		dto.setDiaSemana(5);
		dto.setDiaSemanaLabel("Sexta-feira");
		dto.setTitulo("Sexta do pastel");
		dto.setDescricao("Pastel promocional");
		dto.setProdutoId(2);
		dto.setProdutoDescricao("Pastel de carne");
		dto.setProdutoCategoria("Salgados");
		dto.setPrecoOriginal(new BigDecimal("9.50"));
		dto.setDescontoPercentual(new BigDecimal("15.00"));
		dto.setPrecoComDesconto(new BigDecimal("8.08"));
		dto.setAtivo(false);

		InfoResponseDTO info = InfoResponseDTO.builder().withMensagem("ok").withTitulo("Informação").build();
		dto.setInfoResponseDTO(info);

		assertEquals(1, dto.getId());
		assertEquals(5, dto.getDiaSemana());
		assertEquals("Sexta-feira", dto.getDiaSemanaLabel());
		assertEquals("Sexta do pastel", dto.getTitulo());
		assertEquals("Pastel promocional", dto.getDescricao());
		assertEquals(2, dto.getProdutoId());
		assertEquals("Pastel de carne", dto.getProdutoDescricao());
		assertEquals("Salgados", dto.getProdutoCategoria());
		assertEquals(new BigDecimal("9.50"), dto.getPrecoOriginal());
		assertEquals(new BigDecimal("15.00"), dto.getDescontoPercentual());
		assertEquals(new BigDecimal("8.08"), dto.getPrecoComDesconto());
		assertEquals(false, dto.getAtivo());
		assertEquals(info, dto.getInfoResponseDTO());
	}
}
