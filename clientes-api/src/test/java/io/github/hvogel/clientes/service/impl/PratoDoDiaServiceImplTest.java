package io.github.hvogel.clientes.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.model.entity.PratoDoDia;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.PratoDoDiaRepository;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;

@ExtendWith(MockitoExtension.class)
class PratoDoDiaServiceImplTest {

	@Mock
	private PratoDoDiaRepository repository;

	@Mock
	private ProdutosRepository produtosRepository;

	@InjectMocks
	private PratoDoDiaServiceImpl service;

	@Test
	void salvar_sucessoComida() {
		Produto produto = produtoComida(10);
		PratoDoDia prato = novoPrato(null, 3, produto);

		when(repository.existsByDiaSemana(3)).thenReturn(false);
		when(produtosRepository.findById(10)).thenReturn(Optional.of(produto));
		when(repository.save(any(PratoDoDia.class))).thenAnswer(inv -> inv.getArgument(0));

		PratoDoDia salvo = service.salvar(prato);

		assertEquals("Quarta-feira: Dia da Pizza", salvo.getTitulo());
		assertEquals(produto, salvo.getProduto());
		assertTrue(salvo.getAtivo());
		verify(repository).save(prato);
	}

	@Test
	void salvar_rejeitaBebida() {
		Produto produto = new Produto();
		produto.setId(5);
		produto.setDescricao("Café expresso");
		produto.setCategoria("Bebidas");

		PratoDoDia prato = novoPrato(null, 1, produto);

		when(repository.existsByDiaSemana(1)).thenReturn(false);
		when(produtosRepository.findById(5)).thenReturn(Optional.of(produto));

		assertThrows(ResponseStatusException.class, () -> service.salvar(prato));
	}

	@Test
	void salvar_rejeitaDiaDuplicado() {
		PratoDoDia prato = novoPrato(null, 3, produtoComida(10));
		when(repository.existsByDiaSemana(3)).thenReturn(true);

		assertThrows(ResponseStatusException.class, () -> service.salvar(prato));
	}

	@Test
	void salvar_rejeitaDiaInvalido() {
		PratoDoDia prato = novoPrato(null, 0, produtoComida(10));
		assertThrows(ResponseStatusException.class, () -> service.salvar(prato));
	}

	@Test
	void salvar_rejeitaProdutoAusente() {
		PratoDoDia prato = novoPrato(null, 2, null);
		assertThrows(ResponseStatusException.class, () -> service.salvar(prato));
	}

	@Test
	void salvar_rejeitaProdutoNaoEncontrado() {
		Produto ref = new Produto();
		ref.setId(99);
		PratoDoDia prato = novoPrato(null, 2, ref);

		when(repository.existsByDiaSemana(2)).thenReturn(false);
		when(produtosRepository.findById(99)).thenReturn(Optional.empty());

		assertThrows(ResponseStatusException.class, () -> service.salvar(prato));
	}

	@Test
	void atualizar_sucesso() {
		Produto produto = produtoComida(10);
		PratoDoDia prato = novoPrato(1, 4, produto);
		prato.setTitulo("  Quinta do folhado  ");

		when(repository.existsByDiaSemanaAndIdNot(4, 1)).thenReturn(false);
		when(produtosRepository.findById(10)).thenReturn(Optional.of(produto));
		when(repository.save(any(PratoDoDia.class))).thenAnswer(inv -> inv.getArgument(0));

		PratoDoDia atualizado = service.atualizar(prato);

		assertEquals("Quinta do folhado", atualizado.getTitulo());
		verify(repository).save(prato);
	}

	@Test
	void atualizar_rejeitaDiaDuplicadoDeOutroRegistro() {
		PratoDoDia prato = novoPrato(1, 3, produtoComida(10));
		when(repository.existsByDiaSemanaAndIdNot(3, 1)).thenReturn(true);

		assertThrows(ResponseStatusException.class, () -> service.atualizar(prato));
	}

	@Test
	void deletar() {
		PratoDoDia prato = novoPrato(1, 3, produtoComida(10));
		service.deletar(prato);
		verify(repository).delete(prato);
	}

	@Test
	void obterPorId() {
		when(repository.findById(1)).thenReturn(Optional.of(novoPrato(1, 3, produtoComida(10))));
		assertTrue(service.obterPorId(1).isPresent());
	}

	@Test
	void obterTodos() {
		when(repository.findAllByOrderByDiaSemanaAsc()).thenReturn(List.of(novoPrato(1, 1, produtoComida(10))));
		assertEquals(1, service.obterTodos().size());
	}

	@Test
	void obterDeHoje() {
		int diaHoje = LocalDate.now(ZoneId.of("America/Sao_Paulo")).getDayOfWeek().getValue();
		when(repository.findByDiaSemanaAndAtivoTrue(diaHoje))
				.thenReturn(Optional.of(novoPrato(1, diaHoje, produtoComida(10))));

		Optional<PratoDoDia> hoje = service.obterDeHoje();
		assertTrue(hoje.isPresent());
		assertEquals(diaHoje, hoje.get().getDiaSemana());
	}

	@Test
	void obterDeHoje_vazio() {
		int diaHoje = LocalDate.now(ZoneId.of("America/Sao_Paulo")).getDayOfWeek().getValue();
		when(repository.findByDiaSemanaAndAtivoTrue(diaHoje)).thenReturn(Optional.empty());
		assertFalse(service.obterDeHoje().isPresent());
	}

	private static Produto produtoComida(Integer id) {
		Produto produto = new Produto();
		produto.setId(id);
		produto.setDescricao("Pizza calabresa");
		produto.setCategoria("Pizzas");
		produto.setPreco(new BigDecimal("12.50"));
		return produto;
	}

	private static PratoDoDia novoPrato(Integer id, Integer dia, Produto produto) {
		PratoDoDia prato = new PratoDoDia();
		prato.setId(id);
		prato.setDiaSemana(dia);
		prato.setTitulo("Quarta-feira: Dia da Pizza");
		prato.setDescricao("Promo");
		prato.setDescontoPercentual(new BigDecimal("20.00"));
		prato.setProduto(produto);
		return prato;
	}
}
