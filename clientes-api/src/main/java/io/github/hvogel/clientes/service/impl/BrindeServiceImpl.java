package io.github.hvogel.clientes.service.impl;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import io.github.hvogel.clientes.model.entity.Brinde;
import io.github.hvogel.clientes.model.repository.BrindeRepository;
import io.github.hvogel.clientes.service.BrindeService;
import io.github.hvogel.clientes.util.Messages;

@Service
public class BrindeServiceImpl implements BrindeService {

	private static final long MAX_BYTES = 5L * 1024L * 1024L;
	private static final Set<String> MIME_OK = Set.of("image/jpeg", "image/png", "image/webp");

	private final BrindeRepository repository;

	public BrindeServiceImpl(BrindeRepository repository) {
		this.repository = repository;
	}

	@Override
	@Transactional
	public Brinde salvar(Brinde brinde) {
		validar(brinde);
		return repository.save(brinde);
	}

	@Override
	@Transactional
	public Brinde atualizar(Brinde brinde) {
		if (brinde.getId() == null || !repository.existsById(brinde.getId())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.BRINDE_NAO_ENCONTRADO);
		}
		Brinde existente = repository.findById(brinde.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.BRINDE_NAO_ENCONTRADO));
		validar(brinde);
		existente.setNome(brinde.getNome());
		existente.setDescricao(brinde.getDescricao());
		existente.setEstoque(brinde.getEstoque());
		existente.setAtivo(brinde.getAtivo() == null ? Boolean.TRUE : brinde.getAtivo());
		return repository.save(existente);
	}

	@Override
	@Transactional
	public void deletar(Brinde brinde) {
		repository.delete(brinde);
	}

	@Override
	public Optional<Brinde> obterPorId(Integer id) {
		return repository.findById(id);
	}

	@Override
	public List<Brinde> obterTodos() {
		return repository.findAllByOrderByNomeAsc();
	}

	@Override
	public List<Brinde> obterAtivos() {
		return repository.findByAtivoTrueOrderByNomeAsc();
	}

	@Override
	@Transactional
	public Brinde salvarFoto(Integer id, MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Arquivo de imagem é obrigatório.");
		}
		try {
			return salvarFotoBytes(id, file.getOriginalFilename(), file.getContentType(), file.getBytes());
		} catch (IOException e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao ler a imagem do brinde.");
		}
	}

	@Override
	@Transactional
	public Brinde salvarFotoBytes(Integer id, String fileName, String mimeType, byte[] data) {
		Brinde brinde = repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.BRINDE_NAO_ENCONTRADO));
		if (data == null || data.length == 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Arquivo de imagem é obrigatório.");
		}
		if (data.length > MAX_BYTES) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Imagem deve ter no máximo 5 MB.");
		}
		String mime = mimeType == null ? "" : mimeType.toLowerCase();
		if (!MIME_OK.contains(mime)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use JPEG, PNG ou WEBP.");
		}
		brinde.setFileName(fileName != null ? fileName : "brinde.jpg");
		brinde.setMimeType(mime);
		brinde.setSizeBytes((long) data.length);
		brinde.setData(data);
		return repository.save(brinde);
	}

	@Override
	@Transactional
	public void removerFoto(Integer id) {
		Brinde brinde = repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, Messages.BRINDE_NAO_ENCONTRADO));
		brinde.setFileName(null);
		brinde.setMimeType(null);
		brinde.setSizeBytes(null);
		brinde.setData(null);
		repository.save(brinde);
	}

	private void validar(Brinde brinde) {
		if (brinde.getNome() == null || brinde.getNome().trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome do brinde é obrigatório.");
		}
		if (brinde.getEstoque() == null || brinde.getEstoque() < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estoque não pode ser negativo.");
		}
		brinde.setNome(brinde.getNome().trim());
		if (brinde.getDescricao() != null) {
			brinde.setDescricao(brinde.getDescricao().trim());
		}
		if (brinde.getAtivo() == null) {
			brinde.setAtivo(Boolean.TRUE);
		}
	}
}
