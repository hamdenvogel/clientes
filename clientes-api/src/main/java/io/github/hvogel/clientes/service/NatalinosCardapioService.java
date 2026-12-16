package io.github.hvogel.clientes.service;

import io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO;

public interface NatalinosCardapioService {

	PadariaEnriquecerResultadoDTO enriquecer(int quantidade, boolean atualizarImagens);
}
