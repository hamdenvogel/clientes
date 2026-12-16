import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-endereco-invalido-modal',
  templateUrl: './endereco-invalido-modal.component.html',
  styleUrls: ['./endereco-invalido-modal.component.css']
})
export class EnderecoInvalidoModalComponent {

  @Input() aberto = false;
  @Input() titulo = 'Endereço incompleto ou inválido';
  @Input() clienteNome: string = null;
  @Input() clienteId: number = null;
  @Input() problemas: string[] = [];
  @Input() contexto: 'cadastro' | 'encomenda' | 'entrega' = 'cadastro';

  @Output() fechar = new EventEmitter<void>();
  @Output() corrigir = new EventEmitter<number>();

  get mensagemApoio(): string {
    switch (this.contexto) {
      case 'encomenda':
        return 'Para registrar o pedido com segurança no mapa do entregador, o endereço do cliente precisa estar completo e válido.';
      case 'entrega':
        return 'Não dá para iniciar a entrega no endereço sem um cadastro confiável. Corrija o cliente antes de continuar.';
      default:
        return 'Um endereço válido evita rota errada no mapa e atraso na entrega. Complete os dados antes de salvar.';
    }
  }

  onFechar(): void {
    this.fechar.emit();
  }

  onCorrigir(): void {
    this.corrigir.emit(this.clienteId);
  }
}
