import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { RelatorioClientesResponse, RelatorioProdutosResponse } from './relatorios/relatorio.models';

@Injectable({
  providedIn: 'root'
})
export class RelatorioService {

  private readonly apiURL = environment.apiURLBase + '/api/relatorios';

  private readonly noCacheHeaders = new HttpHeaders({
    'Cache-Control': 'no-cache',
    Pragma: 'no-cache'
  });

  constructor(private http: HttpClient) { }

  clientesCompras(inicio: string, fim: string): Observable<RelatorioClientesResponse> {
    return this.http.get<RelatorioClientesResponse>(`${this.apiURL}/clientes-compras`, {
      headers: this.noCacheHeaders,
      params: this.params(inicio, fim)
    });
  }

  produtosVendidos(inicio: string, fim: string): Observable<RelatorioProdutosResponse> {
    return this.http.get<RelatorioProdutosResponse>(`${this.apiURL}/produtos-vendidos`, {
      headers: this.noCacheHeaders,
      params: this.params(inicio, fim)
    });
  }

  private params(inicio: string, fim: string): HttpParams {
    let p = new HttpParams().set('_ts', String(Date.now()));
    if (inicio) {
      p = p.set('inicio', inicio);
    }
    if (fim) {
      p = p.set('fim', fim);
    }
    return p;
  }
}
