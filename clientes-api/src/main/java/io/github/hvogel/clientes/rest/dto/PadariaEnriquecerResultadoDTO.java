package io.github.hvogel.clientes.rest.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PadariaEnriquecerResultadoDTO {

	private int solicitados;
	private int inseridos;
	private int restantesNoCatalogo;
	@Builder.Default
	private List<String> descricoes = new ArrayList<>();
	private String mensagem;
}
