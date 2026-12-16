package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.github.hvogel.clientes.enums.StatusProduto;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProdutoDTO {

	private Integer id;

	@NotEmpty(message = "{campo.descricao.obrigatorio}")
	private String descricao;

	private String categoria;

	private String tamanho;

	private String sabor;

	private String codigoReferencia;

	private String detalhes;

	private Integer servePessoas;

	@NotNull(message = "{campo.preco.obrigatorio}")
	private BigDecimal preco;

	private Integer estoque;

	/** true = lançamento / novidade do cardápio. */
	private Boolean lancamento;

	private Boolean favorito;

	private Boolean gourmet;

	private Boolean sobremesaEspecial;

	private StatusProduto status;

	private LocalDateTime dataEstreia;

	private InfoResponseDTO infoResponseDTO;
}
