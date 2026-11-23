package io.github.hvogel.clientes.rest.dto;

import io.github.hvogel.clientes.enums.TipoEntrega;
import jakarta.validation.constraints.NotNull;

public class FecharEncomendaEntregaDTO {

	@NotNull(message = "Encomenda é obrigatória.")
	private Integer encomendaId;

	@NotNull(message = "Tipo de entrega é obrigatório.")
	private TipoEntrega tipoEntrega;

	public Integer getEncomendaId() {
		return encomendaId;
	}

	public void setEncomendaId(Integer encomendaId) {
		this.encomendaId = encomendaId;
	}

	public TipoEntrega getTipoEntrega() {
		return tipoEntrega;
	}

	public void setTipoEntrega(TipoEntrega tipoEntrega) {
		this.tipoEntrega = tipoEntrega;
	}
}
