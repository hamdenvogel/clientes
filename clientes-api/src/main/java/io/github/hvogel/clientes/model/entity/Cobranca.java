package io.github.hvogel.clientes.model.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import io.github.hvogel.clientes.enums.MeioPagamento;
import io.github.hvogel.clientes.enums.StatusCobranca;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "cobranca", schema = "meusservicos")
public class Cobranca {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "encomenda_id", nullable = false, unique = true)
	@NotNull
	private Encomenda encomenda;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "cliente_id", nullable = false)
	@NotNull
	private Cliente cliente;

	@Column(name = "valor", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal valor;

	@Column(name = "valor_itens", precision = 12, scale = 2)
	private BigDecimal valorItens;

	@Column(name = "valor_frete", precision = 12, scale = 2)
	private BigDecimal valorFrete = BigDecimal.ZERO;

	@Column(name = "vencimento", nullable = false)
	@NotNull
	private LocalDate vencimento;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", length = 20, nullable = false)
	private StatusCobranca status = StatusCobranca.PENDENTE;

	@Column(name = "linha_digitavel", length = 60)
	private String linhaDigitavel;

	@Column(name = "codigo_barras", length = 50)
	private String codigoBarras;

	@Column(name = "pix_payload", length = 512)
	private String pixPayload;

	@Column(name = "pix_tx_id", length = 40)
	private String pixTxId;

	@Enumerated(EnumType.STRING)
	@Column(name = "meio_pagamento", length = 20)
	private MeioPagamento meioPagamento;

	@Column(name = "pago_em")
	private LocalDateTime pagoEm;

	@Column(name = "criado_em", nullable = false)
	private LocalDateTime criadoEm;

	@Column(name = "observacao", length = 255)
	private String observacao;

	@PrePersist
	public void prePersist() {
		if (criadoEm == null) {
			criadoEm = LocalDateTime.now();
		}
		if (status == null) {
			status = StatusCobranca.PENDENTE;
		}
	}
}
