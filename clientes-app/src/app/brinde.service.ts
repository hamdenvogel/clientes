import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { Brinde } from './brinde/brinde';
import { InfoResponse } from './infoResponse';

@Injectable({
  providedIn: 'root'
})
export class BrindeService {

  apiURL: string = environment.apiURLBase + '/api/brindes';

  private readonly noCacheHeaders = new HttpHeaders({
    'Cache-Control': 'no-cache',
    Pragma: 'no-cache'
  });

  constructor(private http: HttpClient) { }

  obterTodos(apenasAtivos = false): Observable<Brinde[]> {
    return this.http.get<Brinde[]>(this.apiURL, {
      headers: this.noCacheHeaders,
      params: { ativos: String(apenasAtivos), _ts: String(Date.now()) }
    });
  }

  obterPorId(id: number): Observable<Brinde> {
    return this.http.get<Brinde>(`${this.apiURL}/${id}`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  salvar(brinde: Brinde): Observable<Brinde> {
    return this.http.post<Brinde>(this.apiURL, this.payload(brinde));
  }

  atualizar(brinde: Brinde): Observable<Brinde> {
    return this.http.put<Brinde>(`${this.apiURL}/${brinde.id}`, this.payload(brinde));
  }

  deletar(id: number): Observable<InfoResponse> {
    return this.http.delete<InfoResponse>(`${this.apiURL}/${id}`);
  }

  uploadFoto(id: number, file: File): Observable<Brinde> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<Brinde>(`${this.apiURL}/${id}/foto`, formData);
  }

  obterFoto(id: number): Observable<Blob> {
    return this.http.get(`${this.apiURL}/${id}/foto`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) },
      responseType: 'blob'
    });
  }

  removerFoto(id: number): Observable<InfoResponse> {
    return this.http.delete<InfoResponse>(`${this.apiURL}/${id}/foto`);
  }

  private payload(brinde: Brinde): Partial<Brinde> {
    return {
      id: brinde.id,
      nome: brinde.nome,
      descricao: brinde.descricao,
      estoque: brinde.estoque,
      ativo: brinde.ativo
    };
  }
}
