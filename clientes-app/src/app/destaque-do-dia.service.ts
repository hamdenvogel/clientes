import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { DestaqueDoDia } from './destaque-do-dia/destaque-do-dia';
import { InfoResponse } from './infoResponse';

@Injectable({
  providedIn: 'root'
})
export class DestaqueDoDiaService {

  apiURL: string = environment.apiURLBase + '/api/destaques-do-dia';

  private readonly noCacheHeaders = new HttpHeaders({
    'Cache-Control': 'no-cache',
    Pragma: 'no-cache'
  });

  constructor(private http: HttpClient) { }

  obterTodos(data?: string): Observable<DestaqueDoDia[]> {
    const params: any = { _ts: String(Date.now()) };
    if (data) {
      params.data = data;
    }
    return this.http.get<DestaqueDoDia[]>(this.apiURL, {
      headers: this.noCacheHeaders,
      params
    });
  }

  obterDeHoje(): Observable<DestaqueDoDia[]> {
    return this.http.get<DestaqueDoDia[]>(`${this.apiURL}/hoje`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  obterPorId(id: number): Observable<DestaqueDoDia> {
    return this.http.get<DestaqueDoDia>(`${this.apiURL}/${id}`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  salvar(destaque: DestaqueDoDia): Observable<DestaqueDoDia> {
    return this.http.post<DestaqueDoDia>(this.apiURL, this.payload(destaque));
  }

  atualizar(destaque: DestaqueDoDia): Observable<DestaqueDoDia> {
    return this.http.put<DestaqueDoDia>(`${this.apiURL}/${destaque.id}`, this.payload(destaque));
  }

  deletar(id: number): Observable<InfoResponse> {
    return this.http.delete<InfoResponse>(`${this.apiURL}/${id}`);
  }

  private payload(destaque: DestaqueDoDia): Partial<DestaqueDoDia> {
    return {
      id: destaque.id,
      dataDestaque: destaque.dataDestaque,
      ordem: destaque.ordem,
      titulo: destaque.titulo,
      descricao: destaque.descricao,
      produtoId: destaque.produtoId,
      ativo: destaque.ativo
    };
  }
}
