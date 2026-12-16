import { SafeUrl } from '@angular/platform-browser';
import { InfoResponse } from "../infoResponse";

export class Cliente {
    id: number;
    nome: string;
    cpf: string;
    dataCadastro: string;
    pix: string;
    cep: string;
    endereco: string;
    complemento: string;
    uf: string;
    cidade: string;
    /** Vínculo com Usuario.id (uso administrativo). */
    usuarioId?: number | null;
    infoResponseDTO: InfoResponse;
    captcha: string;
    data: number;
    /** Preview local (object URL) — não vem da API. */
    fotoUrl?: SafeUrl | string | null;
}
