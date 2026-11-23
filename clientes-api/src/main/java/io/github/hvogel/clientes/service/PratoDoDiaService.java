package io.github.hvogel.clientes.service;

import java.util.List;
import java.util.Optional;

import io.github.hvogel.clientes.model.entity.PratoDoDia;

public interface PratoDoDiaService {

	PratoDoDia salvar(PratoDoDia pratoDoDia);

	PratoDoDia atualizar(PratoDoDia pratoDoDia);

	/**
	 * @param sincronizarTextosComProduto quando true (troca de produto), regenera título/descrição.
	 */
	PratoDoDia atualizar(PratoDoDia pratoDoDia, boolean sincronizarTextosComProduto);

	void deletar(PratoDoDia pratoDoDia);

	Optional<PratoDoDia> obterPorId(Integer id);

	List<PratoDoDia> obterTodos();

	Optional<PratoDoDia> obterDeHoje();

	void validar(PratoDoDia pratoDoDia);
}
