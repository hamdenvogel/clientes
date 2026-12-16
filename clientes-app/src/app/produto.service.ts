import { PaginaProduto } from './produto/paginaProduto';
import { Produto } from './produto/produto';
import { ProdutoImagem } from './produto/produtoImagem';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { Observable } from 'rxjs';
import { InfoResponse } from './infoResponse';
import { TotalProdutos } from './produto/totalProdutos';
import { skipLoadingHeaders } from './http-loading.util';

@Injectable({
  providedIn: 'root'
})
export class ProdutoService {

  apiURL: string = environment.apiURLBase + "/api/produtos";

  constructor(private http: HttpClient) { }

  salvar(produto: Produto): Observable<Produto> {
    return this.http.post<Produto>(this.apiURL, produto);
  }

  atualizar(produto: Produto): Observable<InfoResponse> {
    return this.http.put<InfoResponse>(`${this.apiURL}/${produto.id}`, produto);
  }

  deletar(idProduto: number): Observable<InfoResponse> {
    return this.http.delete<InfoResponse>(`${this.apiURL}/${idProduto}`);
  }

  obterTodos(): Observable<Produto[]> {
    return this.http.get<Produto[]>(this.apiURL);
  }

  obterPorId(idProduto: number): Observable<Produto> {
    return this.http.get<Produto>(`${this.apiURL}/${idProduto}`);
  }

  obterPesquisaPaginada(
    page,
    size,
    descricao,
    categoria = '',
    sabor = '',
    tamanho = '',
    lancamento: boolean | null = null
  ): Observable<PaginaProduto> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('descricao', descricao || '');
    if (categoria) {
      params = params.set('categoria', categoria);
    }
    if (sabor) {
      params = params.set('sabor', sabor);
    }
    if (tamanho) {
      params = params.set('tamanho', tamanho);
    }
    if (lancamento === true || lancamento === false) {
      params = params.set('lancamento', String(lancamento));
    }
    return this.http.get<any>(`${this.apiURL}/pesquisa-avancada?${params.toString()}`);
  }

  totalProdutos(): Observable<TotalProdutos> {
    return this.http.get<TotalProdutos>(`${this.apiURL}/totalProdutos`);
  }

  listarImagens(idProduto: number): Observable<ProdutoImagem[]> {
    return this.http.get<ProdutoImagem[]>(`${this.apiURL}/${idProduto}/imagens`);
  }

  uploadImagem(idProduto: number, file: File, principal = false): Observable<ProdutoImagem> {
    const formData: FormData = new FormData();
    formData.append('file', file);
    const params = new HttpParams().set('principal', String(principal));
    return this.http.post<ProdutoImagem>(`${this.apiURL}/${idProduto}/imagens`, formData, { params });
  }

  obterImagemPrincipal(idProduto: number): Observable<Blob> {
    // Miniaturas não devem bloquear a UI com o overlay global.
    return this.http.get(`${this.apiURL}/${idProduto}/imagens/principal`, {
      responseType: 'blob',
      headers: skipLoadingHeaders()
    });
  }

  obterImagem(idProduto: number, imagemId: number): Observable<Blob> {
    return this.http.get(`${this.apiURL}/${idProduto}/imagens/${imagemId}`, {
      responseType: 'blob',
      headers: skipLoadingHeaders()
    });
  }

  definirImagemPrincipal(idProduto: number, imagemId: number): Observable<InfoResponse> {
    return this.http.put<InfoResponse>(`${this.apiURL}/${idProduto}/imagens/${imagemId}/principal`, {});
  }

  deletarImagem(idProduto: number, imagemId: number): Observable<InfoResponse> {
    return this.http.delete<InfoResponse>(`${this.apiURL}/${idProduto}/imagens/${imagemId}`);
  }

  enriquecerCardapio(quantidade: number, atualizarImagens = false): Observable<PadariaEnriquecerResultado> {
    const params = new HttpParams()
      .set('quantidade', String(quantidade))
      .set('atualizarImagens', String(atualizarImagens));
    return this.http.post<PadariaEnriquecerResultado>(`${this.apiURL}/enriquecer-cardapio`, {}, { params });
  }

  enriquecerNatalinos(quantidade = 50, atualizarImagens = true): Observable<PadariaEnriquecerResultado> {
    const params = new HttpParams()
      .set('quantidade', String(quantidade))
      .set('atualizarImagens', String(atualizarImagens));
    return this.http.post<PadariaEnriquecerResultado>(`${this.apiURL}/enriquecer-natalinos`, {}, { params });
  }
}

export interface PadariaEnriquecerResultado {
  solicitados: number;
  inseridos: number;
  restantesNoCatalogo: number;
  descricoes: string[];
  mensagem: string;
}
