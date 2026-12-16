import { Component, EventEmitter, HostListener, Input, Output } from '@angular/core';

@Component({
  selector: 'app-foto-invalida-modal',
  templateUrl: './foto-invalida-modal.component.html',
  styleUrls: ['./foto-invalida-modal.component.css']
})
export class FotoInvalidaModalComponent {

  @Input() aberto = false;
  @Input() titulo = 'Foto inválida';
  @Input() problemas: string[] = [];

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
