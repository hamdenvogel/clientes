package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;

public class ItemEncomendaDTO {
	private Integer id;
	private Integer produtoId;
	private String produtoDescricao;
	private Integer quantidade;
	private BigDecimal precoUnitario;
	private BigDecimal descontoValor;
	private String descontoTipo;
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
	public BigDecimal getDescontoValor() { return descontoValor; }
	public void setDescontoValor(BigDecimal descontoValor) { this.descontoValor = descontoValor; }
	public String getDescontoTipo() { return descontoTipo; }
	public void setDescontoTipo(String descontoTipo) { this.descontoTipo = descontoTipo; }
	public BigDecimal getSubtotal() { return subtotal; }
	public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
