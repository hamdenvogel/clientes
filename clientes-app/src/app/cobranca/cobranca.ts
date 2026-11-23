import { InfoResponse } from '../infoResponse';

export type StatusCobranca = 'PENDENTE' | 'PAGA' | 'CANCELADA';
export type MeioPagamento = 'BOLETO' | 'PIX';

export class Cobranca {
  id?: number;
  encomendaId?: number;
  clienteId?: number;
  clienteNome?: string;
  clienteCpf?: string;
  valor?: number;
  valorItens?: number;
  valorFrete?: number;
  vencimento?: string;
  status?: StatusCobranca;
  linhaDigitavel?: string;
  codigoBarras?: string;
  pixPayload?: string;
  pixTxId?: string;
  meioPagamento?: MeioPagamento;
  pagoEm?: string;
  criadoEm?: string;
  observacao?: string;
  infoResponseDTO?: InfoResponse;
}

export function labelStatusCobranca(status: StatusCobranca | string): string {
  switch (status) {
    case 'PENDENTE': return 'Pendente';
    case 'PAGA': return 'Paga';
    case 'CANCELADA': return 'Cancelada';
    default: return status || '—';
  }
}
