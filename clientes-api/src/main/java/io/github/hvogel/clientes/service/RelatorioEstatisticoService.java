package io.github.hvogel.clientes.service;

import java.time.LocalDate;

import io.github.hvogel.clientes.rest.dto.RelatorioClientesResponseDTO;
import io.github.hvogel.clientes.rest.dto.RelatorioProdutosResponseDTO;

public interface RelatorioEstatisticoService {

	RelatorioClientesResponseDTO clientesCompras(LocalDate inicio, LocalDate fim);

	RelatorioProdutosResponseDTO produtosVendidos(LocalDate inicio, LocalDate fim);
}
