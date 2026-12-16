import { InfoResponse } from '../infoResponse';

export type StatusEncomenda =
  | 'ABERTA'
  | 'CONFIRMADA'
  | 'EM_PRODUCAO'
  | 'PRONTA'
  | 'ENTREGUE'
  | 'FECHADA'
  | 'CANCELADA';

export const STATUS_ENCOMENDA_OPCOES: { value: StatusEncomenda; label: string }[] = [
  { value: 'ABERTA', label: 'Aberta' },
  { value: 'CONFIRMADA', label: 'Confirmada' },
  { value: 'EM_PRODUCAO', label: 'Em produção' },
  { value: 'PRONTA', label: 'Pronta' },
  { value: 'ENTREGUE', label: 'Entregue' },
  { value: 'FECHADA', label: 'Fechada' },
  { value: 'CANCELADA', label: 'Cancelada' }
];

export type TipoDesconto = 'VALOR' | 'PERCENTUAL';

export class ItemEncomenda {
  id?: number;
  produtoId: number;
  produtoDescricao?: string;
  quantidade: number;
  precoUnitario?: number;
  /** Desconto opcional do item (R$ ou %). */
  descontoValor?: number;
  descontoTipo?: TipoDesconto;
  subtotal?: number;
}

export class EncomendaBrinde {
  id?: number;
  brindeId: number;
  brindeNome?: string;
  quantidade: number;
}

export class Encomenda {
  id: number;
  clienteId: number;
  clienteNome?: string;
  clienteCpf?: string;
  dataEncomenda?: string;
  dataRetirada?: string;
  status: StatusEncomenda;
  observacao?: string;
  total?: number;
  /** Desconto opcional do carrinho (R$ ou %). */
  descontoValor?: number;
  descontoTipo?: TipoDesconto;
  itens: ItemEncomenda[] = [];
  brindes: EncomendaBrinde[] = [];
  infoResponseDTO?: InfoResponse;
}

export function labelStatusEncomenda(status: StatusEncomenda | string): string {
  const found = STATUS_ENCOMENDA_OPCOES.find(o => o.value === status);
  return found ? found.label : (status || '—');
}
