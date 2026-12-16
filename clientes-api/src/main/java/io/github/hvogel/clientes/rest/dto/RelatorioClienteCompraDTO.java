package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RelatorioClienteCompraDTO {

	private Integer clienteId;
	private String clienteNome;
	private String clienteCpf;
	private Long qtdPedidos;
	private BigDecimal totalGasto;
	private LocalDateTime primeiraCompra;
	private LocalDateTime ultimaCompra;

	public RelatorioClienteCompraDTO() {
	}

	public RelatorioClienteCompraDTO(Integer clienteId, String clienteNome, String clienteCpf,
			Long qtdPedidos, BigDecimal totalGasto, LocalDateTime primeiraCompra, LocalDateTime ultimaCompra) {
		this.clienteId = clienteId;
		this.clienteNome = clienteNome;
		this.clienteCpf = clienteCpf;
		this.qtdPedidos = qtdPedidos;
		this.totalGasto = totalGasto != null ? totalGasto : BigDecimal.ZERO;
		this.primeiraCompra = primeiraCompra;
		this.ultimaCompra = ultimaCompra;
	}

	public Integer getClienteId() {
		return clienteId;
	}

	public void setClienteId(Integer clienteId) {
		this.clienteId = clienteId;
	}

	public String getClienteNome() {
		return clienteNome;
	}

	public void setClienteNome(String clienteNome) {
		this.clienteNome = clienteNome;
	}

	public String getClienteCpf() {
		return clienteCpf;
	}

	public void setClienteCpf(String clienteCpf) {
		this.clienteCpf = clienteCpf;
	}

	public Long getQtdPedidos() {
		return qtdPedidos;
	}

	public void setQtdPedidos(Long qtdPedidos) {
		this.qtdPedidos = qtdPedidos;
	}

	public BigDecimal getTotalGasto() {
		return totalGasto;
	}

	public void setTotalGasto(BigDecimal totalGasto) {
		this.totalGasto = totalGasto;
	}

	public LocalDateTime getPrimeiraCompra() {
		return primeiraCompra;
	}

	public void setPrimeiraCompra(LocalDateTime primeiraCompra) {
		this.primeiraCompra = primeiraCompra;
	}

	public LocalDateTime getUltimaCompra() {
		return ultimaCompra;
	}

	public void setUltimaCompra(LocalDateTime ultimaCompra) {
		this.ultimaCompra = ultimaCompra;
	}
}
