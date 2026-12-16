import { Component, HostBinding, Input, OnChanges, SimpleChanges } from '@angular/core';

@Component({
  selector: 'app-ui-loading',
  templateUrl: './ui-loading.component.html',
  styleUrls: ['./ui-loading.component.css']
})
export class UiLoadingComponent implements OnChanges {
  @Input() theme: 'natal' | 'cardapio' | 'padaria' | 'brand' = 'brand';
  @Input() title = 'Carregando…';
  @Input() hint = 'Só um instante enquanto montamos a tela.';
  @Input() skeleton = true;
  @Input() full = false;
  /** Overlay fixo cobrindo a aplicação (tela padrão global). */
  @Input() overlay = false;
  @Input() cards = 6;

  @HostBinding('class.ui-loading-host--overlay')
  get hostOverlay(): boolean {
    return !!this.overlay;
  }

  /** Evita tooltip nativo do browser (atributo HTML title). */
  @HostBinding('attr.title')
  get suppressNativeTitle(): string | null {
    return null;
  }

  cardIndexes: number[] = [0, 1, 2, 3, 4, 5];

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['cards']) {
      this.refreshCards();
    }
  }

  private refreshCards(): void {
    const n = Math.max(3, Math.min(Number(this.cards) || 6, 12));
    const indexes: number[] = [];
    for (let i = 0; i < n; i++) {
      indexes.push(i);
    }
    this.cardIndexes = indexes;
  }
}
