package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import io.github.hvogel.clientes.enums.MeioPagamento;
import io.github.hvogel.clientes.enums.StatusCobranca;
import io.github.hvogel.clientes.model.entity.Cobranca;

public class CobrancaDTO {

	private Integer id;
	private Integer encomendaId;
	private Integer clienteId;
	private String clienteNome;
	private String clienteCpf;
	private BigDecimal valor;
	private BigDecimal valorItens;
	private BigDecimal valorFrete;
	private LocalDate vencimento;
	private StatusCobranca status;
	private String linhaDigitavel;
	private String codigoBarras;
	private String pixPayload;
	private String pixTxId;
	private MeioPagamento meioPagamento;
	private LocalDateTime pagoEm;
	private LocalDateTime criadoEm;
	private String observacao;
	private InfoResponseDTO infoResponseDTO;

	public CobrancaDTO() {
	}

	public CobrancaDTO(Cobranca entity) {
		this.id = entity.getId();
		this.valor = entity.getValor();
		this.valorItens = entity.getValorItens() != null ? entity.getValorItens() : entity.getValor();
		this.valorFrete = entity.getValorFrete() != null ? entity.getValorFrete() : java.math.BigDecimal.ZERO;
		this.vencimento = entity.getVencimento();
		this.status = entity.getStatus();
		this.linhaDigitavel = entity.getLinhaDigitavel();
		this.codigoBarras = entity.getCodigoBarras();
		this.pixPayload = entity.getPixPayload();
		this.pixTxId = entity.getPixTxId();
		this.meioPagamento = entity.getMeioPagamento();
		this.pagoEm = entity.getPagoEm();
		this.criadoEm = entity.getCriadoEm();
		this.observacao = entity.getObservacao();
		if (entity.getEncomenda() != null) {
			this.encomendaId = entity.getEncomenda().getId();
		}
		if (entity.getCliente() != null) {
			this.clienteId = entity.getCliente().getId();
			this.clienteNome = entity.getCliente().getNome();
			this.clienteCpf = entity.getCliente().getCpf();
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
	public String getClienteCpf() { return clienteCpf; }
	public void setClienteCpf(String clienteCpf) { this.clienteCpf = clienteCpf; }
	public BigDecimal getValor() { return valor; }
	public void setValor(BigDecimal valor) { this.valor = valor; }
	public BigDecimal getValorItens() { return valorItens; }
	public void setValorItens(BigDecimal valorItens) { this.valorItens = valorItens; }
	public BigDecimal getValorFrete() { return valorFrete; }
	public void setValorFrete(BigDecimal valorFrete) { this.valorFrete = valorFrete; }
	public LocalDate getVencimento() { return vencimento; }
	public void setVencimento(LocalDate vencimento) { this.vencimento = vencimento; }
	public StatusCobranca getStatus() { return status; }
	public void setStatus(StatusCobranca status) { this.status = status; }
	public String getLinhaDigitavel() { return linhaDigitavel; }
	public void setLinhaDigitavel(String linhaDigitavel) { this.linhaDigitavel = linhaDigitavel; }
	public String getCodigoBarras() { return codigoBarras; }
	public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }
	public String getPixPayload() { return pixPayload; }
	public void setPixPayload(String pixPayload) { this.pixPayload = pixPayload; }
	public String getPixTxId() { return pixTxId; }
	public void setPixTxId(String pixTxId) { this.pixTxId = pixTxId; }
	public MeioPagamento getMeioPagamento() { return meioPagamento; }
	public void setMeioPagamento(MeioPagamento meioPagamento) { this.meioPagamento = meioPagamento; }
	public LocalDateTime getPagoEm() { return pagoEm; }
	public void setPagoEm(LocalDateTime pagoEm) { this.pagoEm = pagoEm; }
	public LocalDateTime getCriadoEm() { return criadoEm; }
	public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
	public String getObservacao() { return observacao; }
	public void setObservacao(String observacao) { this.observacao = observacao; }
	public InfoResponseDTO getInfoResponseDTO() { return infoResponseDTO; }
	public void setInfoResponseDTO(InfoResponseDTO infoResponseDTO) { this.infoResponseDTO = infoResponseDTO; }
}
