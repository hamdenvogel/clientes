package io.github.hvogel.clientes.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "brinde", schema = "meusservicos")
public class Brinde {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "nome", length = 120, nullable = false)
	@NotEmpty(message = "Nome do brinde é obrigatório.")
	private String nome;

	@Column(name = "descricao", length = 255)
	private String descricao;

	@Column(name = "estoque", nullable = false)
	@NotNull(message = "Estoque é obrigatório.")
	@Min(value = 0, message = "Estoque não pode ser negativo.")
	private Integer estoque = 0;

	@Column(name = "ativo", nullable = false)
	private Boolean ativo = Boolean.TRUE;

	@Column(name = "file_name", length = 255)
	private String fileName;

	@Column(name = "mime_type", length = 100)
	private String mimeType;

	@Column(name = "size_bytes")
	private Long sizeBytes;

	@JsonIgnore
	@JdbcTypeCode(SqlTypes.VARBINARY)
	@Basic(fetch = FetchType.LAZY)
	@Column(name = "data", columnDefinition = "bytea")
	private byte[] data;

	@Column(name = "criado_em", nullable = false)
	private LocalDateTime criadoEm;

	@PrePersist
	public void prePersist() {
		if (criadoEm == null) {
			criadoEm = LocalDateTime.now();
		}
		if (ativo == null) {
			ativo = Boolean.TRUE;
		}
		if (estoque == null) {
			estoque = 0;
		}
	}

	public boolean temFoto() {
		return sizeBytes != null && sizeBytes > 0 && mimeType != null && !mimeType.isBlank();
	}
}
