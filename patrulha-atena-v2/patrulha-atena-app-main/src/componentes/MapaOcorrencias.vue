<template>
  <div class="mapa-wrapper">
    <div class="mapa-header">
      <h3>Georreferenciamento de Rondas e Ocorrencias (OpenStreetMap — Brumado/BA)</h3>
      <button type="button" class="btn-demo" @click="$emit('toggle-modo-demo')">
        {{ modoDemo ? 'Sair do modo demonstração' : 'Iniciar modo demonstração' }}
      </button>
      <strong v-if="modoDemo" class="aviso-demo-mapa">CADASTROS REAIS — POSIÇÕES SIMULADAS</strong>
      <div v-if="modoDemo" class="legenda">
        <span class="dot azul"></span> Viaturas cadastradas (movimento simulado)
        <span class="dot roxo"></span> Assistidas cadastradas
        <span class="dot vermelho"></span> Agressores cadastrados
        <span class="dot raio"></span> Áreas de proteção cadastradas
      </div>
      <div v-else class="legenda">
        <span class="dot azul"></span> Viaturas em Ronda
        <span class="dot roxo"></span> Assistidas / proteção
        <span class="dot agressor"></span> Agressores cadastrados
        <span class="dot vermelho"></span> Risco Critico (Medida Ativa)
        <span class="dot laranja"></span> Ocorrencia Comum
      </div>
    </div>
    <div id="mapa-atena"></div>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, watch } from 'vue';
import L from 'leaflet';
import { deslocarCoordenada, simularAproximacao, simularPosicaoCircular } from '../utils/simulacaoDemo';

const props = defineProps({
  viaturas: { type: Array, default: () => [] },
  ocorrencias: { type: Array, default: () => [] },
  vitimas: { type: Array, default: () => [] },
  medidas: { type: Array, default: () => [] },
  agressores: { type: Array, default: () => [] },
  modoDemo: { type: Boolean, default: false }
});
const emit = defineEmits(['toggle-modo-demo', 'proximity-alert']);

let map = null;
let camadaOcorrencias = null;
let camadaProtecao = null;
let camadaDemo = null;
let intervaloDemo = null;
let enquadramentoDemoAplicado = false;
const circulosProtecaoDemo = new Map();
const marcadoresViaturas = new Map();
const marcadoresDemo = new Map();
const marcadoresVitimas = new Map();
const marcadoresAgressores = new Map();
const alertasEmZona = new Set();

const avaliarProximidade = (agressor, vitima, distancia, raio, simulado = false) => {
  const chave = `${simulado ? 'demo-' : ''}${agressor.id}-${vitima.id}`;
  const dentro = distancia <= raio;
  if (dentro && !alertasEmZona.has(chave)) {
    alertasEmZona.add(chave);
    emit('proximity-alert', {
      agressorNome: agressor.nome || 'Agressor',
      vitimaNome: vitima.nome || 'Assistida',
      simulado,
      enderecoReferencia: !simulado
    });
  } else if (!dentro) {
    alertasEmZona.delete(chave);
  }
  return dentro;
};

onMounted(() => {
  map = L.map('mapa-atena').setView([-14.2039, -41.6653], 14);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors'
  }).addTo(map);
  camadaOcorrencias = L.layerGroup().addTo(map);
  camadaProtecao = L.layerGroup().addTo(map);
  camadaDemo = L.layerGroup().addTo(map);
  renderizar();
  atualizarIntervaloDemo();
});

onUnmounted(() => {
  if (intervaloDemo) clearInterval(intervaloDemo);
  if (map) map.remove();
  map = null;
  camadaOcorrencias = null;
  camadaProtecao = null;
  camadaDemo = null;
  circulosProtecaoDemo.clear();
  marcadoresViaturas.clear();
  marcadoresDemo.clear();
  marcadoresVitimas.clear();
  marcadoresAgressores.clear();
});

const atualizarIntervaloDemo = () => {
  if (props.modoDemo && !intervaloDemo) {
    intervaloDemo = setInterval(renderizar, 1200);
  } else if (!props.modoDemo && intervaloDemo) {
    clearInterval(intervaloDemo);
    intervaloDemo = null;
  }
};

const renderizar = () => {
  if (!map || !camadaOcorrencias || !camadaProtecao || !camadaDemo) return;

  if (props.modoDemo) {
    camadaOcorrencias.clearLayers();
    camadaProtecao.clearLayers();
    marcadoresViaturas.forEach((marcador) => marcador.remove());
    marcadoresViaturas.clear();
    marcadoresVitimas.forEach((marcador) => marcador.remove());
    marcadoresVitimas.clear();
    marcadoresAgressores.forEach((marcador) => marcador.remove());
    marcadoresAgressores.clear();
    circulosProtecaoDemo.forEach((circulo) => circulo.remove());
    circulosProtecaoDemo.clear();

    const idsDemo = new Set();
    const pontosDemo = [];
    const agora = Date.now();
    const fallback = [-14.2039, -41.6653];
    const posicaoCadastrada = (latitude, longitude, coordenadaFallback = fallback) => {
      const lat = Number(latitude);
      const lng = Number(longitude);
      return latitude != null && longitude != null && Number.isFinite(lat) && Number.isFinite(lng)
        ? [lat, lng]
        : coordenadaFallback;
    };
    const vitimasDemo = props.vitimas.map((vitima) => {
      const base = posicaoCadastrada(vitima.ultimaLatitude, vitima.ultimaLongitude);
      const raios = props.medidas
        .filter((medida) => medida.ativa && String(medida.vitima?.id) === String(vitima.id))
        .map((medida) => Number(medida.raioRestricaoMetros))
        .filter((raio) => Number.isFinite(raio) && raio > 0);
      return {
        ...vitima,
        posicaoBase: base,
        coordenadaAusente: vitima.ultimaLatitude == null || vitima.ultimaLongitude == null,
        posicao: simularPosicaoCircular(base, 'vitima-' + vitima.id, agora, 45),
        raioDemo: raios.length ? Math.max(...raios) : 500
      };
    });
    const vitimasPorId = new Map(vitimasDemo.map((vitima) => [String(vitima.id), vitima]));

    vitimasDemo.forEach((vitima) => {
      const id = 'DEMO-VITIMA-' + vitima.id;
      idsDemo.add(id);
      pontosDemo.push(vitima.posicao);
      let marcador = marcadoresDemo.get(id);
      if (!marcador) {
        marcador = L.circleMarker(vitima.posicao, { radius: 9, color: '#7c3aed', fillColor: '#8b5cf6', fillOpacity: 0.95 })
          .addTo(camadaDemo).bindPopup('');
        marcadoresDemo.set(id, marcador);
      } else marcador.setLatLng(vitima.posicao);
      marcador.setPopupContent('<strong>' + vitima.nome + '</strong><br/>SIMULAÇÃO — posição fictícia baseada no cadastro' +
        (vitima.coordenadaAusente ? '<br/>Sem coordenada cadastrada; usando ponto de referência da cidade.' : ''));

      const circulo = L.circle(vitima.posicao, {
        radius: vitima.raioDemo,
        color: '#7c3aed', fillColor: '#7c3aed', fillOpacity: 0.12, weight: 2
      }).bindPopup('Raio de proteção simulado — ' + vitima.raioDemo + 'm');
      circulo.addTo(camadaDemo);
      circulosProtecaoDemo.set(String(vitima.id), circulo);
      vitima.circuloDemo = circulo;
    });

    props.agressores.forEach((agressor) => {
      const vitima = vitimasPorId.get(String(agressor.vitimaId));
      const origem = posicaoCadastrada(
        agressor.latitude,
        agressor.longitude,
        deslocarCoordenada(vitima?.posicaoBase || fallback, agressor.id, (vitima?.raioDemo || 500) * 1.6)
      );
      const posicao = vitima
        ? simularAproximacao(origem, vitima.posicao, 'agressor-' + agressor.id, agora)
        : simularPosicaoCircular(origem, 'agressor-' + agressor.id, agora, 250);
      const id = 'DEMO-AGRESSOR-' + agressor.id;
      idsDemo.add(id);
      pontosDemo.push(posicao);
      let marcador = marcadoresDemo.get(id);
      if (!marcador) {
        marcador = L.circleMarker(posicao, { radius: 8, color: '#c2410c', fillColor: '#f97316', fillOpacity: 1 })
          .addTo(camadaDemo).bindPopup('');
        marcadoresDemo.set(id, marcador);
      } else marcador.setLatLng(posicao);

      const distancia = vitima ? map.distance(vitima.posicao, posicao) : Infinity;
      const dentro = vitima && avaliarProximidade(agressor, vitima, distancia, vitima.raioDemo, true);
      if (dentro) {
        vitima.circuloDemo.setStyle({ color: '#dc2626', fillColor: '#ef4444', fillOpacity: 0.2 });
        vitima.circuloDemo.setPopupContent('ALERTA SIMULADO: ' + agressor.nome + ' próximo a ' + vitima.nome);
        marcador.setStyle({ color: '#991b1b', fillColor: '#dc2626' });
      } else {
        marcador.setStyle({ color: '#c2410c', fillColor: '#f97316' });
      }
      marcador.setPopupContent('<strong>' + agressor.nome + '</strong><br/>SIMULAÇÃO — posição fictícia baseada no endereço cadastrado');
    });

    const baseViaturas = vitimasDemo[0]?.posicaoBase || fallback;
    props.viaturas.forEach((viatura) => {
      const origem = posicaoCadastrada(viatura.latitudeAtual, viatura.longitudeAtual, baseViaturas);
      const posicao = simularPosicaoCircular(origem, 'viatura-' + viatura.id, agora, 250);
      const id = 'DEMO-VIATURA-' + viatura.id;
      idsDemo.add(id);
      pontosDemo.push(posicao);
      let marcador = marcadoresDemo.get(id);
      if (!marcador) {
        marcador = L.circleMarker(posicao, { radius: 9, color: '#1d4ed8', fillColor: '#3b82f6', fillOpacity: 1 })
          .addTo(camadaDemo).bindPopup('');
        marcadoresDemo.set(id, marcador);
      } else marcador.setLatLng(posicao);
      marcador.setPopupContent('<strong>' + viatura.prefixo + '</strong><br/>SIMULAÇÃO — posição fictícia da viatura cadastrada');
    });

    marcadoresDemo.forEach((marcador, id) => {
      if (!idsDemo.has(id)) {
        marcador.remove();
        marcadoresDemo.delete(id);
      }
    });
    if (!enquadramentoDemoAplicado && pontosDemo.length) {
      map.fitBounds(L.latLngBounds(pontosDemo).pad(0.15), { maxZoom: 15 });
      enquadramentoDemoAplicado = true;
    }
    return;
  }

  camadaDemo.clearLayers();
  enquadramentoDemoAplicado = false;
  camadaProtecao.clearLayers();
  marcadoresDemo.clear();
  circulosProtecaoDemo.clear();

  // Assistidas e raios vinculados a medidas protetivas vigentes.
  const idsVitimasVisiveis = new Set();
  const raiosPorVitima = new Map();
  props.vitimas.forEach((vitima) => {
    const latitude = Number(vitima.ultimaLatitude);
    const longitude = Number(vitima.ultimaLongitude);
    if (vitima.ultimaLatitude == null || vitima.ultimaLongitude == null || !Number.isFinite(latitude) || !Number.isFinite(longitude)) return;
    const id = String(vitima.id);
    idsVitimasVisiveis.add(id);
    let marcador = marcadoresVitimas.get(id);
    if (!marcador) {
      marcador = L.circleMarker([latitude, longitude], { radius: 9, color: '#6d28d9', fillColor: '#8b5cf6', fillOpacity: 1 })
        .addTo(map).bindPopup('');
      marcadoresVitimas.set(id, marcador);
    } else {
      marcador.setLatLng([latitude, longitude]);
    }
    marcador.setPopupContent(`<strong>Assistida: ${vitima.nome}</strong><br/>Endereço cadastrado`);

    const raios = props.medidas
      .filter((medida) => medida.ativa && String(medida.vitima?.id) === id)
      .map((medida) => Number(medida.raioRestricaoMetros))
      .filter((raio) => Number.isFinite(raio) && raio > 0);
    if (raios.length) {
      const raio = Math.max(...raios);
      const circulo = L.circle([latitude, longitude], {
        radius: raio,
        color: '#7c3aed',
        fillColor: '#7c3aed',
        fillOpacity: 0.12,
        weight: 2
      }).bindPopup(`Raio de proteção cadastrado: ${raio}m`);
      camadaProtecao.addLayer(circulo);
      raiosPorVitima.set(id, { circulo, raio, posicao: [latitude, longitude], vitima });
    }
  });
  marcadoresVitimas.forEach((marcador, id) => {
    if (!idsVitimasVisiveis.has(id)) {
      marcador.remove();
      marcadoresVitimas.delete(id);
    }
  });

  // Posições dos endereços cadastrados dos agressores; não indicam localização ao vivo.
  const idsAgressoresVisiveis = new Set();
  props.agressores.forEach((agressor) => {
    const latitude = Number(agressor.latitude);
    const longitude = Number(agressor.longitude);
    if (agressor.latitude == null || agressor.longitude == null || !Number.isFinite(latitude) || !Number.isFinite(longitude)) return;
    const id = String(agressor.id);
    idsAgressoresVisiveis.add(id);
    let marcador = marcadoresAgressores.get(id);
    if (!marcador) {
      marcador = L.circleMarker([latitude, longitude], { radius: 8, color: '#c2410c', fillColor: '#f97316', fillOpacity: 1 })
        .addTo(map).bindPopup('');
      marcadoresAgressores.set(id, marcador);
    } else {
      marcador.setLatLng([latitude, longitude]);
    }
    marcador.setPopupContent(`<strong>Agressor cadastrado: ${agressor.nome}</strong><br/>Endereço de referência — não é rastreamento ao vivo`);

    const vitimaComRaio = raiosPorVitima.get(String(agressor.vitimaId));
    if (vitimaComRaio) {
      const distancia = map.distance(vitimaComRaio.posicao, [latitude, longitude]);
      const dentro = avaliarProximidade(agressor, vitimaComRaio.vitima, distancia, vitimaComRaio.raio);
      if (dentro) {
        vitimaComRaio.circulo.setStyle({ color: '#dc2626', fillColor: '#ef4444', fillOpacity: 0.2 });
        vitimaComRaio.circulo.setPopupContent(`ALERTA: ${agressor.nome} próximo a ${vitimaComRaio.vitima.nome}<br/>Comparação com endereço de referência cadastrado; não é GPS ao vivo.`);
      }
    }
  });
  marcadoresAgressores.forEach((marcador, id) => {
    if (!idsAgressoresVisiveis.has(id)) {
      marcador.remove();
      marcadoresAgressores.delete(id);
    }
  });

  // Viaturas
  const idsVisiveis = new Set();
  props.viaturas.forEach((v) => {
    const latitude = Number(v.latitudeAtual);
    const longitude = Number(v.longitudeAtual);
    if (v.latitudeAtual == null || v.longitudeAtual == null || !Number.isFinite(latitude) || !Number.isFinite(longitude)) return;

    const id = String(v.id);
    idsVisiveis.add(id);
    let marcador = marcadoresViaturas.get(id);
    if (!marcador) {
      marcador = L.circleMarker([latitude, longitude], {
        radius: 10,
        color: '#1d4ed8',
        fillColor: '#3b82f6',
        fillOpacity: 0.9
      }).addTo(map).bindPopup('');
      marcadoresViaturas.set(id, marcador);
    } else {
      marcador.setLatLng([latitude, longitude]);
    }
    marcador.setPopupContent(
      `<b>Viatura ${v.prefixo}</b><br>Área: ${v.areaCobertura || ''}<br>Equipe: ${v.policiaisResponsaveis || ''}<br>Status: ${v.emRonda ? 'Em Ronda' : 'Base'}`
    );
  });
  marcadoresViaturas.forEach((marcador, id) => {
    if (!idsVisiveis.has(id)) {
      marcador.remove();
      marcadoresViaturas.delete(id);
    }
  });

  // Ocorrencias (usando CoordenadasGeo do backend com.ifba.tide)
  camadaOcorrencias.clearLayers();
  props.ocorrencias.forEach((o) => {
    const lat = o.coordenadas?.latitude;
    const lng = o.coordenadas?.longitude;
    if (lat && lng) {
      const critico = o.possuiMedidaProtetivaAtiva;
      L.circle([lat, lng], {
        color: critico ? '#dc2626' : '#ea580c',
        fillColor: critico ? '#ef4444' : '#fb923c',
        fillOpacity: 0.35,
        radius: critico ? 350 : 200
      })
        .addTo(camadaOcorrencias)
        .bindPopup(
          `<b>Ocorrencia #${o.id} - ${o.titulo || ''}</b><br>` +
          `Bairro: ${o.bairro}<br>${o.descricao}<br>` +
          `<strong style="color:${critico ? '#dc2626' : '#334155'}">` +
          `Medida Protetiva: ${critico ? 'SIM (URGENTE)' : 'NAO'}</strong>`
        );
    }
  });
};

watch(() => [props.viaturas, props.ocorrencias, props.vitimas, props.medidas, props.agressores, props.modoDemo], () => {
  atualizarIntervaloDemo();
  renderizar();
}, { deep: true });
</script>

<style scoped>
.mapa-wrapper { background: #fff; padding: 16px; border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); margin-bottom: 20px; }
.mapa-header { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; margin-bottom: 12px; gap: 10px; }
.mapa-header h3 { margin: 0; font-size: 16px; }
.btn-demo { border: 0; border-radius: 8px; padding: 10px 14px; color: #fff; background: #4c1d95; cursor: pointer; }
.aviso-demo-mapa { color: #b91c1c; font-size: 12px; }
.legenda { display: flex; gap: 14px; font-size: 13px; align-items: center; color: #475569; }
.dot { width: 11px; height: 11px; border-radius: 50%; display: inline-block; margin-right: 4px; }
.azul { background: #3b82f6; }
.vermelho { background: #dc2626; }
.roxo { background: #7c3aed; }
.agressor { background: #f97316; }
.raio { background: #c4b5fd; }
.laranja { background: #ea580c; }
#mapa-atena { height: 400px; width: 100%; border-radius: 8px; }
</style>
