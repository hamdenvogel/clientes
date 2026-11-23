import { SafeUrl } from '@angular/platform-browser';
import { InfoResponse } from '../infoResponse';
import { StatusProduto } from '../produto/status-produto';

export class PratoDoDia {
  id: number;
  diaSemana: number;
  diaSemanaLabel: string;
  titulo: string;
  descricao: string;
  produtoId: number;
  produtoDescricao: string;
  produtoCategoria: string;
  precoOriginal: number;
  descontoPercentual: number;
  precoComDesconto: number;
  ativo: boolean;
  produtoStatus?: StatusProduto;
  produtoStatusLabel?: string;
  produtoDataEstreia?: string | null;
  produtoMensagemEstreia?: string;
  /** true = produto não pode ser ofertado; dia fica vago */
  vagaDisponivel?: boolean;
  mensagemVaga?: string;
  infoResponseDTO: InfoResponse;
  /** Miniatura carregada no cliente (não vem da API). */
  fotoUrl?: SafeUrl | string | null;
}
