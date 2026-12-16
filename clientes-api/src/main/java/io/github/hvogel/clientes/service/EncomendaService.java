package io.github.hvogel.clientes.service;

import java.util.List;
import java.util.Optional;

import io.github.hvogel.clientes.enums.StatusEncomenda;
import io.github.hvogel.clientes.model.entity.Encomenda;
import io.github.hvogel.clientes.rest.dto.EncomendaCancelamentoDTO;
import io.github.hvogel.clientes.rest.dto.EncomendaDTO;

public interface EncomendaService {

	Encomenda salvar(EncomendaDTO dto);

	Encomenda atualizar(Integer id, EncomendaDTO dto);

	Encomenda atualizarStatus(Integer id, StatusEncomenda status);

	/**
	 * Cancela a encomenda, cancela/estorna a cobrança (se houver) e cancela a entrega pendente.
	 */
	EncomendaCancelamentoDTO cancelar(Integer id, String motivo);

	void deletar(Encomenda encomenda);

	Optional<Encomenda> obterPorId(Integer id);

	List<Encomenda> obterTodos();

	List<Encomenda> obterPorCliente(Integer clienteId);

	List<Encomenda> obterMinhas(Long usuarioId);
}
