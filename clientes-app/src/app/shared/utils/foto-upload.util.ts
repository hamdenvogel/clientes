/** Limites alinhados ao backend (JPEG/PNG/WEBP, 5 MB). */
export const FOTO_MIME_PERMITIDOS = ['image/jpeg', 'image/png', 'image/webp'] as const;
export const FOTO_TAMANHO_MAX_BYTES = 5 * 1024 * 1024;
export const FOTO_ACCEPT_ATTR = 'image/jpeg,image/png,image/webp';

export interface FotoValidacaoResultado {
  valido: boolean;
  problemas: string[];
}

export function formatBytes(bytes: number): string {
  if (bytes < 1024) {
    return `${bytes} B`;
  }
  if (bytes < 1024 * 1024) {
    return `${(bytes / 1024).toFixed(1)} KB`;
  }
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

export function validarArquivoFoto(file: File | null | undefined): FotoValidacaoResultado {
  const problemas: string[] = [];
  if (!file) {
    problemas.push('Nenhum arquivo foi informado.');
    return { valido: false, problemas };
  }

  const tipo = (file.type || '').toLowerCase();
  if (!tipo || !(FOTO_MIME_PERMITIDOS as readonly string[]).includes(tipo)) {
    problemas.push(`Formato não permitido${file.name ? ` em “${file.name}”` : ''}. Use JPG, PNG ou WEBP.`);
  }

  if (file.size === 0) {
    problemas.push('O arquivo está vazio.');
  } else if (file.size > FOTO_TAMANHO_MAX_BYTES) {
    problemas.push(
      `A imagem${file.name ? ` “${file.name}”` : ''} tem ${formatBytes(file.size)} e excede o limite de 5 MB.`
    );
  }

  return { valido: problemas.length === 0, problemas };
}

export function filtrarArquivosFoto(files: FileList | File[] | null | undefined): {
  aceitos: File[];
  problemas: string[];
} {
  const aceitos: File[] = [];
  const problemas: string[] = [];
  const lista: File[] = !files ? [] : Array.from(files as FileList);
  if (!lista.length) {
    return { aceitos, problemas: ['Nenhum arquivo foi informado.'] };
  }
  lista.forEach(file => {
    const r = validarArquivoFoto(file);
    if (r.valido) {
      aceitos.push(file);
    } else {
      problemas.push(...r.problemas);
    }
  });
  return { aceitos, problemas };
}
