package io.github.hvogel.clientes.rest.dto;

import java.time.LocalDateTime;

import io.github.hvogel.clientes.model.entity.ProdutoImagem;
import lombok.Data;

@Data
public class ProdutoImagemDTO {

	private Integer id;
	private Integer produtoId;
	private String fileName;
	private String mimeType;
	private Long sizeBytes;
	private Integer ordem;
	private boolean principal;
	private LocalDateTime createdAt;
	private String url;

	public ProdutoImagemDTO() {
	}

	public ProdutoImagemDTO(ProdutoImagem imagem) {
		if (imagem != null) {
			this.id = imagem.getId();
			this.produtoId = imagem.getProduto() != null ? imagem.getProduto().getId() : null;
			this.fileName = imagem.getFileName();
			this.mimeType = imagem.getMimeType();
			this.sizeBytes = imagem.getSizeBytes();
			this.ordem = imagem.getOrdem();
			this.principal = imagem.isPrincipal();
			this.createdAt = imagem.getCreatedAt();
			if (this.produtoId != null && this.id != null) {
				this.url = "/api/produtos/" + this.produtoId + "/imagens/" + this.id;
			}
		}
	}
}
