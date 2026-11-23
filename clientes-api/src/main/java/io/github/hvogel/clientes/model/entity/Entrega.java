package io.github.hvogel.clientes.model.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.github.hvogel.clientes.enums.StatusEntrega;
import io.github.hvogel.clientes.enums.TipoEntrega;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = "id")
@Entity
@Table(name = "entrega", schema = "meusservicos")
public class Entrega {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "encomenda_id", nullable = false, unique = true)
	@NotNull
	private Encomenda encomenda;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "cliente_id", nullable = false)
	@NotNull
	private Cliente cliente;

	@Enumerated(EnumType.STRING)
	@Column(name = "tipo", length = 30, nullable = false)
	@NotNull
	private TipoEntrega tipo;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", length = 40, nullable = false)
	@NotNull
	private StatusEntrega status;

	@Column(name = "frete", nullable = false, precision = 12, scale = 2)
	@NotNull
	private BigDecimal frete = BigDecimal.ZERO;

	@Column(name = "endereco_entrega", length = 300)
	private String enderecoEntrega;

	@Column(name = "parceiro_nome", length = 120)
	private String parceiroNome;

	@Column(name = "parceiro_veiculo", length = 80)
	private String parceiroVeiculo;

	@Column(name = "loja_lat", precision = 10, scale = 7)
	private BigDecimal lojaLat;

	@Column(name = "loja_lng", precision = 10, scale = 7)
	private BigDecimal lojaLng;

	@Column(name = "destino_lat", precision = 10, scale = 7)
	private BigDecimal destinoLat;

	@Column(name = "destino_lng", precision = 10, scale = 7)
	private BigDecimal destinoLng;

	@Column(name = "atual_lat", precision = 10, scale = 7)
	private BigDecimal atualLat;

	@Column(name = "atual_lng", precision = 10, scale = 7)
	private BigDecimal atualLng;

	@Column(name = "progresso_rota", nullable = false, precision = 5, scale = 2)
	private BigDecimal progressoRota = BigDecimal.ZERO;

	@Column(name = "criado_em", nullable = false)
	private LocalDateTime criadoEm;

	@Column(name = "atualizado_em", nullable = false)
	private LocalDateTime atualizadoEm;

	@Column(name = "entregue_em")
	private LocalDateTime entregueEm;

	@Column(name = "observacao", length = 255)
	private String observacao;

	@PrePersist
	public void prePersist() {
		LocalDateTime agora = LocalDateTime.now();
		if (criadoEm == null) {
			criadoEm = agora;
		}
		atualizadoEm = agora;
		if (frete == null) {
			frete = BigDecimal.ZERO;
		}
		if (progressoRota == null) {
			progressoRota = BigDecimal.ZERO;
		}
	}

	@PreUpdate
	public void preUpdate() {
		atualizadoEm = LocalDateTime.now();
	}
}
