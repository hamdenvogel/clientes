import { Injectable } from '@angular/core';
import {
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest
} from '@angular/common/http';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';
import { environment } from '../environments/environment';
import { LoadingService } from './loading.service';

/** Header local (não enviado ao servidor) para opt-out do overlay global. */
export const SKIP_LOADING_HEADER = 'X-Skip-Loading';

@Injectable()
export class LoadingInterceptor implements HttpInterceptor {

  constructor(private loadingService: LoadingService) {}

  intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    const skip = request.headers.has(SKIP_LOADING_HEADER);
    let outgoing = request;

    if (skip) {
      outgoing = request.clone({
        headers: request.headers.delete(SKIP_LOADING_HEADER)
      });
      return next.handle(outgoing);
    }

    if (!this.shouldTrack(outgoing.url)) {
      return next.handle(outgoing);
    }

    this.loadingService.show();
    return next.handle(outgoing).pipe(
      finalize(() => this.loadingService.hide())
    );
  }

  private shouldTrack(url: string): boolean {
    if (!url) {
      return false;
    }

    const isApi =
      url.startsWith(environment.apiURLBase) ||
      url.startsWith('/api/') ||
      url.indexOf('/api/') !== -1;

    if (!isApi) {
      return false;
    }

    // Auth e health checks não devem bloquear a UI com overlay.
    const quiet =
      url.indexOf('/api/auth/signin') !== -1 ||
      url.indexOf('/api/auth/signup') !== -1 ||
      url.indexOf('/api/auth/refresh') !== -1 ||
      url.indexOf('/actuator') !== -1;

    return !quiet;
  }
}
