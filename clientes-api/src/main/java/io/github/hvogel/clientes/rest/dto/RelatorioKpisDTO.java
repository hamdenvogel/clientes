package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;

public class RelatorioKpisDTO {

	private Long clientesUnicos;
	private Long pedidos;
	private BigDecimal faturamento;
	private BigDecimal ticketMedio;
	private Long produtosDistintos;
	private Long unidadesVendidas;

	public RelatorioKpisDTO() {
	}

	public Long getClientesUnicos() {
		return clientesUnicos;
	}

	public void setClientesUnicos(Long clientesUnicos) {
		this.clientesUnicos = clientesUnicos;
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

	public BigDecimal getTicketMedio() {
		return ticketMedio;
	}

	public void setTicketMedio(BigDecimal ticketMedio) {
		this.ticketMedio = ticketMedio;
	}

	public Long getProdutosDistintos() {
		return produtosDistintos;
	}

	public void setProdutosDistintos(Long produtosDistintos) {
		this.produtosDistintos = produtosDistintos;
	}

	public Long getUnidadesVendidas() {
		return unidadesVendidas;
	}

	public void setUnidadesVendidas(Long unidadesVendidas) {
		this.unidadesVendidas = unidadesVendidas;
	}
}
