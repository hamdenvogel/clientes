import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { Encomenda, StatusEncomenda } from './encomenda/encomenda';
import { InfoResponse } from './infoResponse';

@Injectable({
  providedIn: 'root'
})
export class EncomendaService {

  apiURL: string = environment.apiURLBase + '/api/encomendas';

  private readonly noCacheHeaders = new HttpHeaders({
    'Cache-Control': 'no-cache',
    Pragma: 'no-cache'
  });

  constructor(private http: HttpClient) { }

  obterTodos(clienteId?: number): Observable<Encomenda[]> {
    const params: any = { _ts: String(Date.now()) };
    if (clienteId != null) {
      params.clienteId = String(clienteId);
    }
    return this.http.get<Encomenda[]>(this.apiURL, {
      headers: this.noCacheHeaders,
      params
    });
  }

  obterMinhas(): Observable<Encomenda[]> {
    return this.http.get<Encomenda[]>(`${this.apiURL}/minhas`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  obterPorId(id: number): Observable<Encomenda> {
    return this.http.get<Encomenda>(`${this.apiURL}/${id}`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  salvar(encomenda: Encomenda): Observable<Encomenda> {
    return this.http.post<Encomenda>(this.apiURL, this.payload(encomenda));
  }

  atualizar(encomenda: Encomenda): Observable<Encomenda> {
    return this.http.put<Encomenda>(`${this.apiURL}/${encomenda.id}`, this.payload(encomenda));
  }

  atualizarStatus(id: number, status: StatusEncomenda): Observable<Encomenda> {
    return this.http.put<Encomenda>(`${this.apiURL}/${id}/status`, { status });
  }

  deletar(id: number): Observable<InfoResponse> {
    return this.http.delete<InfoResponse>(`${this.apiURL}/${id}`);
  }

  private payload(encomenda: Encomenda): Partial<Encomenda> {
    return {
      id: encomenda.id,
      clienteId: encomenda.clienteId,
      dataRetirada: encomenda.dataRetirada || null,
      status: encomenda.status,
      observacao: encomenda.observacao,
      itens: (encomenda.itens || []).map(item => ({
        produtoId: item.produtoId,
        quantidade: item.quantidade,
        precoUnitario: item.precoUnitario
      }))
    };
  }
}
