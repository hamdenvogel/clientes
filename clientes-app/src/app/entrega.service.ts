import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { Entrega, TipoEntrega } from './entrega/entrega';

@Injectable({
  providedIn: 'root'
})
export class EntregaService {

  apiURL: string = environment.apiURLBase + '/api/entregas';

  private readonly noCacheHeaders = new HttpHeaders({
    'Cache-Control': 'no-cache',
    Pragma: 'no-cache'
  });

  constructor(private http: HttpClient) { }

  obterPorEncomenda(encomendaId: number): Observable<Entrega> {
    return this.http.get<Entrega>(`${this.apiURL}/por-encomenda/${encomendaId}`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  fecharEncomenda(encomendaId: number, tipoEntrega: TipoEntrega): Observable<Entrega> {
    return this.http.post<Entrega>(`${this.apiURL}/fechar-encomenda`, {
      encomendaId,
      tipoEntrega
    });
  }

  avancarRastreio(entregaId: number): Observable<Entrega> {
    return this.http.post<Entrega>(`${this.apiURL}/${entregaId}/avancar-rastreio`, {});
  }
}
