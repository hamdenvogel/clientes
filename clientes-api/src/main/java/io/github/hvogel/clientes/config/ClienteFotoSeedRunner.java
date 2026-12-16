package io.github.hvogel.clientes.config;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import io.github.hvogel.clientes.model.entity.Cliente;
import io.github.hvogel.clientes.model.entity.FotoPerfil;
import io.github.hvogel.clientes.model.repository.ClienteRepository;
import io.github.hvogel.clientes.service.FotoPerfilService;

/**
 * Preenche foto de perfil para clientes existentes sem imagem ativa.
 * Preferência: classpath:seed/clientes/{id}.jpg — senão retrato realista (randomuser.me).
 */
@Component
@Order(120)
@ConditionalOnProperty(name = "app.seed.cliente-fotos.enabled", havingValue = "true")
public class ClienteFotoSeedRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(ClienteFotoSeedRunner.class);
	private static final String OWNER = "CLIENTE";
	private static final String RANDOMUSER_BASE = "https://randomuser.me/api/portraits";

	private final ClienteRepository clienteRepository;
	private final FotoPerfilService fotoPerfilService;
	private final RestTemplate downloadTemplate = new RestTemplate();

	public ClienteFotoSeedRunner(ClienteRepository clienteRepository, FotoPerfilService fotoPerfilService) {
		this.clienteRepository = clienteRepository;
		this.fotoPerfilService = fotoPerfilService;
	}

	@Override
	public void run(ApplicationArguments args) {
		List<Cliente> clientes = clienteRepository.findAllByOrderByNomeAsc();
		if (clientes.isEmpty()) {
			log.info("Seed fotos de clientes ignorado: nenhum cliente cadastrado.");
			return;
		}

		int gravadas = 0;
		int puladas = 0;
		int falhas = 0;

		log.info("Iniciando seed de fotos de clientes ({} cadastrados)...", clientes.size());

		for (Cliente cliente : clientes) {
			if (cliente.getId() == null) {
				continue;
			}
			Optional<FotoPerfil> ativa = fotoPerfilService.obterFotoAtiva(OWNER, cliente.getId());
			if (ativa.isPresent()) {
				puladas++;
				continue;
			}

			try {
				byte[] data = carregarFotoLocal(cliente.getId());
				String fileName = "cliente-" + cliente.getId() + ".jpg";
				if (data == null || data.length == 0) {
					data = baixarRetratoRealista(cliente);
					fileName = "seed-randomuser-" + cliente.getId() + ".jpg";
				}
				if (data == null || data.length == 0) {
					falhas++;
					log.warn("Sem foto para cliente id={} nome={}", cliente.getId(), cliente.getNome());
					continue;
				}
				fotoPerfilService.salvarFotoBytes(OWNER, cliente.getId(), fileName, "image/jpeg", data);
				gravadas++;
			} catch (Exception e) {
				falhas++;
				log.warn("Falha ao seedar foto do cliente id={}: {}", cliente.getId(), e.getMessage());
			}
		}

		log.info("Seed fotos de clientes concluido: gravadas={}, ja_tinham={}, falhas={}",
				gravadas, puladas, falhas);
	}

	/** Opcional: classpath:seed/clientes/{id}.jpg (ou .jpeg / .png / .webp). */
	private byte[] carregarFotoLocal(Integer clienteId) {
		PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
		String[] patterns = {
				"classpath:seed/clientes/" + clienteId + ".jpg",
				"classpath:seed/clientes/" + clienteId + ".jpeg",
				"classpath:seed/clientes/" + clienteId + ".png",
				"classpath:seed/clientes/" + clienteId + ".webp"
		};
		for (String pattern : patterns) {
			try {
				Resource[] resources = resolver.getResources(pattern);
				for (Resource resource : resources) {
					if (resource.exists() && resource.isReadable()) {
						return resource.getInputStream().readAllBytes();
					}
				}
			} catch (Exception ignored) {
				// tenta próximo padrão
			}
		}
		return null;
	}

	/**
	 * Retratos reais do randomuser.me (men/women 0–99), estáveis por id do cliente.
	 */
	private byte[] baixarRetratoRealista(Cliente cliente) {
		int id = cliente.getId();
		String genero = inferirGeneroPasta(cliente.getNome());
		int indice = Math.floorMod(id * 37, 100);
		String url = String.format(Locale.ROOT, "%s/%s/%d.jpg", RANDOMUSER_BASE, genero, indice);
		try {
			byte[] data = downloadTemplate.getForObject(url, byte[].class);
			if (data != null && data.length > 500) {
				return data;
			}
		} catch (Exception e) {
			log.debug("Falha randomuser {} : {}", url, e.getMessage());
		}
		// fallback: outro gênero / índice
		String outro = "men".equals(genero) ? "women" : "men";
		int outroIndice = Math.floorMod(id * 53, 100);
		String url2 = String.format(Locale.ROOT, "%s/%s/%d.jpg", RANDOMUSER_BASE, outro, outroIndice);
		try {
			return downloadTemplate.getForObject(url2, byte[].class);
		} catch (Exception e) {
			log.debug("Falha randomuser fallback {} : {}", url2, e.getMessage());
			return null;
		}
	}

	private String inferirGeneroPasta(String nome) {
		if (nome == null || nome.isBlank()) {
			return "men";
		}
		String primeiro = nome.trim().split("\\s+")[0].toLowerCase(Locale.ROOT);
		// heurística simples PT-BR — só para variar o pool de rostos
		if (primeiro.endsWith("a") || primeiro.endsWith("ine") || primeiro.endsWith("ene")
				|| primeiro.equals("maria") || primeiro.equals("ana") || primeiro.equals("julia")
				|| primeiro.equals("beatriz") || primeiro.equals("patricia") || primeiro.equals("fernanda")
				|| primeiro.equals("amanda") || primeiro.equals("camila") || primeiro.equals("larissa")) {
			if (!primeiro.equals("joshua") && !primeiro.equals("luca") && !primeiro.equals("nikola")) {
				return "women";
			}
		}
		return Math.floorMod(primeiro.hashCode(), 2) == 0 ? "men" : "women";
	}
}
