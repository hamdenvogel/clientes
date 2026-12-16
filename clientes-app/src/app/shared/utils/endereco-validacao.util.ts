/** Campos mínimos para entrega / mapa. */
export interface EnderecoCampos {
  cep?: string;
  endereco?: string;
  cidade?: string;
  uf?: string;
  complemento?: string;
  nome?: string;
  id?: number;
}

export interface EnderecoValidacaoResultado {
  valido: boolean;
  problemas: string[];
}

export function digitsCep(cep: string): string {
  return (cep || '').replace(/\D/g, '');
}

/** Validação síncrona de preenchimento (sem chamada ViaCEP). */
export function validarEnderecoCompleto(campos: EnderecoCampos): EnderecoValidacaoResultado {
  const problemas: string[] = [];
  const cep = digitsCep(campos?.cep);
  const endereco = (campos?.endereco || '').trim();
  const cidade = (campos?.cidade || '').trim();
  const uf = (campos?.uf || '').trim().toUpperCase();

  if (cep.length !== 8) {
    problemas.push('CEP deve ter 8 dígitos (ex.: 72130-610).');
  }
  if (endereco.length < 5) {
    problemas.push('Informe o logradouro/endereço completo (rua, avenida, bairro…).');
  }
  if (cidade.length < 2) {
    problemas.push('Informe a cidade.');
  }
  if (!/^[A-Z]{2}$/.test(uf)) {
    problemas.push('Informe a UF com 2 letras (ex.: DF, SP).');
  }

  return { valido: problemas.length === 0, problemas };
}
