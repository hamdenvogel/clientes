import { SafeUrl } from '@angular/platform-browser';

export class ProdutoImagem {
  id: number;
  produtoId: number;
  fileName: string;
  mimeType: string;
  sizeBytes: number;
  ordem: number;
  principal: boolean;
  createdAt: string;
  url: string;
  previewUrl?: SafeUrl | string;
}
