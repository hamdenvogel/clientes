package io.github.hvogel.clientes.rest.dto;

import java.time.LocalDateTime;

import io.github.hvogel.clientes.model.entity.Brinde;

public class BrindeDTO {

	private Integer id;
	private String nome;
	private String descricao;
	private Integer estoque;
	private Boolean ativo;
	private Boolean temFoto;
	private String fileName;
	private String mimeType;
	private Long sizeBytes;
	private LocalDateTime criadoEm;
	private InfoResponseDTO infoResponseDTO;

	public BrindeDTO() {
	}

	public BrindeDTO(Brinde entity) {
		this.id = entity.getId();
		this.nome = entity.getNome();
		this.descricao = entity.getDescricao();
		this.estoque = entity.getEstoque();
		this.ativo = entity.getAtivo();
		this.temFoto = entity.temFoto();
		this.fileName = entity.getFileName();
		this.mimeType = entity.getMimeType();
		this.sizeBytes = entity.getSizeBytes();
		this.criadoEm = entity.getCriadoEm();
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }
	public String getNome() { return nome; }
	public void setNome(String nome) { this.nome = nome; }
	public String getDescricao() { return descricao; }
	public void setDescricao(String descricao) { this.descricao = descricao; }
	public Integer getEstoque() { return estoque; }
	public void setEstoque(Integer estoque) { this.estoque = estoque; }
	public Boolean getAtivo() { return ativo; }
	public void setAtivo(Boolean ativo) { this.ativo = ativo; }
	public Boolean getTemFoto() { return temFoto; }
	public void setTemFoto(Boolean temFoto) { this.temFoto = temFoto; }
	public String getFileName() { return fileName; }
	public void setFileName(String fileName) { this.fileName = fileName; }
	public String getMimeType() { return mimeType; }
	public void setMimeType(String mimeType) { this.mimeType = mimeType; }
	public Long getSizeBytes() { return sizeBytes; }
	public void setSizeBytes(Long sizeBytes) { this.sizeBytes = sizeBytes; }
	public LocalDateTime getCriadoEm() { return criadoEm; }
	public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
	public InfoResponseDTO getInfoResponseDTO() { return infoResponseDTO; }
	public void setInfoResponseDTO(InfoResponseDTO infoResponseDTO) { this.infoResponseDTO = infoResponseDTO; }
}
