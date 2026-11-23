package io.github.hvogel.clientes.model.entity;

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
@Table(name = "encomenda_brinde", schema = "meusservicos")
public class EncomendaBrinde {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@JsonIgnore
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "encomenda_id", nullable = false)
	private Encomenda encomenda;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "brinde_id", nullable = false)
	@NotNull
	private Brinde brinde;

	@Column(name = "quantidade", nullable = false)
	@NotNull
	@Min(1)
	private Integer quantidade;
}
