package io.github.hvogel.clientes.config;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import io.github.hvogel.clientes.model.entity.PratoDoDia;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.PratoDoDiaRepository;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.service.PratoDoDiaService;

/**
 * Pré-cadastro dos 7 dias da semana (comida + desconto). Roda após o seed de produtos.
 */
@Component
@Order(200)
@ConditionalOnProperty(name = "app.seed.padaria.enabled", havingValue = "true")
public class PratoDoDiaSeedRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(PratoDoDiaSeedRunner.class);

	private record SeedDia(int diaSemana, String titulo, String descricao, List<String> produtosCandidatos,
			String desconto) {
	}

	private static final List<SeedDia> DIAS = List.of(
			new SeedDia(1, "Segunda leve", "Comece a semana com um lanche fresco e leve.",
					List.of("Sanduíche natural", "Quiche de legumes", "Pão integral"), "10.00"),
			new SeedDia(2, "Terça do salgado", "Coxinha crocante com desconto especial.",
					List.of("Coxinha de frango", "Empada de frango"), "15.00"),
			new SeedDia(3, "Quarta-feira: Dia da Pizza", "Fatia quentinha — o clássico da semana!",
					List.of("Pizza calabresa", "Mini pizza mussarela", "Pizza marguerita", "Pastel de queijo"),
					"20.00"),
			new SeedDia(4, "Quinta do folhado", "Folhado recheado saindo do forno.",
					List.of("Folhado de frango", "Croissant", "Enroladinho de queijo"), "15.00"),
			new SeedDia(5, "Sexta do pastel", "Pastel de carne para fechar a semana com sabor.",
					List.of("Pastel de carne", "Pastel de queijo", "Empada de frango"), "15.00"),
			new SeedDia(6, "Sábado doce", "Fatia generosa de bolo de chocolate.",
					List.of("Bolo de chocolate", "Bolo de cenoura", "Sonho de creme"), "12.00"),
			new SeedDia(7, "Domingo em família", "Torta de frango para a mesa de domingo.",
					List.of("Torta de frango", "Empada de frango", "Quiche de legumes"), "12.00"));


	private final PratoDoDiaRepository pratoDoDiaRepository;
	private final ProdutosRepository produtosRepository;
	private final PratoDoDiaService pratoDoDiaService;

	public PratoDoDiaSeedRunner(PratoDoDiaRepository pratoDoDiaRepository, ProdutosRepository produtosRepository,
			PratoDoDiaService pratoDoDiaService) {
		this.pratoDoDiaRepository = pratoDoDiaRepository;
		this.produtosRepository = produtosRepository;
		this.pratoDoDiaService = pratoDoDiaService;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (pratoDoDiaRepository.count() > 0) {
			log.info("Seed prato do dia ignorado: ja existem {} registros.", pratoDoDiaRepository.count());
			return;
		}
		if (produtosRepository.count() == 0) {
			log.warn("Seed prato do dia ignorado: nenhum produto cadastrado ainda.");
			return;
		}

		log.info("Iniciando seed de pratos do dia...");
		int criados = 0;
		for (SeedDia dia : DIAS) {
			Optional<Produto> produtoOpt = buscarPrimeiroProduto(dia.produtosCandidatos());
			if (produtoOpt.isEmpty()) {
				log.warn("Nenhum produto candidato encontrado para o dia {} — nao cadastrado.", dia.diaSemana);
				continue;
			}
			Produto produto = produtoOpt.get();
			if (produto.getCategoria() != null && "Bebidas".equalsIgnoreCase(produto.getCategoria().trim())) {
				log.warn("Produto '{}' e bebida — dia {} ignorado.", produto.getDescricao(), dia.diaSemana);
				continue;
			}

			PratoDoDia prato = new PratoDoDia();
			prato.setDiaSemana(dia.diaSemana());
			prato.setTitulo(dia.titulo());
			prato.setDescricao(dia.descricao());
			prato.setProduto(produto);
			prato.setDescontoPercentual(new BigDecimal(dia.desconto()));
			prato.setAtivo(Boolean.TRUE);
			pratoDoDiaService.salvar(prato);
			criados++;
		}
		log.info("Seed prato do dia concluido: {} dias cadastrados.", criados);
	}

	private Optional<Produto> buscarPrimeiroProduto(List<String> candidatos) {
		for (String descricaoCatalogo : candidatos) {
			Optional<Produto> direto = produtosRepository.findByDescricao(descricaoCatalogo);
			if (direto.isPresent()) {
				return direto;
			}
			String capitalizada = capitalizar(descricaoCatalogo);
			if (!capitalizada.equals(descricaoCatalogo)) {
				Optional<Produto> alt = produtosRepository.findByDescricao(capitalizada);
				if (alt.isPresent()) {
					return alt;
				}
			}
		}
		return Optional.empty();
	}

	private static String capitalizar(String descricao) {
		if (descricao == null || descricao.isBlank()) {
			return descricao;
		}
		String trimada = descricao.trim();
		return trimada.substring(0, 1).toUpperCase() + trimada.substring(1).toLowerCase();
	}
}
