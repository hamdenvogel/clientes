package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.github.hvogel.clientes.enums.StatusEntrega;
import io.github.hvogel.clientes.enums.TipoEntrega;
import io.github.hvogel.clientes.model.entity.Entrega;

public class EntregaDTO {

	private Integer id;
	private Integer encomendaId;
	private Integer clienteId;
	private String clienteNome;
	private TipoEntrega tipo;
	private StatusEntrega status;
	private BigDecimal frete;
	private String enderecoEntrega;
	private String parceiroNome;
	private String parceiroVeiculo;
	private BigDecimal lojaLat;
	private BigDecimal lojaLng;
	private BigDecimal destinoLat;
	private BigDecimal destinoLng;
	private BigDecimal atualLat;
	private BigDecimal atualLng;
	private BigDecimal progressoRota;
	private Integer etaMinutos;
	private String lojaNome;
	private LocalDateTime criadoEm;
	private LocalDateTime atualizadoEm;
	private LocalDateTime entregueEm;
	private String observacao;
	private InfoResponseDTO infoResponseDTO;

	public EntregaDTO() {
	}

	public EntregaDTO(Entrega entity) {
		this.id = entity.getId();
		this.tipo = entity.getTipo();
		this.status = entity.getStatus();
		this.frete = entity.getFrete();
		this.enderecoEntrega = entity.getEnderecoEntrega();
		this.parceiroNome = entity.getParceiroNome();
		this.parceiroVeiculo = entity.getParceiroVeiculo();
		this.lojaLat = entity.getLojaLat();
		this.lojaLng = entity.getLojaLng();
		this.destinoLat = entity.getDestinoLat();
		this.destinoLng = entity.getDestinoLng();
		this.atualLat = entity.getAtualLat();
		this.atualLng = entity.getAtualLng();
		this.progressoRota = entity.getProgressoRota();
		this.criadoEm = entity.getCriadoEm();
		this.atualizadoEm = entity.getAtualizadoEm();
		this.entregueEm = entity.getEntregueEm();
		this.observacao = entity.getObservacao();
		if (entity.getEncomenda() != null) {
			this.encomendaId = entity.getEncomenda().getId();
		}
		if (entity.getCliente() != null) {
			this.clienteId = entity.getCliente().getId();
			this.clienteNome = entity.getCliente().getNome();
		}
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }
	public Integer getEncomendaId() { return encomendaId; }
	public void setEncomendaId(Integer encomendaId) { this.encomendaId = encomendaId; }
	public Integer getClienteId() { return clienteId; }
	public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }
	public String getClienteNome() { return clienteNome; }
	public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }
	public TipoEntrega getTipo() { return tipo; }
	public void setTipo(TipoEntrega tipo) { this.tipo = tipo; }
	public StatusEntrega getStatus() { return status; }
	public void setStatus(StatusEntrega status) { this.status = status; }
	public BigDecimal getFrete() { return frete; }
	public void setFrete(BigDecimal frete) { this.frete = frete; }
	public String getEnderecoEntrega() { return enderecoEntrega; }
	public void setEnderecoEntrega(String enderecoEntrega) { this.enderecoEntrega = enderecoEntrega; }
	public String getParceiroNome() { return parceiroNome; }
	public void setParceiroNome(String parceiroNome) { this.parceiroNome = parceiroNome; }
	public String getParceiroVeiculo() { return parceiroVeiculo; }
	public void setParceiroVeiculo(String parceiroVeiculo) { this.parceiroVeiculo = parceiroVeiculo; }
	public BigDecimal getLojaLat() { return lojaLat; }
	public void setLojaLat(BigDecimal lojaLat) { this.lojaLat = lojaLat; }
	public BigDecimal getLojaLng() { return lojaLng; }
	public void setLojaLng(BigDecimal lojaLng) { this.lojaLng = lojaLng; }
	public BigDecimal getDestinoLat() { return destinoLat; }
	public void setDestinoLat(BigDecimal destinoLat) { this.destinoLat = destinoLat; }
	public BigDecimal getDestinoLng() { return destinoLng; }
	public void setDestinoLng(BigDecimal destinoLng) { this.destinoLng = destinoLng; }
	public BigDecimal getAtualLat() { return atualLat; }
	public void setAtualLat(BigDecimal atualLat) { this.atualLat = atualLat; }
	public BigDecimal getAtualLng() { return atualLng; }
	public void setAtualLng(BigDecimal atualLng) { this.atualLng = atualLng; }
	public BigDecimal getProgressoRota() { return progressoRota; }
	public void setProgressoRota(BigDecimal progressoRota) { this.progressoRota = progressoRota; }
	public Integer getEtaMinutos() { return etaMinutos; }
	public void setEtaMinutos(Integer etaMinutos) { this.etaMinutos = etaMinutos; }
	public String getLojaNome() { return lojaNome; }
	public void setLojaNome(String lojaNome) { this.lojaNome = lojaNome; }
	public LocalDateTime getCriadoEm() { return criadoEm; }
	public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
	public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
	public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
	public LocalDateTime getEntregueEm() { return entregueEm; }
	public void setEntregueEm(LocalDateTime entregueEm) { this.entregueEm = entregueEm; }
	public String getObservacao() { return observacao; }
	public void setObservacao(String observacao) { this.observacao = observacao; }
	public InfoResponseDTO getInfoResponseDTO() { return infoResponseDTO; }
	public void setInfoResponseDTO(InfoResponseDTO infoResponseDTO) { this.infoResponseDTO = infoResponseDTO; }
}
