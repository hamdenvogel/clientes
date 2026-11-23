import { SafeUrl } from '@angular/platform-browser';
import { InfoResponse } from '../infoResponse';

export class Brinde {
  id: number;
  nome: string;
  descricao?: string;
  estoque: number;
  ativo: boolean;
  temFoto?: boolean;
  fileName?: string;
  mimeType?: string;
  sizeBytes?: number;
  criadoEm?: string;
  infoResponseDTO?: InfoResponse;
  /** Miniatura no cliente (não vem da API). */
  fotoUrl?: SafeUrl | string | null;
}
