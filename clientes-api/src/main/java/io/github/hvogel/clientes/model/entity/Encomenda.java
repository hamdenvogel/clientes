package io.github.hvogel.clientes.model.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import io.github.hvogel.clientes.enums.StatusEncomenda;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "encomenda", schema = "meusservicos")
public class Encomenda {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "cliente_id", nullable = false)
	@NotNull(message = "Cliente é obrigatório.")
	private Cliente cliente;

	@Column(name = "data_encomenda", nullable = false)
	private LocalDateTime dataEncomenda;

	@Column(name = "data_retirada")
	private LocalDateTime dataRetirada;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", length = 20, nullable = false)
	private StatusEncomenda status = StatusEncomenda.ABERTA;

	@Column(name = "observacao", length = 500)
	private String observacao;

	@Column(name = "total", nullable = false, precision = 12, scale = 2)
	private BigDecimal total = BigDecimal.ZERO;

	/** Desconto opcional sobre o carrinho (após descontos por item). */
	@Column(name = "desconto_valor", nullable = false, precision = 12, scale = 2)
	private BigDecimal descontoValor = BigDecimal.ZERO;

	/** VALOR (R$) ou PERCENTUAL (%). */
	@Column(name = "desconto_tipo", length = 12, nullable = false)
	private String descontoTipo = "VALOR";

	@OneToMany(mappedBy = "encomenda", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	private List<ItemEncomenda> itens = new ArrayList<>();

	@OneToMany(mappedBy = "encomenda", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	private List<EncomendaBrinde> brindes = new ArrayList<>();

	@PrePersist
	public void prePersist() {
		if (dataEncomenda == null) {
			dataEncomenda = LocalDateTime.now();
		}
		if (status == null) {
			status = StatusEncomenda.ABERTA;
		}
		if (total == null) {
			total = BigDecimal.ZERO;
		}
		if (descontoValor == null) {
			descontoValor = BigDecimal.ZERO;
		}
		if (descontoTipo == null || descontoTipo.trim().isEmpty()) {
			descontoTipo = "VALOR";
		}
	}
}
