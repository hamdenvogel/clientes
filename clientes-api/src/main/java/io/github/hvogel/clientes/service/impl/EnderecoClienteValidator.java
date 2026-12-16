package io.github.hvogel.clientes.service.impl;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.model.entity.Cliente;
import io.github.hvogel.clientes.rest.dto.EnderecoDTO;
import io.github.hvogel.clientes.service.CepService;

/**
 * Completude do endereço + CEP ViaCEP (mapa/entrega).
 * Segue o padrão dos *ServiceImpl: ResponseStatusException(BAD_REQUEST).
 */
@Service
public class EnderecoClienteValidator {

	private final CepService cepService;

	public EnderecoClienteValidator(CepService cepService) {
		this.cepService = cepService;
	}

	public void validarOuFalhar(Cliente cliente) {
		List<String> problemas = coletarProblemas(cliente);
		if (!problemas.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, String.join(" ", problemas));
		}
	}

	public List<String> coletarProblemas(Cliente cliente) {
		List<String> problemas = new ArrayList<>();
		if (cliente == null) {
			problemas.add("Cliente é obrigatório.");
			return problemas;
		}

		String cep = somenteDigitos(cliente.getCep());
		String endereco = trim(cliente.getEndereco());
		String cidade = trim(cliente.getCidade());
		String uf = trim(cliente.getUf()).toUpperCase(Locale.ROOT);

		if (cep.length() != 8) {
			problemas.add("CEP deve ter 8 dígitos.");
		}
		if (endereco.length() < 5) {
			problemas.add("Informe o endereço completo (logradouro/bairro).");
		}
		if (cidade.length() < 2) {
			problemas.add("Informe a cidade.");
		}
		if (!uf.matches("^[A-Z]{2}$")) {
			problemas.add("Informe a UF com 2 letras.");
		}
		if (!problemas.isEmpty()) {
			return problemas;
		}

		try {
			EnderecoDTO via = cepService.pesquisarCep(cep);
			String loc = trim(via.getLocalidade());
			String ufVia = trim(via.getUf()).toUpperCase(Locale.ROOT);
			if (loc.isEmpty() || ufVia.isEmpty()) {
				problemas.add("CEP inválido ou não encontrado na base dos Correios.");
			} else {
				if (!cidadesCompativeis(cidade, loc)) {
					problemas.add("Cidade cadastrada não confere com o CEP informado.");
				}
				if (!uf.equals(ufVia)) {
					problemas.add("UF cadastrada não confere com o CEP informado.");
				}
			}
		} catch (ResponseStatusException e) {
			problemas.add(e.getReason() != null ? e.getReason()
					: "CEP inválido ou não encontrado na base dos Correios.");
		} catch (Exception e) {
			problemas.add("Não foi possível validar o CEP no momento. Tente novamente.");
		}
		return problemas;
	}

	private boolean cidadesCompativeis(String a, String b) {
		String na = normalize(a);
		String nb = normalize(b);
		return na.equals(nb) || na.contains(nb) || nb.contains(na);
	}

	private String normalize(String value) {
		String s = Normalizer.normalize(trim(value).toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
		return s.replaceAll("\\p{M}+", "");
	}

	private String somenteDigitos(String value) {
		return value == null ? "" : value.replaceAll("\\D", "");
	}

	private String trim(String value) {
		return value == null ? "" : value.trim();
	}
}
