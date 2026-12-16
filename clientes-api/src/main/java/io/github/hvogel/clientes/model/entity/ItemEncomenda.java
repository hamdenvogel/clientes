package io.github.hvogel.clientes.model.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(of = "id")
@ToString(exclude = "encomenda")
@Entity
@Table(name = "item_encomenda", schema = "meusservicos")
public class ItemEncomenda {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@JsonIgnore
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "encomenda_id", nullable = false)
	private Encomenda encomenda;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "produto_id", nullable = false)
	@NotNull
	private Produto produto;

	@Column(name = "quantidade", nullable = false)
	@NotNull
	@Min(1)
	private Integer quantidade;

	@Column(name = "preco_unitario", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal precoUnitario;

	/** Desconto opcional deste item. */
	@Column(name = "desconto_valor", nullable = false, precision = 12, scale = 2)
	private BigDecimal descontoValor = BigDecimal.ZERO;

	/** VALOR (R$) ou PERCENTUAL (%). */
	@Column(name = "desconto_tipo", length = 12, nullable = false)
	private String descontoTipo = "VALOR";
}
