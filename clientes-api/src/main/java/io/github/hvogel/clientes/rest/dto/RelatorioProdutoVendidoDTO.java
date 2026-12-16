package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;

public class RelatorioProdutoVendidoDTO {

	private Integer produtoId;
	private String produtoDescricao;
	private String categoria;
	private Long unidadesVendidas;
	private BigDecimal faturamentoBruto;
	private Long qtdPedidos;

	public RelatorioProdutoVendidoDTO() {
	}

	public RelatorioProdutoVendidoDTO(Integer produtoId, String produtoDescricao, String categoria,
			Long unidadesVendidas, BigDecimal faturamentoBruto, Long qtdPedidos) {
		this.produtoId = produtoId;
		this.produtoDescricao = produtoDescricao;
		this.categoria = categoria;
		this.unidadesVendidas = unidadesVendidas;
		this.faturamentoBruto = faturamentoBruto != null ? faturamentoBruto : BigDecimal.ZERO;
		this.qtdPedidos = qtdPedidos;
	}

	public Integer getProdutoId() {
		return produtoId;
	}

	public void setProdutoId(Integer produtoId) {
		this.produtoId = produtoId;
	}

	public String getProdutoDescricao() {
		return produtoDescricao;
	}

	public void setProdutoDescricao(String produtoDescricao) {
		this.produtoDescricao = produtoDescricao;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public Long getUnidadesVendidas() {
		return unidadesVendidas;
	}

	public void setUnidadesVendidas(Long unidadesVendidas) {
		this.unidadesVendidas = unidadesVendidas;
	}

	public BigDecimal getFaturamentoBruto() {
		return faturamentoBruto;
	}

	public void setFaturamentoBruto(BigDecimal faturamentoBruto) {
		this.faturamentoBruto = faturamentoBruto;
	}

	public Long getQtdPedidos() {
		return qtdPedidos;
	}

	public void setQtdPedidos(Long qtdPedidos) {
		this.qtdPedidos = qtdPedidos;
	}
}
