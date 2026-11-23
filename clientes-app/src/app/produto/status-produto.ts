export type StatusProduto =
  | 'DISPONIVEL'
  | 'ESGOTADO'
  | 'INDISPONIVEL'
  | 'DESCONTINUADO'
  | 'ESTREIA';

export const STATUS_PRODUTO_OPCOES: { value: StatusProduto; label: string }[] = [
  { value: 'DISPONIVEL', label: 'Disponível' },
  { value: 'ESGOTADO', label: 'Esgotado / em falta' },
  { value: 'INDISPONIVEL', label: 'Indisponível no momento' },
  { value: 'DESCONTINUADO', label: 'Não trabalhamos mais' },
  { value: 'ESTREIA', label: 'Estreia (pré-lançamento)' }
];

export function labelStatusProduto(status: StatusProduto | string | null | undefined): string {
  const found = STATUS_PRODUTO_OPCOES.find(o => o.value === status);
  return found ? found.label : 'Disponível';
}

export function isEstreiaFutura(status: StatusProduto | string, dataEstreia?: string | Date | null): boolean {
  if (status !== 'ESTREIA') {
    return false;
  }
  if (!dataEstreia) {
    return true;
  }
  const data = new Date(dataEstreia);
  return Number.isFinite(data.getTime()) && data.getTime() > Date.now();
}

export function disponivelParaOferta(status: StatusProduto | string | null | undefined, dataEstreia?: string | Date | null): boolean {
  const s = status || 'DISPONIVEL';
  if (s === 'DESCONTINUADO' || s === 'ESGOTADO' || s === 'INDISPONIVEL') {
    return false;
  }
  if (s === 'ESTREIA') {
    return !isEstreiaFutura(s, dataEstreia);
  }
  return true;
}

export function visivelNoCardapio(status: StatusProduto | string | null | undefined): boolean {
  return (status || 'DISPONIVEL') !== 'DESCONTINUADO';
}

export function formatDataEstreia(dataEstreia?: string | Date | null): string {
  if (!dataEstreia) {
    return '';
  }
  const data = new Date(dataEstreia);
  if (!Number.isFinite(data.getTime())) {
    return '';
  }
  return data.toLocaleString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  });
}

export function mensagemEstreia(status: StatusProduto | string | null | undefined, dataEstreia?: string | Date | null): string {
  if (status !== 'ESTREIA') {
    return '';
  }
  const quando = formatDataEstreia(dataEstreia);
  if (!quando) {
    return 'Estreia em breve — data a confirmar.';
  }
  if (isEstreiaFutura(status, dataEstreia)) {
    return `Estreia em ${quando}.`;
  }
  return `Estreia liberada desde ${quando}.`;
}
