package io.github.hvogel.clientes.model.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import io.github.hvogel.clientes.enums.StatusProduto;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "produto", schema = "meusservicos")
public class Produto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;

	@Column(name = "descricao", length = 255)
	@NotEmpty(message = "{campo.descricao.obrigatorio}")
	private String descricao;

	@Column(name = "categoria", length = 50)
	private String categoria;

	@Column(name = "tamanho", length = 10)
	private String tamanho;

	@Column(name = "sabor", length = 100)
	private String sabor;

	/** Código do flyer / referência interna (ex.: 635). */
	@Column(name = "codigo_referencia", length = 20)
	private String codigoReferencia;

	/** Ingredientes, opções ou composição do kit. */
	@Column(name = "detalhes", length = 1000)
	private String detalhes;

	/** Pessoas aproximadas (kits natalinos); null nos demais. */
	@Column(name = "serve_pessoas")
	private Integer servePessoas;

	@Column(name = "preco_unitario")
	@NotNull(message = "{campo.preco.obrigatorio}")
	private BigDecimal preco;

	@Column(name = "estoque")
	private Integer estoque;

	/** Marca produtos novos do cardápio (lançamentos). */
	@Column(name = "lancamento", nullable = false)
	private Boolean lancamento = Boolean.FALSE;

	/** Campeão da casa / favorito da padaria. */
	@Column(name = "favorito", nullable = false)
	private Boolean favorito = Boolean.FALSE;

	/** Linha premium / gourmet. */
	@Column(name = "gourmet", nullable = false)
	private Boolean gourmet = Boolean.FALSE;

	/** Sobremesa especial (vitrine). */
	@Column(name = "sobremesa_especial", nullable = false)
	private Boolean sobremesaEspecial = Boolean.FALSE;

	/** Disponibilidade no cardápio / prato do dia. */
	@Enumerated(EnumType.STRING)
	@Column(name = "status", length = 20, nullable = false)
	private StatusProduto status = StatusProduto.DISPONIVEL;

	/** Data/hora em que o produto estreia (quando status = ESTREIA). */
	@Column(name = "data_estreia")
	private LocalDateTime dataEstreia;
}
