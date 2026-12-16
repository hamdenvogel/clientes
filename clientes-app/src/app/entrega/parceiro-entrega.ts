/** Perfis fake (quase reais) dos parceiros de entrega — alinhados ao backend DEV. */
export interface ParceiroEntregaPerfil {
  nome: string;
  foto: string;
  lema: string;
  nota: number;
  entregas: number;
}

const PERFIS: ParceiroEntregaPerfil[] = [
  {
    nome: 'Carlos Mendes',
    foto: 'assets/parceiros/carlos-mendes.jpg',
    lema: 'Chego rápido, sem pressa de errar o endereço.',
    nota: 4.9,
    entregas: 1842
  },
  {
    nome: 'Ana Paula Souza',
    foto: 'assets/parceiros/ana-paula-souza.jpg',
    lema: 'Seu pedido quentinho — e com um sorriso no caminho.',
    nota: 4.98,
    entregas: 2301
  },
  {
    nome: 'João Ribeiro',
    foto: 'assets/parceiros/joao-ribeiro.jpg',
    lema: 'Na chuva ou no sol, a moto não falha.',
    nota: 4.85,
    entregas: 1560
  },
  {
    nome: 'Marina Costa',
    foto: 'assets/parceiros/marina-costa.jpg',
    lema: 'Entrega com carinho de padaria — no tempo certo.',
    nota: 4.97,
    entregas: 2104
  },
  {
    nome: 'Pedro Almeida',
    foto: 'assets/parceiros/pedro-almeida.jpg',
    lema: 'Rota curta, atenção longa: o cliente sempre em primeiro.',
    nota: 4.88,
    entregas: 1298
  }
];

const FALLBACK: ParceiroEntregaPerfil = {
  nome: 'Parceiro iFood',
  foto: 'assets/parceiros/marina-costa.jpg',
  lema: 'A caminho com segurança e respeito ao seu pedido.',
  nota: 4.9,
  entregas: 1000
};

export function perfilParceiroPorNome(nome: string): ParceiroEntregaPerfil {
  const key = (nome || '').trim().toLowerCase();
  if (!key) {
    return FALLBACK;
  }
  const found = PERFIS.find(p => p.nome.toLowerCase() === key);
  return found || { ...FALLBACK, nome: nome || FALLBACK.nome };
}
