import { SafeUrl } from "@angular/platform-browser";
import { InfoResponse } from "../infoResponse";
import { StatusProduto } from "./status-produto";

export class Produto {
  id: number;
  descricao: string;
  categoria: string;
  tamanho: string;
  sabor: string;
  /** Código do flyer / referência (ex.: 635). */
  codigoReferencia?: string;
  /** Ingredientes, opções ou composição do kit. */
  detalhes?: string;
  /** Pessoas aproximadas (kits). */
  servePessoas?: number;
  preco: number;
  estoque: number;
  /** true = novidade / lançamento do cardápio */
  lancamento?: boolean;
  /** Campeão da casa */
  favorito?: boolean;
  /** Linha premium */
  gourmet?: boolean;
  /** Sobremesa especial da vitrine */
  sobremesaEspecial?: boolean;
  /** Disponibilidade: DISPONIVEL, ESGOTADO, INDISPONIVEL, DESCONTINUADO, ESTREIA */
  status?: StatusProduto;
  /** ISO datetime — obrigatório quando status = ESTREIA */
  dataEstreia?: string | null;
  infoResponseDTO: InfoResponse;
  fotoUrl?: SafeUrl | string | null;
}
