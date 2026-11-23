package io.github.hvogel.clientes.rest.dto;

public class EncomendaBrindeDTO {

	private Integer id;
	private Integer brindeId;
	private String brindeNome;
	private Integer quantidade;

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }
	public Integer getBrindeId() { return brindeId; }
	public void setBrindeId(Integer brindeId) { this.brindeId = brindeId; }
	public String getBrindeNome() { return brindeNome; }
	public void setBrindeNome(String brindeNome) { this.brindeNome = brindeNome; }
	public Integer getQuantidade() { return quantidade; }
	public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
}
