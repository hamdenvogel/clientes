package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;

public class RelatorioSerieTemporalDTO {

	private String periodo;
	private Long pedidos;
	private BigDecimal faturamento;

	public RelatorioSerieTemporalDTO() {
	}

	public RelatorioSerieTemporalDTO(String periodo, Long pedidos, BigDecimal faturamento) {
		this.periodo = periodo;
		this.pedidos = pedidos != null ? pedidos : 0L;
		this.faturamento = faturamento != null ? faturamento : BigDecimal.ZERO;
	}

	public String getPeriodo() {
		return periodo;
	}

	public void setPeriodo(String periodo) {
		this.periodo = periodo;
	}

	public Long getPedidos() {
		return pedidos;
	}

	public void setPedidos(Long pedidos) {
		this.pedidos = pedidos;
	}

	public BigDecimal getFaturamento() {
		return faturamento;
	}

	public void setFaturamento(BigDecimal faturamento) {
		this.faturamento = faturamento;
	}
}
