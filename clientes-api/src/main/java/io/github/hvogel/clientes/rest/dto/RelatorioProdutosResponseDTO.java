package io.github.hvogel.clientes.rest.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RelatorioProdutosResponseDTO {

	private LocalDate inicio;
	private LocalDate fim;
	private RelatorioKpisDTO kpis = new RelatorioKpisDTO();
	private List<RelatorioSerieTemporalDTO> serieTemporal = new ArrayList<>();
	private List<RelatorioProdutoVendidoDTO> itens = new ArrayList<>();

	public LocalDate getInicio() {
		return inicio;
	}

	public void setInicio(LocalDate inicio) {
		this.inicio = inicio;
	}

	public LocalDate getFim() {
		return fim;
	}

	public void setFim(LocalDate fim) {
		this.fim = fim;
	}

	public RelatorioKpisDTO getKpis() {
		return kpis;
	}

	public void setKpis(RelatorioKpisDTO kpis) {
		this.kpis = kpis;
	}

	public List<RelatorioSerieTemporalDTO> getSerieTemporal() {
		return serieTemporal;
	}

	public void setSerieTemporal(List<RelatorioSerieTemporalDTO> serieTemporal) {
		this.serieTemporal = serieTemporal;
	}

	public List<RelatorioProdutoVendidoDTO> getItens() {
		return itens;
	}

	public void setItens(List<RelatorioProdutoVendidoDTO> itens) {
		this.itens = itens;
	}
}
