<template>
  <div class="mapa-wrapper">
    <div class="mapa-header">
      <h3>Georreferenciamento de Rondas e Ocorrencias (OpenStreetMap — Brumado/BA)</h3>
      <button type="button" class="btn-demo" @click="$emit('toggle-modo-demo')">
        {{ modoDemo ? 'Sair do modo demonstração' : 'Iniciar modo demonstração' }}
      </button>
      <strong v-if="modoDemo" class="aviso-demo-mapa">DADOS FICTÍCIOS — SIMULAÇÃO</strong>
      <div v-if="modoDemo" class="legenda">
        <span class="dot azul"></span> Viaturas fictícias
        <span class="dot roxo"></span> Assistida fictícia
        <span class="dot vermelho"></span> Agressor fictício
        <span class="dot raio"></span> Raio fictício de 18m
      </div>
      <div v-else class="legenda">
        <span class="dot azul"></span> Viaturas em Ronda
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
import { obterCenarioDemo } from '../utils/simulacaoDemo';

const props = defineProps({
  viaturas: { type: Array, default: () => [] },
  ocorrencias: { type: Array, default: () => [] },
  modoDemo: { type: Boolean, default: false }
});
defineEmits(['toggle-modo-demo']);

let map = null;
let camadaOcorrencias = null;
let camadaDemo = null;
let intervaloDemo = null;
let raioProtecaoDemo = null;
const marcadoresViaturas = new Map();
const marcadoresDemo = new Map();

onMounted(() => {
  map = L.map('mapa-atena').setView([-14.2039, -41.6653], 14);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors'
  }).addTo(map);
  camadaOcorrencias = L.layerGroup().addTo(map);
  camadaDemo = L.layerGroup().addTo(map);
  renderizar();
  atualizarIntervaloDemo();
});

onUnmounted(() => {
  if (intervaloDemo) clearInterval(intervaloDemo);
  if (map) map.remove();
  map = null;
  camadaOcorrencias = null;
  camadaDemo = null;
  raioProtecaoDemo = null;
  marcadoresViaturas.clear();
  marcadoresDemo.clear();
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
  if (!map || !camadaOcorrencias || !camadaDemo) return;

  if (props.modoDemo) {
    camadaOcorrencias.clearLayers();
    marcadoresViaturas.forEach((marcador) => marcador.remove());
    marcadoresViaturas.clear();

    const cenario = obterCenarioDemo();
    const itens = [
      ...cenario.viaturas.map((viatura) => ({ ...viatura, posicao: viatura.posicao, cor: '#2563eb' })),
      { ...cenario.assistida, cor: '#7c3aed' },
      { ...cenario.agressor, cor: '#dc2626' }
    ];
    const idsDemo = new Set();
    itens.forEach((item) => {
      idsDemo.add(item.id);
      let marcador = marcadoresDemo.get(item.id);
      if (!marcador) {
        marcador = L.circleMarker(item.posicao, {
          radius: item.id === cenario.assistida.id ? 9 : 8,
          color: item.cor,
          fillColor: item.cor,
          fillOpacity: 0.95
        }).addTo(camadaDemo).bindPopup('');
        marcadoresDemo.set(item.id, marcador);
      } else {
        marcador.setLatLng(item.posicao);
      }
      marcador.setPopupContent(`<strong>${item.prefixo || item.nome}</strong><br/>SIMULAÇÃO — posição fictícia`);
    });

    marcadoresDemo.forEach((marcador, id) => {
      if (!idsDemo.has(id)) {
        marcador.remove();
        marcadoresDemo.delete(id);
      }
    });
    if (!raioProtecaoDemo) {
      raioProtecaoDemo = L.circle(cenario.assistida.posicao, {
        radius: 18,
        color: '#7c3aed',
        fillColor: '#7c3aed',
        fillOpacity: 0.15,
        weight: 2
      }).addTo(camadaDemo).bindPopup('Raio fictício de proteção — simulação');
    } else {
      raioProtecaoDemo.setLatLng(cenario.assistida.posicao);
    }
    return;
  }

  camadaDemo.clearLayers();
  marcadoresDemo.clear();
  raioProtecaoDemo = null;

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

watch(() => [props.viaturas, props.ocorrencias, props.modoDemo], () => {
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
.raio { background: #c4b5fd; }
.laranja { background: #ea580c; }
#mapa-atena { height: 400px; width: 100%; border-radius: 8px; }
</style>
