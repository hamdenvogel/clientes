package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;

public class ItemEncomendaDTO {
	private Integer id;
	private Integer produtoId;
	private String produtoDescricao;
	private Integer quantidade;
	private BigDecimal precoUnitario;
	private BigDecimal subtotal;

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }
	public Integer getProdutoId() { return produtoId; }
	public void setProdutoId(Integer produtoId) { this.produtoId = produtoId; }
	public String getProdutoDescricao() { return produtoDescricao; }
	public void setProdutoDescricao(String produtoDescricao) { this.produtoDescricao = produtoDescricao; }
	public Integer getQuantidade() { return quantidade; }
	public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
	public BigDecimal getPrecoUnitario() { return precoUnitario; }
	public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }
	public BigDecimal getSubtotal() { return subtotal; }
	public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
