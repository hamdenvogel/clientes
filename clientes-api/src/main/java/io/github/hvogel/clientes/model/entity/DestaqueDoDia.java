package io.github.hvogel.clientes.model.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "destaque_do_dia", schema = "meusservicos")
public class DestaqueDoDia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "data_destaque", nullable = false)
	@NotNull(message = "Data do destaque é obrigatória.")
	private LocalDate dataDestaque;

	@Column(name = "ordem", nullable = false)
	@NotNull
	@Min(1)
	@Max(3)
	private Integer ordem = 1;

	@Column(name = "titulo", length = 120, nullable = false)
	@NotEmpty(message = "Título é obrigatório.")
	private String titulo;

	@Column(name = "descricao", length = 255)
	private String descricao;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "produto_id", nullable = false)
	@NotNull(message = "Produto é obrigatório.")
	private Produto produto;

	@Column(name = "ativo", nullable = false)
	private Boolean ativo = Boolean.TRUE;
}
