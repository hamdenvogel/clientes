package io.github.hvogel.clientes.enums;

/**
 * Ciclo de disponibilidade do produto no cardápio / prato do dia.
 */
public enum StatusProduto {
	/** À venda normalmente. */
	DISPONIVEL,
	/** Em falta / esgotado no momento. */
	ESGOTADO,
	/** Temporariamente indisponível. */
	INDISPONIVEL,
	/** Não trabalhamos mais com o produto. */
	DESCONTINUADO,
	/** Pré-lançamento — usa data/hora de estreia. */
	ESTREIA
}
