import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { Cobranca, MeioPagamento } from './cobranca/cobranca';

@Injectable({
  providedIn: 'root'
})
export class CobrancaService {

  apiURL: string = environment.apiURLBase + '/api/cobrancas';

  private readonly noCacheHeaders = new HttpHeaders({
    'Cache-Control': 'no-cache',
    Pragma: 'no-cache'
  });

  constructor(private http: HttpClient) { }

  obterTodos(): Observable<Cobranca[]> {
    return this.http.get<Cobranca[]>(this.apiURL, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  obterPorId(id: number): Observable<Cobranca> {
    return this.http.get<Cobranca>(`${this.apiURL}/${id}`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  obterPorEncomenda(encomendaId: number): Observable<Cobranca> {
    return this.http.get<Cobranca>(`${this.apiURL}/por-encomenda/${encomendaId}`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) }
    });
  }

  confirmarPagamento(id: number, meio: MeioPagamento): Observable<Cobranca> {
    return this.http.post<Cobranca>(`${this.apiURL}/${id}/confirmar-pagamento`, { meio });
  }

  pixQrPng(id: number): Observable<Blob> {
    return this.http.get(`${this.apiURL}/${id}/pix-qrcode`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) },
      responseType: 'blob'
    });
  }

  boletoBarcodePng(id: number): Observable<Blob> {
    return this.http.get(`${this.apiURL}/${id}/boleto-barcode`, {
      headers: this.noCacheHeaders,
      params: { _ts: String(Date.now()) },
      responseType: 'blob'
    });
  }

  boletoPdf(id: number, download = false): Observable<Blob> {
    return this.http.get(`${this.apiURL}/${id}/boleto.pdf`, {
      headers: this.noCacheHeaders,
      params: { download: String(download), _ts: String(Date.now()) },
      responseType: 'blob'
    });
  }

  reciboPdf(id: number, download = false): Observable<Blob> {
    return this.http.get(`${this.apiURL}/${id}/recibo.pdf`, {
      headers: this.noCacheHeaders,
      params: { download: String(download), _ts: String(Date.now()) },
      responseType: 'blob'
    });
  }

  notaFiscalPdf(id: number, download = false): Observable<Blob> {
    return this.http.get(`${this.apiURL}/${id}/nota-fiscal.pdf`, {
      headers: this.noCacheHeaders,
      params: { download: String(download), _ts: String(Date.now()) },
      responseType: 'blob'
    });
  }
}
