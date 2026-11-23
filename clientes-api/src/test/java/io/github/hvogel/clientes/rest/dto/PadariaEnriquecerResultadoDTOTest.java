package io.github.hvogel.clientes.rest.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.Test;

class PadariaEnriquecerResultadoDTOTest {

	@Test
	void builder_preencheCampos() {
		PadariaEnriquecerResultadoDTO dto = PadariaEnriquecerResultadoDTO.builder()
				.solicitados(5)
				.inseridos(3)
				.restantesNoCatalogo(12)
				.descricoes(List.of("Pizza calabresa", "Torta de frango", "Sanduíche natural"))
				.mensagem("Cardápio enriquecido com 3 produto(s).")
				.build();

		assertEquals(5, dto.getSolicitados());
		assertEquals(3, dto.getInseridos());
		assertEquals(12, dto.getRestantesNoCatalogo());
		assertEquals(3, dto.getDescricoes().size());
		assertEquals("Cardápio enriquecido com 3 produto(s).", dto.getMensagem());
	}

	@Test
	void builder_defaultDescricoesNaoNulo() {
		PadariaEnriquecerResultadoDTO dto = PadariaEnriquecerResultadoDTO.builder()
				.solicitados(1)
				.inseridos(0)
				.build();
		assertNotNull(dto.getDescricoes());
		assertEquals(0, dto.getDescricoes().size());
	}
}
