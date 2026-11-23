import { InfoResponse } from '../infoResponse';

export class DestaqueDoDia {
  id: number;
  dataDestaque: string;
  ordem: number;
  titulo: string;
  descricao: string;
  produtoId: number;
  produtoDescricao: string;
  produtoCategoria: string;
  produtoPreco: number;
  ativo: boolean;
  infoResponseDTO: InfoResponse;
  fotoUrl?: any;
}
