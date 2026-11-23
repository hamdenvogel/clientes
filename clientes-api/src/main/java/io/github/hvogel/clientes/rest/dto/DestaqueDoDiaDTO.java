package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.github.hvogel.clientes.model.entity.DestaqueDoDia;
import io.github.hvogel.clientes.model.entity.Produto;

public class DestaqueDoDiaDTO {

	private Integer id;
	private LocalDate dataDestaque;
	private Integer ordem;
	private String titulo;
	private String descricao;
	private Integer produtoId;
	private String produtoDescricao;
	private String produtoCategoria;
	private BigDecimal produtoPreco;
	private Boolean ativo;
	private InfoResponseDTO infoResponseDTO;

	public DestaqueDoDiaDTO() {
	}

	public DestaqueDoDiaDTO(DestaqueDoDia entity) {
		this.id = entity.getId();
		this.dataDestaque = entity.getDataDestaque();
		this.ordem = entity.getOrdem();
		this.titulo = entity.getTitulo();
		this.descricao = entity.getDescricao();
		this.ativo = entity.getAtivo();
		Produto produto = entity.getProduto();
		if (produto != null) {
			this.produtoId = produto.getId();
			this.produtoDescricao = produto.getDescricao();
			this.produtoCategoria = produto.getCategoria();
			this.produtoPreco = produto.getPreco();
		}
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }
	public LocalDate getDataDestaque() { return dataDestaque; }
	public void setDataDestaque(LocalDate dataDestaque) { this.dataDestaque = dataDestaque; }
	public Integer getOrdem() { return ordem; }
	public void setOrdem(Integer ordem) { this.ordem = ordem; }
	public String getTitulo() { return titulo; }
	public void setTitulo(String titulo) { this.titulo = titulo; }
	public String getDescricao() { return descricao; }
	public void setDescricao(String descricao) { this.descricao = descricao; }
	public Integer getProdutoId() { return produtoId; }
	public void setProdutoId(Integer produtoId) { this.produtoId = produtoId; }
	public String getProdutoDescricao() { return produtoDescricao; }
	public void setProdutoDescricao(String produtoDescricao) { this.produtoDescricao = produtoDescricao; }
	public String getProdutoCategoria() { return produtoCategoria; }
	public void setProdutoCategoria(String produtoCategoria) { this.produtoCategoria = produtoCategoria; }
	public BigDecimal getProdutoPreco() { return produtoPreco; }
	public void setProdutoPreco(BigDecimal produtoPreco) { this.produtoPreco = produtoPreco; }
	public Boolean getAtivo() { return ativo; }
	public void setAtivo(Boolean ativo) { this.ativo = ativo; }
	public InfoResponseDTO getInfoResponseDTO() { return infoResponseDTO; }
	public void setInfoResponseDTO(InfoResponseDTO infoResponseDTO) { this.infoResponseDTO = infoResponseDTO; }
}
