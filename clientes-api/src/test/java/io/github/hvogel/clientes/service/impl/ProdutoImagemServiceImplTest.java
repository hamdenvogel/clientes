package io.github.hvogel.clientes.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.entity.ProdutoImagem;
import io.github.hvogel.clientes.model.repository.ProdutoImagemRepository;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;

@ExtendWith(MockitoExtension.class)
class ProdutoImagemServiceImplTest {

	@Mock
	private ProdutoImagemRepository repository;

	@Mock
	private ProdutosRepository produtosRepository;

	@InjectMocks
	private ProdutoImagemServiceImpl service;

	@Test
	void testSalvarBytes_Principal() {
		Produto produto = new Produto();
		produto.setId(1);
		when(produtosRepository.findById(1)).thenReturn(Optional.of(produto));
		when(repository.save(any(ProdutoImagem.class))).thenAnswer(invocation -> invocation.getArgument(0));

		byte[] data = new byte[] { 1, 2, 3 };
		ProdutoImagem result = service.salvarBytes(1, "pao.jpg", "image/jpeg", data, 0, true);

		assertTrue(result.isPrincipal());
		assertEquals("pao.jpg", result.getFileName());
		verify(repository).limparPrincipal(1);
		verify(repository).save(any(ProdutoImagem.class));
	}

	@Test
	void testListarPorProduto() {
		when(produtosRepository.existsById(1)).thenReturn(true);
		when(repository.findByProdutoIdOrderByOrdemAscIdAsc(1)).thenReturn(List.of(new ProdutoImagem()));

		List<ProdutoImagem> result = service.listarPorProduto(1);
		assertEquals(1, result.size());
	}
}
