import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { InfoResponse } from './infoResponse';
import { PratoDoDia } from './prato-do-dia/prato-do-dia';

@Injectable({
  providedIn: 'root'
})
export class PratoDoDiaService {

  apiURL: string = environment.apiURLBase + '/api/pratos-do-dia';

  private readonly noCacheHeaders = new HttpHeaders({
    'Cache-Control': 'no-cache',
    Pragma: 'no-cache'
  });

  constructor(private http: HttpClient) { }

  obterTodos(): Observable<PratoDoDia[]> {
    return this.http.get<PratoDoDia[]>(this.apiURL, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  obterPorId(id: number): Observable<PratoDoDia> {
    return this.http.get<PratoDoDia>(`${this.apiURL}/${id}`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  obterDeHoje(): Observable<PratoDoDia> {
    return this.http.get<PratoDoDia>(`${this.apiURL}/hoje`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  salvar(prato: PratoDoDia): Observable<PratoDoDia> {
    return this.http.post<PratoDoDia>(this.apiURL, this.payload(prato));
  }

  atualizar(prato: PratoDoDia): Observable<PratoDoDia> {
    return this.http.put<PratoDoDia>(`${this.apiURL}/${prato.id}`, this.payload(prato));
  }

  deletar(id: number): Observable<InfoResponse> {
    return this.http.delete<InfoResponse>(`${this.apiURL}/${id}`);
  }

  /** Envia só o necessário — evita campos de UI (fotoUrl) poluindo o PUT. */
  private payload(prato: PratoDoDia): Partial<PratoDoDia> {
    return {
      id: prato.id,
      diaSemana: prato.diaSemana,
      titulo: prato.titulo,
      descricao: prato.descricao,
      produtoId: prato.produtoId,
      descontoPercentual: prato.descontoPercentual,
      ativo: prato.ativo
    };
  }
}
