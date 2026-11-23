package io.github.hvogel.clientes.model.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "produto_imagem", schema = "meusservicos")
public class ProdutoImagem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "produto_id", nullable = false)
	@ToString.Exclude
	private Produto produto;

	@Column(name = "file_name", nullable = false, length = 255)
	private String fileName;

	@Column(name = "mime_type", nullable = false, length = 100)
	private String mimeType;

	@Column(name = "size_bytes", nullable = false)
	private Long sizeBytes;

	@Column(name = "ordem", nullable = false)
	private Integer ordem = 0;

	@Column(name = "principal", nullable = false)
	private boolean principal;

	@JdbcTypeCode(SqlTypes.VARBINARY)
	@Column(name = "data", nullable = false, columnDefinition = "bytea")
	@ToString.Exclude
	private byte[] data;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@PrePersist
	public void prePersist() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
		if (ordem == null) {
			ordem = 0;
		}
	}
}
