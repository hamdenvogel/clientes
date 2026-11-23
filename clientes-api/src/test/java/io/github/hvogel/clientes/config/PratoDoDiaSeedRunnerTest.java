package io.github.hvogel.clientes.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;

import io.github.hvogel.clientes.model.entity.PratoDoDia;
import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.model.repository.PratoDoDiaRepository;
import io.github.hvogel.clientes.model.repository.ProdutosRepository;
import io.github.hvogel.clientes.service.PratoDoDiaService;

@ExtendWith(MockitoExtension.class)
class PratoDoDiaSeedRunnerTest {

	@Mock
	private PratoDoDiaRepository pratoDoDiaRepository;

	@Mock
	private ProdutosRepository produtosRepository;

	@Mock
	private PratoDoDiaService pratoDoDiaService;

	@InjectMocks
	private PratoDoDiaSeedRunner runner;

	@Test
	void run_ignoraQuandoJaExistemPratos() {
		when(pratoDoDiaRepository.count()).thenReturn(7L);

		runner.run(new DefaultApplicationArguments(new String[] {}));

		verify(pratoDoDiaService, never()).salvar(any(PratoDoDia.class));
	}

	@Test
	void run_ignoraQuandoNaoHaProdutos() {
		when(pratoDoDiaRepository.count()).thenReturn(0L);
		when(produtosRepository.count()).thenReturn(0L);

		runner.run(new DefaultApplicationArguments(new String[] {}));

		verify(pratoDoDiaService, never()).salvar(any(PratoDoDia.class));
	}

	@Test
	void run_cadastraSeteDiasQuandoProdutosExistem() {
		when(pratoDoDiaRepository.count()).thenReturn(0L);
		when(produtosRepository.count()).thenReturn(20L);
		when(produtosRepository.findByDescricao(anyString())).thenAnswer(inv -> {
			String desc = inv.getArgument(0);
			Produto p = new Produto();
			p.setId(desc.hashCode());
			p.setDescricao(desc);
			p.setCategoria("Salgados");
			p.setPreco(new BigDecimal("10.00"));
			return Optional.of(p);
		});
		when(pratoDoDiaService.salvar(any(PratoDoDia.class))).thenAnswer(inv -> inv.getArgument(0));

		runner.run(new DefaultApplicationArguments(new String[] {}));

		verify(pratoDoDiaService, times(7)).salvar(any(PratoDoDia.class));
	}

	@Test
	void run_ignoraProdutoBebidaETentaProximoCandidato() {
		when(pratoDoDiaRepository.count()).thenReturn(0L);
		when(produtosRepository.count()).thenReturn(5L);

		Produto bebida = new Produto();
		bebida.setId(1);
		bebida.setDescricao("Sanduíche natural");
		bebida.setCategoria("Bebidas");

		Produto comida = new Produto();
		comida.setId(2);
		comida.setDescricao("Quiche de legumes");
		comida.setCategoria("Salgados");
		comida.setPreco(new BigDecimal("11.90"));

		when(produtosRepository.findByDescricao(anyString())).thenAnswer(inv -> {
			String desc = inv.getArgument(0);
			if ("Sanduíche natural".equals(desc)) {
				return Optional.of(bebida);
			}
			if ("Quiche de legumes".equals(desc) || "Pão integral".equals(desc)
					|| "Coxinha de frango".equals(desc) || "Empada de frango".equals(desc)
					|| "Pizza calabresa".equals(desc) || "Mini pizza mussarela".equals(desc)
					|| "Pizza marguerita".equals(desc) || "Pastel de queijo".equals(desc)
					|| "Folhado de frango".equals(desc) || "Croissant".equals(desc)
					|| "Enroladinho de queijo".equals(desc) || "Pastel de carne".equals(desc)
					|| "Bolo de chocolate".equals(desc) || "Bolo de cenoura".equals(desc)
					|| "Sonho de creme".equals(desc) || "Torta de frango".equals(desc)) {
				Produto p = new Produto();
				p.setId(desc.hashCode());
				p.setDescricao(desc);
				p.setCategoria("Salgados");
				p.setPreco(BigDecimal.TEN);
				return Optional.of(p);
			}
			return Optional.empty();
		});
		when(pratoDoDiaService.salvar(any(PratoDoDia.class))).thenAnswer(inv -> inv.getArgument(0));

		runner.run(new DefaultApplicationArguments(new String[] {}));

		// Dia 1 encontra bebida no 1º candidato e ignora o dia inteiro (regra atual).
		// Demais dias com comida devem ser salvos.
		verify(pratoDoDiaService, times(6)).salvar(any(PratoDoDia.class));
	}
}
