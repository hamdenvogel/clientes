package io.github.hvogel.clientes.service;

import io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO;

public interface PadariaCardapioService {

	/**
	 * Insere até {@code quantidade} produtos do catálogo que ainda não existem
	 * (por descrição). Preferencialmente lançamentos.
	 *
	 * @param atualizarImagens se true, também regrava as fotos seed dos lançamentos já cadastrados
	 */
	PadariaEnriquecerResultadoDTO enriquecer(int quantidade, boolean atualizarImagens);
}
