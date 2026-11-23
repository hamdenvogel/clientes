import { InfoResponse } from '../infoResponse';

export type TipoEntrega = 'RETIRADA_LOJA' | 'ENTREGA_ENDERECO';

export type StatusEntrega =
  | 'AGUARDANDO_RETIRADA'
  | 'RETIRADA'
  | 'AGUARDANDO_PARCEIRO'
  | 'A_CAMINHO_LOJA'
  | 'NO_LOCAL'
  | 'A_CAMINHO_CLIENTE'
  | 'ENTREGUE'
  | 'CANCELADA';

export const TIPO_ENTREGA_OPCOES: { value: TipoEntrega; label: string; desc: string; icon: string }[] = [
  {
    value: 'RETIRADA_LOJA',
    label: 'Retirada na loja',
    desc: 'O cliente busca o pedido na padaria. Sem frete e sem iFood.',
    icon: 'fa-store'
  },
  {
    value: 'ENTREGA_ENDERECO',
    label: 'Entrega no endereço',
    desc: 'Parceiro iFood busca na loja e leva até o cliente. Frete incluso na cobrança.',
    icon: 'fa-motorcycle'
  }
];

export class Entrega {
  id?: number;
  encomendaId?: number;
  clienteId?: number;
  clienteNome?: string;
  tipo?: TipoEntrega;
  status?: StatusEntrega;
  frete?: number;
  enderecoEntrega?: string;
  parceiroNome?: string;
  parceiroVeiculo?: string;
  lojaLat?: number;
  lojaLng?: number;
  destinoLat?: number;
  destinoLng?: number;
  atualLat?: number;
  atualLng?: number;
  progressoRota?: number;
  etaMinutos?: number;
  lojaNome?: string;
  criadoEm?: string;
  atualizadoEm?: string;
  entregueEm?: string;
  observacao?: string;
  infoResponseDTO?: InfoResponse;
}

export const TIMELINE_ENTREGA_IFOOD: { status: StatusEntrega; label: string; icon: string }[] = [
  { status: 'AGUARDANDO_PARCEIRO', label: 'Parceiro a caminho', icon: 'fa-user-clock' },
  { status: 'A_CAMINHO_LOJA', label: 'Indo à loja', icon: 'fa-store' },
  { status: 'NO_LOCAL', label: 'Retirando pedido', icon: 'fa-box-open' },
  { status: 'A_CAMINHO_CLIENTE', label: 'A caminho de você', icon: 'fa-motorcycle' },
  { status: 'ENTREGUE', label: 'Entregue', icon: 'fa-check-circle' }
];

export function labelTipoEntrega(tipo: TipoEntrega | string): string {
  switch (tipo) {
    case 'RETIRADA_LOJA': return 'Retirada na loja';
    case 'ENTREGA_ENDERECO': return 'Entrega no endereço';
    default: return tipo || '—';
  }
}

export function labelStatusEntrega(status: StatusEntrega | string): string {
  switch (status) {
    case 'AGUARDANDO_RETIRADA': return 'Aguardando retirada';
    case 'RETIRADA': return 'Retirada';
    case 'AGUARDANDO_PARCEIRO': return 'Aguardando parceiro';
    case 'A_CAMINHO_LOJA': return 'A caminho da loja';
    case 'NO_LOCAL': return 'No local (retirando)';
    case 'A_CAMINHO_CLIENTE': return 'A caminho do cliente';
    case 'ENTREGUE': return 'Entregue';
    case 'CANCELADA': return 'Cancelada';
    default: return status || '—';
  }
}
