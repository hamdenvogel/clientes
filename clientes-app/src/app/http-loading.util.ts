import { HttpHeaders } from '@angular/common/http';
import { SKIP_LOADING_HEADER } from './loading.interceptor';

/** Opções HTTP para não acionar a tela global de carregamento. */
export function skipLoadingHeaders(base?: HttpHeaders | { [header: string]: string | string[] }): HttpHeaders {
  const headers = base instanceof HttpHeaders ? base : new HttpHeaders(base || {});
  return headers.set(SKIP_LOADING_HEADER, '1');
}
