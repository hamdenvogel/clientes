package io.github.hvogel.clientes.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;

import io.github.hvogel.clientes.model.entity.PratoDoDia;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.rest.dto.PratoDoDiaDTO;
import io.github.hvogel.clientes.service.PratoDoDiaService;
import io.github.hvogel.clientes.test.base.BaseControllerTest;

@WebMvcTest(PratoDoDiaController.class)
@WithMockUser
@AutoConfigureMockMvc(addFilters = false)
class PratoDoDiaControllerTest extends BaseControllerTest {

	@MockBean
	private PratoDoDiaService pratoDoDiaService;

	@Test
	void listar() throws Exception {
		when(pratoDoDiaService.obterTodos()).thenReturn(Collections.emptyList());

		mockMvc.perform(get("/api/pratos-do-dia").with(csrf()))
				.andExpect(status().isOk());
	}

	@Test
	void obterPorId() throws Exception {
		when(pratoDoDiaService.obterPorId(1)).thenReturn(Optional.of(prato(1, 3)));

		mockMvc.perform(get("/api/pratos-do-dia/1").with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.diaSemana").value(3))
				.andExpect(jsonPath("$.titulo").value("Quarta-feira: Dia da Pizza"))
				.andExpect(jsonPath("$.descontoPercentual").value(20.00));
	}

	@Test
	void obterPorId_naoEncontrado() throws Exception {
		when(pratoDoDiaService.obterPorId(99)).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/pratos-do-dia/99").with(csrf()))
				.andExpect(status().isNotFound());
	}

	@Test
	void hoje() throws Exception {
		when(pratoDoDiaService.obterDeHoje()).thenReturn(Optional.of(prato(1, 3)));

		mockMvc.perform(get("/api/pratos-do-dia/hoje").with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.titulo").value("Quarta-feira: Dia da Pizza"))
				.andExpect(jsonPath("$.produtoDescricao").value("Pizza calabresa"));
	}

	@Test
	void hoje_naoEncontrado() throws Exception {
		when(pratoDoDiaService.obterDeHoje()).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/pratos-do-dia/hoje").with(csrf()))
				.andExpect(status().isNotFound());
	}

	@Test
	void salvar() throws Exception {
		PratoDoDiaDTO dto = new PratoDoDiaDTO();
		dto.setDiaSemana(3);
		dto.setTitulo("Quarta-feira: Dia da Pizza");
		dto.setDescricao("Fatia quentinha");
		dto.setProdutoId(10);
		dto.setDescontoPercentual(new BigDecimal("20.00"));
		dto.setAtivo(true);

		when(pratoDoDiaService.salvar(any(PratoDoDia.class))).thenAnswer(inv -> {
			PratoDoDia p = inv.getArgument(0);
			p.setId(1);
			p.setProduto(produto());
			return p;
		});

		mockMvc.perform(post("/api/pratos-do-dia")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(dto)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.infoResponseDTO.mensagem").value("Prato do dia criado com sucesso."));
	}

	@Test
	void atualizar() throws Exception {
		PratoDoDia existente = prato(1, 3);
		when(pratoDoDiaService.obterPorId(1)).thenReturn(Optional.of(existente));
		when(pratoDoDiaService.atualizar(any(PratoDoDia.class), anyBoolean())).thenReturn(existente);

		PratoDoDiaDTO dto = new PratoDoDiaDTO();
		dto.setDiaSemana(3);
		dto.setTitulo("Quarta pizza atualizada");
		dto.setProdutoId(10);
		dto.setDescontoPercentual(new BigDecimal("25.00"));
		dto.setAtivo(true);

		mockMvc.perform(put("/api/pratos-do-dia/1")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(dto)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.infoResponseDTO.mensagem").value("Prato do dia atualizado com sucesso."));
	}

	@Test
	void atualizar_naoEncontrado() throws Exception {
		when(pratoDoDiaService.obterPorId(1)).thenReturn(Optional.empty());

		PratoDoDiaDTO dto = new PratoDoDiaDTO();
		dto.setDiaSemana(1);
		dto.setTitulo("Segunda");
		dto.setProdutoId(10);
		dto.setDescontoPercentual(new BigDecimal("10.00"));

		mockMvc.perform(put("/api/pratos-do-dia/1")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(dto)))
				.andExpect(status().isNotFound());
	}

	@Test
	void deletar() throws Exception {
		PratoDoDia existente = prato(1, 3);
		when(pratoDoDiaService.obterPorId(1)).thenReturn(Optional.of(existente));
		doNothing().when(pratoDoDiaService).deletar(any(PratoDoDia.class));

		mockMvc.perform(delete("/api/pratos-do-dia/1").with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.mensagem").value("Prato do dia excluído com sucesso."));
	}

	@Test
	void deletar_naoEncontrado() throws Exception {
		when(pratoDoDiaService.obterPorId(1)).thenReturn(Optional.empty());

		mockMvc.perform(delete("/api/pratos-do-dia/1").with(csrf()))
				.andExpect(status().isNotFound());
	}

	private static PratoDoDia prato(Integer id, Integer dia) {
		PratoDoDia prato = new PratoDoDia();
		prato.setId(id);
		prato.setDiaSemana(dia);
		prato.setTitulo("Quarta-feira: Dia da Pizza");
		prato.setDescricao("Clássico da semana");
		prato.setDescontoPercentual(new BigDecimal("20.00"));
		prato.setAtivo(true);
		prato.setProduto(produto());
		return prato;
	}

	private static Produto produto() {
		Produto produto = new Produto();
		produto.setId(10);
		produto.setDescricao("Pizza calabresa");
		produto.setCategoria("Pizzas");
		produto.setPreco(new BigDecimal("12.50"));
		return produto;
	}
}
