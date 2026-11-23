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
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "prato_do_dia", schema = "meusservicos")
public class PratoDoDia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;

	/** 1=Segunda ... 7=Domingo (ISO-8601). */
	@Column(name = "dia_semana", nullable = false)
	@NotNull(message = "Dia da semana é obrigatório.")
	@Min(value = 1, message = "Dia da semana inválido.")
	@Max(value = 7, message = "Dia da semana inválido.")
	private Integer diaSemana;

	@Column(name = "titulo", length = 120, nullable = false)
	@NotEmpty(message = "Título é obrigatório.")
	private String titulo;

	@Column(name = "descricao", length = 255)
	private String descricao;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "produto_id", nullable = false)
	@NotNull(message = "Produto é obrigatório.")
	private Produto produto;

	@Column(name = "desconto_percentual", nullable = false, precision = 5, scale = 2)
	@NotNull(message = "Desconto é obrigatório.")
	@DecimalMin(value = "0.00", message = "Desconto não pode ser negativo.")
	@DecimalMax(value = "100.00", message = "Desconto não pode passar de 100%.")
	private BigDecimal descontoPercentual = BigDecimal.ZERO;

	@Column(name = "ativo", nullable = false)
	private Boolean ativo = Boolean.TRUE;
}
