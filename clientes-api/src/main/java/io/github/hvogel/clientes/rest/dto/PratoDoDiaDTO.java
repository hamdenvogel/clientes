package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import io.github.hvogel.clientes.enums.StatusProduto;
import io.github.hvogel.clientes.model.entity.PratoDoDia;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.util.ProdutoDisponibilidade;

public class PratoDoDiaDTO {

	private Integer id;
	private Integer diaSemana;
	private String diaSemanaLabel;
	private String titulo;
	private String descricao;
	private Integer produtoId;
	private String produtoDescricao;
	private String produtoCategoria;
	private BigDecimal precoOriginal;
	private BigDecimal descontoPercentual;
	private BigDecimal precoComDesconto;
	private Boolean ativo;
	private StatusProduto produtoStatus;
	private String produtoStatusLabel;
	private LocalDateTime produtoDataEstreia;
	private String produtoMensagemEstreia;
	/** true quando o produto vinculado não pode ser ofertado — dia fica vago. */
	private Boolean vagaDisponivel;
	private String mensagemVaga;
	private InfoResponseDTO infoResponseDTO;

	public PratoDoDiaDTO() {
	}

	public PratoDoDiaDTO(PratoDoDia entity) {
		this.id = entity.getId();
		this.diaSemana = entity.getDiaSemana();
		this.diaSemanaLabel = labelDiaSemana(entity.getDiaSemana());
		this.titulo = entity.getTitulo();
		this.descricao = entity.getDescricao();
		this.descontoPercentual = entity.getDescontoPercentual();
		this.ativo = entity.getAtivo();
		Produto produto = entity.getProduto();
		if (produto != null) {
			this.produtoId = produto.getId();
			this.produtoDescricao = produto.getDescricao();
			this.produtoCategoria = produto.getCategoria();
			this.precoOriginal = produto.getPreco();
			this.precoComDesconto = calcularPrecoComDesconto(produto.getPreco(), entity.getDescontoPercentual());
			this.produtoStatus = ProdutoDisponibilidade.statusOf(produto);
			this.produtoStatusLabel = ProdutoDisponibilidade.labelStatus(this.produtoStatus);
			this.produtoDataEstreia = produto.getDataEstreia();
			this.produtoMensagemEstreia = ProdutoDisponibilidade.mensagemEstreia(produto);
			boolean ofertaOk = ProdutoDisponibilidade.disponivelParaOferta(produto);
			this.vagaDisponivel = !ofertaOk;
			this.mensagemVaga = ofertaOk ? null : ProdutoDisponibilidade.mensagemVagaPratoDoDia(produto);
		} else {
			this.vagaDisponivel = Boolean.TRUE;
			this.mensagemVaga = "Dia disponível para o prato do dia.";
		}
	}

	public static String labelDiaSemana(Integer dia) {
		if (dia == null) {
			return "";
		}
		switch (dia) {
		case 1:
			return "Segunda-feira";
		case 2:
			return "Terça-feira";
		case 3:
			return "Quarta-feira";
		case 4:
			return "Quinta-feira";
		case 5:
			return "Sexta-feira";
		case 6:
			return "Sábado";
		case 7:
			return "Domingo";
		default:
			return "Dia " + dia;
		}
	}

	public static BigDecimal calcularPrecoComDesconto(BigDecimal preco, BigDecimal desconto) {
		if (preco == null) {
			return null;
		}
		BigDecimal perc = desconto == null ? BigDecimal.ZERO : desconto;
		BigDecimal fator = BigDecimal.ONE.subtract(perc.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
		return preco.multiply(fator).setScale(2, RoundingMode.HALF_UP);
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getDiaSemana() {
		return diaSemana;
	}

	public void setDiaSemana(Integer diaSemana) {
		this.diaSemana = diaSemana;
	}

	public String getDiaSemanaLabel() {
		return diaSemanaLabel;
	}

	public void setDiaSemanaLabel(String diaSemanaLabel) {
		this.diaSemanaLabel = diaSemanaLabel;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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

	public String getProdutoCategoria() {
		return produtoCategoria;
	}

	public void setProdutoCategoria(String produtoCategoria) {
		this.produtoCategoria = produtoCategoria;
	}

	public BigDecimal getPrecoOriginal() {
		return precoOriginal;
	}

	public void setPrecoOriginal(BigDecimal precoOriginal) {
		this.precoOriginal = precoOriginal;
	}

	public BigDecimal getDescontoPercentual() {
		return descontoPercentual;
	}

	public void setDescontoPercentual(BigDecimal descontoPercentual) {
		this.descontoPercentual = descontoPercentual;
	}

	public BigDecimal getPrecoComDesconto() {
		return precoComDesconto;
	}

	public void setPrecoComDesconto(BigDecimal precoComDesconto) {
		this.precoComDesconto = precoComDesconto;
	}

	public Boolean getAtivo() {
		return ativo;
	}

	public void setAtivo(Boolean ativo) {
		this.ativo = ativo;
	}

	public StatusProduto getProdutoStatus() {
		return produtoStatus;
	}

	public void setProdutoStatus(StatusProduto produtoStatus) {
		this.produtoStatus = produtoStatus;
	}

	public String getProdutoStatusLabel() {
		return produtoStatusLabel;
	}

	public void setProdutoStatusLabel(String produtoStatusLabel) {
		this.produtoStatusLabel = produtoStatusLabel;
	}

	public LocalDateTime getProdutoDataEstreia() {
		return produtoDataEstreia;
	}

	public void setProdutoDataEstreia(LocalDateTime produtoDataEstreia) {
		this.produtoDataEstreia = produtoDataEstreia;
	}

	public String getProdutoMensagemEstreia() {
		return produtoMensagemEstreia;
	}

	public void setProdutoMensagemEstreia(String produtoMensagemEstreia) {
		this.produtoMensagemEstreia = produtoMensagemEstreia;
	}

	public Boolean getVagaDisponivel() {
		return vagaDisponivel;
	}

	public void setVagaDisponivel(Boolean vagaDisponivel) {
		this.vagaDisponivel = vagaDisponivel;
	}

	public String getMensagemVaga() {
		return mensagemVaga;
	}

	public void setMensagemVaga(String mensagemVaga) {
		this.mensagemVaga = mensagemVaga;
	}

	public InfoResponseDTO getInfoResponseDTO() {
		return infoResponseDTO;
	}

	public void setInfoResponseDTO(InfoResponseDTO infoResponseDTO) {
		this.infoResponseDTO = infoResponseDTO;
	}
}
