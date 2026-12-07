const hashId = (id) => Array.from(String(id)).reduce((total, caractere) => total + caractere.charCodeAt(0), 0);

export const deslocarCoordenada = (coordenada, id, distanciaMetros) => {
  const [latitude, longitude] = coordenada.map(Number);
  const angulo = (hashId(id) % 360) * Math.PI / 180;
  const deslocamentoNorte = Math.cos(angulo) * distanciaMetros;
  const deslocamentoLeste = Math.sin(angulo) * distanciaMetros;
  const escalaLongitude = 111320 * Math.max(0.2, Math.cos(latitude * Math.PI / 180));
  return [latitude + deslocamentoNorte / 111320, longitude + deslocamentoLeste / escalaLongitude];
};

export const simularPosicaoCircular = (coordenadaBase, id, agora = Date.now(), raioMetros = 150) => {
  const [latitude, longitude] = coordenadaBase.map(Number);
  const fase = (hashId(id) % 1000) / 1000 * Math.PI * 2;
  const angulo = agora / 7000 + fase;
  const distancia = raioMetros * (0.65 + 0.35 * Math.sin(angulo * 0.7));
  const norte = Math.cos(angulo) * distancia;
  const leste = Math.sin(angulo) * distancia;
  const escalaLongitude = 111320 * Math.max(0.2, Math.cos(latitude * Math.PI / 180));
  return [latitude + norte / 111320, longitude + leste / escalaLongitude];
};

export const simularAproximacao = (origem, destino, id, agora = Date.now(), duracaoMs = 30000) => {
  const fase = (hashId(id) % 1000) / 1000 * Math.PI * 2;
  const progresso = (Math.sin((agora / duracaoMs) * Math.PI * 2 + fase) + 1) / 2;
  return [
    Number(origem[0]) + (Number(destino[0]) - Number(origem[0])) * progresso,
    Number(origem[1]) + (Number(destino[1]) - Number(origem[1])) * progresso
  ];
};
