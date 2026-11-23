package io.github.hvogel.clientes.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import io.github.hvogel.clientes.config.PadariaCatalogo.SeedItem;

class PadariaCatalogoTest {

	@Test
	void catalogoBase_temItensEssenciaisDaPadaria() {
		List<SeedItem> base = PadariaCatalogo.catalogoBase();
		assertFalse(base.isEmpty());
		Set<String> descricoes = base.stream().map(SeedItem::descricao).collect(Collectors.toSet());
		assertTrue(descricoes.contains("Pão de queijo"));
		assertTrue(descricoes.contains("Coxinha de frango"));
		assertTrue(descricoes.contains("Bolo de chocolate"));
	}

	@Test
	void catalogoLancamentos_contemPizzaESanduiche() {
		List<SeedItem> lancamentos = PadariaCatalogo.catalogoLancamentos();
		assertFalse(lancamentos.isEmpty());
		Set<String> descricoes = lancamentos.stream().map(SeedItem::descricao).collect(Collectors.toSet());
		assertTrue(descricoes.contains("Pizza calabresa"));
		assertTrue(descricoes.contains("Sanduíche natural"));
		// Só a whitelist de novidades recebe lancamento=true (não o catálogo inteiro).
		assertTrue(lancamentos.stream()
				.filter(i -> "Pizza calabresa".equals(i.descricao()))
				.allMatch(SeedItem::lancamento));
		assertTrue(lancamentos.stream()
				.filter(i -> "Sanduíche natural".equals(i.descricao()))
				.noneMatch(SeedItem::lancamento));
		assertTrue(lancamentos.stream().anyMatch(SeedItem::lancamento));
		assertFalse(lancamentos.stream().allMatch(SeedItem::lancamento));
	}

	@Test
	void catalogoCompleto_uneBaseELancamentosSemDuplicarDescricao() {
		List<SeedItem> completo = PadariaCatalogo.catalogoCompleto();
		assertEquals(PadariaCatalogo.catalogoBase().size() + PadariaCatalogo.catalogoLancamentos().size(),
				completo.size());

		Set<String> unicas = new HashSet<>();
		for (SeedItem item : completo) {
			assertTrue(unicas.add(item.descricao()), "Descrição duplicada: " + item.descricao());
			assertTrue(item.preco().signum() > 0);
			assertFalse(item.categoria().isBlank());
		}
	}

	@Test
	void catalogo_temBebidasEComidas() {
		boolean temBebida = PadariaCatalogo.catalogoCompleto().stream()
				.anyMatch(i -> "Bebidas".equalsIgnoreCase(i.categoria()));
		boolean temComida = PadariaCatalogo.catalogoCompleto().stream()
				.anyMatch(i -> !"Bebidas".equalsIgnoreCase(i.categoria()));
		assertTrue(temBebida);
		assertTrue(temComida);
	}
}
