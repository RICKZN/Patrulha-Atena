const rotas = {
  assistida: [
    [-14.2039, -41.6653],
    [-14.2042, -41.6645],
    [-14.2048, -41.6647],
    [-14.2045, -41.6657]
  ],
  agressor: [
    [-14.2018, -41.6618],
    [-14.2014, -41.6611],
    [-14.2009, -41.6616],
    [-14.2013, -41.6623]
  ],
  viatura1: [
    [-14.2032, -41.6667],
    [-14.2027, -41.6659],
    [-14.2031, -41.6649],
    [-14.2038, -41.6655]
  ],
  viatura2: [
    [-14.2058, -41.6638],
    [-14.2051, -41.6632],
    [-14.2045, -41.6637],
    [-14.2052, -41.6643]
  ]
};

const moverNaRota = (rota, agora, duracaoTrechoMs) => {
  const tempoRota = agora % (rota.length * duracaoTrechoMs);
  const indice = Math.floor(tempoRota / duracaoTrechoMs);
  const progresso = (tempoRota % duracaoTrechoMs) / duracaoTrechoMs;
  const inicio = rota[indice];
  const fim = rota[(indice + 1) % rota.length];

  return [
    inicio[0] + (fim[0] - inicio[0]) * progresso,
    inicio[1] + (fim[1] - inicio[1]) * progresso
  ];
};

export const obterCenarioDemo = (agora = Date.now()) => ({
  assistida: {
    id: 'DEMO-ASSISTIDA',
    nome: 'Assistida fictícia',
    raioProtecaoMetros: 500,
    posicao: moverNaRota(rotas.assistida, agora, 12000)
  },
  agressor: {
    id: 'DEMO-AGRESSOR',
    nome: 'Agressor fictício',
    posicao: moverNaRota(rotas.agressor, agora, 16000)
  },
  viaturas: [
    {
      id: 'DEMO-VTR-01',
      prefixo: 'RMP-DEMO-01',
      areaCobertura: 'Área fictícia A',
      emRonda: true,
      posicao: moverNaRota(rotas.viatura1, agora, 9000)
    },
    {
      id: 'DEMO-VTR-02',
      prefixo: 'RMP-DEMO-02',
      areaCobertura: 'Área fictícia B',
      emRonda: true,
      posicao: moverNaRota(rotas.viatura2, agora, 11000)
    }
  ]
});
