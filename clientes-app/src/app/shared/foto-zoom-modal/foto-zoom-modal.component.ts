import { Component, EventEmitter, HostListener, Input, Output } from '@angular/core';
import { SafeUrl } from '@angular/platform-browser';

@Component({
  selector: 'app-foto-zoom-modal',
  templateUrl: './foto-zoom-modal.component.html',
  styleUrls: ['./foto-zoom-modal.component.css']
})
export class FotoZoomModalComponent {

  @Input() aberto = false;
  @Input() src: SafeUrl | string | null = null;
  @Input() alt = 'Foto ampliada';
  @Input() titulo = 'Foto';

  @Output() fechar = new EventEmitter<void>();

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.aberto) {
      this.onFechar();
    }
  }

  onFechar(): void {
    this.fechar.emit();
  }
}
