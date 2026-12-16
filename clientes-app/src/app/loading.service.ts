import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { distinctUntilChanged, map } from 'rxjs/operators';

/**
 * Contador de requisições ativas para a tela global de carregamento.
 * Evita esconder o overlay enquanto ainda há HTTP em andamento.
 * Atraso no show evita flicker em requests curtas / polling.
 */
@Injectable({
  providedIn: 'root'
})
export class LoadingService {
  private active = 0;
  private readonly activeSubject = new BehaviorSubject<number>(0);
  private showTimer: number | null = null;
  private hideTimer: number | null = null;

  /** true enquanto houver ao menos uma operação monitorada (após o atraso de show). */
  readonly loading$: Observable<boolean> = this.activeSubject.pipe(
    map(count => count > 0),
    distinctUntilChanged()
  );

  show(): void {
    this.clearHideTimer();
    const wasIdle = this.active === 0;
    this.active += 1;

    if (!wasIdle) {
      // Já em loading (ou aguardando o showTimer): só atualiza o contador.
      if (this.showTimer == null) {
        this.activeSubject.next(this.active);
      }
      return;
    }

    // Atraso curto: requests rápidas terminam sem abrir o overlay.
    this.clearShowTimer();
    this.showTimer = window.setTimeout(() => {
      this.showTimer = null;
      if (this.active > 0) {
        this.activeSubject.next(this.active);
      }
    }, 280);
  }

  hide(): void {
    this.active = Math.max(0, this.active - 1);
    if (this.active > 0) {
      if (this.showTimer == null) {
        this.activeSubject.next(this.active);
      }
      return;
    }

    // Voltou a zero: cancela show pendente e atrasa o hide se já estava visível.
    this.clearShowTimer();
    this.clearHideTimer();
    this.hideTimer = window.setTimeout(() => {
      this.hideTimer = null;
      if (this.active === 0) {
        this.activeSubject.next(0);
      }
    }, 140);
  }

  /** Força zerar (ex.: logout / erro fatal). */
  reset(): void {
    this.clearShowTimer();
    this.clearHideTimer();
    this.active = 0;
    this.activeSubject.next(0);
  }

  private clearShowTimer(): void {
    if (this.showTimer != null) {
      window.clearTimeout(this.showTimer);
      this.showTimer = null;
    }
  }

  private clearHideTimer(): void {
    if (this.hideTimer != null) {
      window.clearTimeout(this.hideTimer);
      this.hideTimer = null;
    }
  }
}
