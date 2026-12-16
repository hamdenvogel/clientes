import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { CepService } from './cep.service';
import {
  EnderecoCampos,
  EnderecoValidacaoResultado,
  digitsCep,
  validarEnderecoCompleto
} from './shared/utils/endereco-validacao.util';

@Injectable({
  providedIn: 'root'
})
export class EnderecoValidacaoService {

  constructor(private cepService: CepService) {}

  /** Completude + existência real do CEP no ViaCEP (via API local). */
  validarParaEntrega(campos: EnderecoCampos): Observable<EnderecoValidacaoResultado> {
    const base = validarEnderecoCompleto(campos);
    if (!base.valido) {
      return of(base);
    }
    const cep = digitsCep(campos.cep);
    return this.cepService.pesquisarCEP(cep).pipe(
      map(endereco => {
        const problemas: string[] = [];
        const localidade = (endereco?.localidade || '').trim();
        const uf = (endereco?.uf || '').trim().toUpperCase();
        if (!localidade || !uf) {
          problemas.push('CEP não encontrado na base dos Correios (ViaCEP). Verifique o número.');
        } else {
          const cidadeCli = (campos.cidade || '').trim().toLowerCase();
          const cidadeCep = localidade.toLowerCase();
          if (cidadeCli && cidadeCep && !this.cidadesCompativeis(cidadeCli, cidadeCep)) {
            problemas.push(
              `Cidade cadastrada (“${campos.cidade}”) não confere com o CEP (“${localidade}/${uf}”).`
            );
          }
          const ufCli = (campos.uf || '').trim().toUpperCase();
          if (ufCli && uf && ufCli !== uf) {
            problemas.push(`UF cadastrada (“${ufCli}”) não confere com o CEP (“${uf}”).`);
          }
        }
        return { valido: problemas.length === 0, problemas };
      }),
      catchError(() => of({
        valido: false,
        problemas: ['Não foi possível validar o CEP agora. Confira o endereço e tente novamente.']
      }))
    );
  }

  private cidadesCompativeis(a: string, b: string): boolean {
    const na = this.normalize(a);
    const nb = this.normalize(b);
    return na === nb || na.includes(nb) || nb.includes(na);
  }

  private normalize(value: string): string {
    return (value || '')
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim();
  }
}
