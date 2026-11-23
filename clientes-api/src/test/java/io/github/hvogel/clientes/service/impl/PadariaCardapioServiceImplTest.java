package io.github.hvogel.clientes.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO;
import io.github.hvogel.clientes.service.ProdutoImagemService;
import io.github.hvogel.clientes.service.ProdutoService;

@ExtendWith(MockitoExtension.class)
class PadariaCardapioServiceImplTest {

	@Mock
	private ProdutosRepository produtosRepository;

	@Mock
	private ProdutoService produtoService;

	@Mock
	private ProdutoImagemService produtoImagemService;

	@InjectMocks
	private PadariaCardapioServiceImpl service;

	@Test
	void enriquecer_insereQuantidadeSolicitadaSemDuplicar() {
		when(produtosRepository.existsByDescricao(anyString())).thenReturn(false);
		when(produtoService.salvar(any(Produto.class))).thenAnswer(invocation -> {
			Produto p = invocation.getArgument(0);
			p.setId(99);
			return p;
		});

		PadariaEnriquecerResultadoDTO resultado = service.enriquecer(3, false);

		assertEquals(3, resultado.getSolicitados());
		assertEquals(3, resultado.getInseridos());
		assertEquals(3, resultado.getDescricoes().size());
		assertTrue(resultado.getMensagem().contains("Cardápio enriquecido"));
		verify(produtoService, times(3)).salvar(any(Produto.class));
	}

	@Test
	void enriquecer_quandoCatalogoJaCompleto_naoInsere() {
		when(produtosRepository.existsByDescricao(anyString())).thenReturn(true);

		PadariaEnriquecerResultadoDTO resultado = service.enriquecer(10, false);

		assertEquals(0, resultado.getInseridos());
		assertEquals(0, resultado.getRestantesNoCatalogo());
		assertTrue(resultado.getMensagem().contains("completo"));
		verify(produtoService, times(0)).salvar(any(Produto.class));
	}

	@Test
	void enriquecer_marcaLancamentoNosNovos() {
		when(produtosRepository.existsByDescricao(anyString())).thenReturn(false);
		when(produtoService.salvar(any(Produto.class))).thenAnswer(invocation -> {
			Produto p = invocation.getArgument(0);
			assertTrue(Boolean.TRUE.equals(p.getLancamento()));
			assertTrue(p.getPreco() != null && p.getPreco().compareTo(BigDecimal.ZERO) > 0);
			p.setId(1);
			return p;
		});

		service.enriquecer(1, false);

		verify(produtoService, times(1)).salvar(any(Produto.class));
	}

	@Test
	void enriquecer_limitaQuantidadeMaxima() {
		when(produtosRepository.existsByDescricao(anyString())).thenReturn(false);
		when(produtoService.salvar(any(Produto.class))).thenAnswer(invocation -> {
			Produto p = invocation.getArgument(0);
			p.setId(1);
			return p;
		});

		PadariaEnriquecerResultadoDTO resultado = service.enriquecer(999, false);

		assertEquals(50, resultado.getSolicitados());
		assertEquals(50, resultado.getInseridos());
		verify(produtoService, times(50)).salvar(any(Produto.class));
	}

	@Test
	void enriquecer_quantidadeMinimaUm() {
		when(produtosRepository.existsByDescricao(anyString())).thenReturn(false);
		when(produtoService.salvar(any(Produto.class))).thenAnswer(invocation -> {
			Produto p = invocation.getArgument(0);
			p.setId(1);
			return p;
		});

		PadariaEnriquecerResultadoDTO resultado = service.enriquecer(0, false);

		assertEquals(1, resultado.getSolicitados());
		assertEquals(1, resultado.getInseridos());
	}
}
