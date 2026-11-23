package io.github.hvogel.clientes.service;

import java.util.List;
import java.util.Optional;

import io.github.hvogel.clientes.enums.TipoEntrega;
import io.github.hvogel.clientes.model.entity.Entrega;

public interface EntregaService {

	/**
	 * Define o tipo de entrega, fecha a encomenda e gera a cobrança (itens + frete).
	 */
	Entrega fecharEncomendaComEntrega(Integer encomendaId, TipoEntrega tipo);

	Optional<Entrega> obterPorId(Integer id);

	Optional<Entrega> obterPorEncomenda(Integer encomendaId);

	List<Entrega> obterTodos();

	/** Avança o rastreio iFood (status + posição da moto). */
	Entrega avancarRastreio(Integer entregaId);

	/** Atualiza progresso automaticamente se passou tempo desde a última atualização. */
	Entrega sincronizarRastreio(Integer entregaId);
}
