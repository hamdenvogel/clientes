package io.github.hvogel.clientes.rest.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import io.github.hvogel.clientes.enums.StatusEncomenda;
import io.github.hvogel.clientes.model.entity.Encomenda;
import io.github.hvogel.clientes.model.entity.EncomendaBrinde;
import io.github.hvogel.clientes.model.entity.ItemEncomenda;

public class EncomendaDTO {

	private Integer id;
	private Integer clienteId;
	private String clienteNome;
	private String clienteCpf;
	private LocalDateTime dataEncomenda;
	private LocalDateTime dataRetirada;
	private StatusEncomenda status;
	private String observacao;
	private BigDecimal total;
	private List<ItemEncomendaDTO> itens = new ArrayList<>();
	private List<EncomendaBrindeDTO> brindes = new ArrayList<>();
	private InfoResponseDTO infoResponseDTO;

	public EncomendaDTO() {
	}

	public EncomendaDTO(Encomenda entity) {
		this.id = entity.getId();
		this.dataEncomenda = entity.getDataEncomenda();
		this.dataRetirada = entity.getDataRetirada();
		this.status = entity.getStatus();
		this.observacao = entity.getObservacao();
		this.total = entity.getTotal();
		if (entity.getCliente() != null) {
			this.clienteId = entity.getCliente().getId();
			this.clienteNome = entity.getCliente().getNome();
			this.clienteCpf = entity.getCliente().getCpf();
		}
		if (entity.getItens() != null) {
			for (ItemEncomenda item : entity.getItens()) {
				ItemEncomendaDTO dto = new ItemEncomendaDTO();
				dto.setId(item.getId());
				dto.setQuantidade(item.getQuantidade());
				dto.setPrecoUnitario(item.getPrecoUnitario());
				if (item.getProduto() != null) {
					dto.setProdutoId(item.getProduto().getId());
					dto.setProdutoDescricao(item.getProduto().getDescricao());
				}
				if (item.getPrecoUnitario() != null && item.getQuantidade() != null) {
					dto.setSubtotal(item.getPrecoUnitario()
							.multiply(BigDecimal.valueOf(item.getQuantidade()))
							.setScale(2, RoundingMode.HALF_UP));
				}
				this.itens.add(dto);
			}
		}
		if (entity.getBrindes() != null) {
			for (EncomendaBrinde item : entity.getBrindes()) {
				EncomendaBrindeDTO dto = new EncomendaBrindeDTO();
				dto.setId(item.getId());
				dto.setQuantidade(item.getQuantidade());
				if (item.getBrinde() != null) {
					dto.setBrindeId(item.getBrinde().getId());
					dto.setBrindeNome(item.getBrinde().getNome());
				}
				this.brindes.add(dto);
			}
		}
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }
	public Integer getClienteId() { return clienteId; }
	public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }
	public String getClienteNome() { return clienteNome; }
	public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }
	public String getClienteCpf() { return clienteCpf; }
	public void setClienteCpf(String clienteCpf) { this.clienteCpf = clienteCpf; }
	public LocalDateTime getDataEncomenda() { return dataEncomenda; }
	public void setDataEncomenda(LocalDateTime dataEncomenda) { this.dataEncomenda = dataEncomenda; }
	public LocalDateTime getDataRetirada() { return dataRetirada; }
	public void setDataRetirada(LocalDateTime dataRetirada) { this.dataRetirada = dataRetirada; }
	public StatusEncomenda getStatus() { return status; }
	public void setStatus(StatusEncomenda status) { this.status = status; }
	public String getObservacao() { return observacao; }
	public void setObservacao(String observacao) { this.observacao = observacao; }
	public BigDecimal getTotal() { return total; }
	public void setTotal(BigDecimal total) { this.total = total; }
	public List<ItemEncomendaDTO> getItens() { return itens; }
	public void setItens(List<ItemEncomendaDTO> itens) { this.itens = itens; }
	public List<EncomendaBrindeDTO> getBrindes() { return brindes; }
	public void setBrindes(List<EncomendaBrindeDTO> brindes) { this.brindes = brindes; }
	public InfoResponseDTO getInfoResponseDTO() { return infoResponseDTO; }
	public void setInfoResponseDTO(InfoResponseDTO infoResponseDTO) { this.infoResponseDTO = infoResponseDTO; }
}
