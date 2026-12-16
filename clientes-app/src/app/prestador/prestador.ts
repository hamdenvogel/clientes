import { SafeUrl } from '@angular/platform-browser';
import { InfoResponse } from "../infoResponse";
import { Profissao } from "../profissao";

export class Prestador {
  id: number;
  nome: string;
  cpf: string;
  dataCadastro: string;
  pix: string;
  avaliacao: number;
  idProfissao: number;
  infoResponseDTO: InfoResponse;
  captcha: string;
  profissao: Profissao;
  email: string;
  data: number;
  /** Preview local (object URL) — não vem da API. */
  fotoUrl?: SafeUrl | string | null;
}
