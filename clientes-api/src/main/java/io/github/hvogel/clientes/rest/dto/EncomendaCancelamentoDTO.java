package io.github.hvogel.clientes.rest.dto;

/**
 * Resultado do cancelamento de encomenda (com eventual estorno de cobrança).
 */
public class EncomendaCancelamentoDTO {

	private EncomendaDTO encomenda;
	private boolean cobrancaCancelada;
	private boolean pagamentoEstornado;
	private boolean entregaCancelada;
	private String mensagem;
	private InfoResponseDTO infoResponseDTO;

	public EncomendaDTO getEncomenda() {
		return encomenda;
	}

	public void setEncomenda(EncomendaDTO encomenda) {
		this.encomenda = encomenda;
	}

	public boolean isCobrancaCancelada() {
		return cobrancaCancelada;
	}

	public void setCobrancaCancelada(boolean cobrancaCancelada) {
		this.cobrancaCancelada = cobrancaCancelada;
	}

	public boolean isPagamentoEstornado() {
		return pagamentoEstornado;
	}

	public void setPagamentoEstornado(boolean pagamentoEstornado) {
		this.pagamentoEstornado = pagamentoEstornado;
	}

	public boolean isEntregaCancelada() {
		return entregaCancelada;
	}

	public void setEntregaCancelada(boolean entregaCancelada) {
		this.entregaCancelada = entregaCancelada;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	public InfoResponseDTO getInfoResponseDTO() {
		return infoResponseDTO;
	}

	public void setInfoResponseDTO(InfoResponseDTO infoResponseDTO) {
		this.infoResponseDTO = infoResponseDTO;
	}
}
