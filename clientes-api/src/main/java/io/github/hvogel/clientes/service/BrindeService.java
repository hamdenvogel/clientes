package io.github.hvogel.clientes.service;

import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import io.github.hvogel.clientes.model.entity.Brinde;

public interface BrindeService {

	Brinde salvar(Brinde brinde);

	Brinde atualizar(Brinde brinde);

	void deletar(Brinde brinde);

	Optional<Brinde> obterPorId(Integer id);

	List<Brinde> obterTodos();

	List<Brinde> obterAtivos();

	Brinde salvarFoto(Integer id, MultipartFile file);

	Brinde salvarFotoBytes(Integer id, String fileName, String mimeType, byte[] data);

	void removerFoto(Integer id);
}
