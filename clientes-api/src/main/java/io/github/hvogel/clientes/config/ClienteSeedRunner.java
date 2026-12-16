package io.github.hvogel.clientes.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import io.github.hvogel.clientes.config.ClienteBrasiliaCatalogo.SeedItem;
import io.github.hvogel.clientes.model.entity.Cliente;
import io.github.hvogel.clientes.model.repository.ClienteRepository;
import io.github.hvogel.clientes.service.impl.EnderecoClienteValidator;

/**
 * Insere clientes fictícios de Brasília/DF com endereços válidos (ViaCEP).
 * Idempotente por CPF/nome. Fotos: {@link ClienteFotoSeedRunner} (@Order 120).
 */
@Component
@Order(115)
@ConditionalOnProperty(name = "app.seed.clientes.enabled", havingValue = "true")
public class ClienteSeedRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(ClienteSeedRunner.class);

	private final ClienteRepository clienteRepository;
	private final EnderecoClienteValidator enderecoClienteValidator;

	public ClienteSeedRunner(ClienteRepository clienteRepository,
			EnderecoClienteValidator enderecoClienteValidator) {
		this.clienteRepository = clienteRepository;
		this.enderecoClienteValidator = enderecoClienteValidator;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		List<SeedItem> itens = ClienteBrasiliaCatalogo.catalogoBase();
		int criados = 0;
		int pulados = 0;
		int falhas = 0;

		log.info("Iniciando seed de clientes Brasília/DF ({} no catálogo)...", itens.size());

		for (SeedItem item : itens) {
			String cpf = somenteDigitos(item.cpf());
			if (clienteRepository.findByCpf(cpf).isPresent()
					|| clienteRepository.findByNome(item.nome().trim()).isPresent()) {
				pulados++;
				continue;
			}

			Cliente cliente = new Cliente();
			cliente.setNome(item.nome().trim());
			cliente.setCpf(cpf);
			cliente.setCep(somenteDigitos(item.cep()));
			cliente.setEndereco(item.endereco());
			cliente.setComplemento(item.complemento());
			cliente.setCidade(item.cidade());
			cliente.setUf(item.uf());
			cliente.setPix(item.pix());

			try {
				enderecoClienteValidator.validarOuFalhar(cliente);
				clienteRepository.save(cliente);
				criados++;
				log.debug("Cliente seed criado: {} ({})", cliente.getNome(), cliente.getCpf());
			} catch (Exception e) {
				falhas++;
				log.warn("Falha ao seedar cliente {} (CEP {}): {}",
						item.nome(), item.cep(), e.getMessage());
			}
		}

		log.info("Seed clientes Brasília/DF concluido: criados={}, ja_existiam={}, falhas={}",
				criados, pulados, falhas);
	}

	private String somenteDigitos(String value) {
		return value == null ? "" : value.replaceAll("\\D", "");
	}
}
