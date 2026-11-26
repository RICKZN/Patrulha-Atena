<template>
  <div class="mapa-wrapper">
    <div class="mapa-header">
      <h3>Georreferenciamento de Rondas e Ocorrencias (OpenStreetMap — Brumado/BA)</h3>
      <div class="legenda">
        <span class="dot azul"></span> Viaturas em Ronda
        <span class="dot vermelho"></span> Risco Critico (Medida Ativa)
        <span class="dot laranja"></span> Ocorrencia Comum
      </div>
    </div>
    <div id="mapa-atena"></div>
  </div>
</template>

<script setup>
import { onMounted, watch } from 'vue';
import L from 'leaflet';

const props = defineProps({
  viaturas: { type: Array, default: () => [] },
  ocorrencias: { type: Array, default: () => [] }
});

let map = null;
let camadaMarcadores = null;

onMounted(() => {
  map = L.map('mapa-atena').setView([-14.2039, -41.6653], 14);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors'
  }).addTo(map);
  camadaMarcadores = L.layerGroup().addTo(map);
  renderizar();
});

const renderizar = () => {
  if (!camadaMarcadores) return;
  camadaMarcadores.clearLayers();

  // Viaturas
  props.viaturas.forEach((v) => {
    if (v.latitudeAtual && v.longitudeAtual) {
      L.circleMarker([v.latitudeAtual, v.longitudeAtual], {
        radius: 10,
        color: '#1d4ed8',
        fillColor: '#3b82f6',
        fillOpacity: 0.9
      })
        .addTo(camadaMarcadores)
        .bindPopup(
          `<b>Viatura ${v.prefixo}</b><br>Area: ${v.areaCobertura}<br>Equipe: ${v.policiaisResponsaveis}<br>Status: ${v.emRonda ? 'Em Ronda' : 'Base'}`
        );
    }
  });

  // Ocorrencias (usando CoordenadasGeo do backend com.ifba.tide)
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
        .addTo(camadaMarcadores)
        .bindPopup(
          `<b>Ocorrencia #${o.id} - ${o.titulo || ''}</b><br>` +
          `Bairro: ${o.bairro}<br>${o.descricao}<br>` +
          `<strong style="color:${critico ? '#dc2626' : '#334155'}">` +
          `Medida Protetiva: ${critico ? 'SIM (URGENTE)' : 'NAO'}</strong>`
        );
    }
  });
};

watch(() => [props.viaturas, props.ocorrencias], renderizar, { deep: true });
</script>

<style scoped>
.mapa-wrapper { background: #fff; padding: 16px; border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); margin-bottom: 20px; }
.mapa-header { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; margin-bottom: 12px; gap: 10px; }
.mapa-header h3 { margin: 0; font-size: 16px; }
.legenda { display: flex; gap: 14px; font-size: 13px; align-items: center; color: #475569; }
.dot { width: 11px; height: 11px; border-radius: 50%; display: inline-block; margin-right: 4px; }
.azul { background: #3b82f6; }
.vermelho { background: #dc2626; }
.laranja { background: #ea580c; }
#mapa-atena { height: 400px; width: 100%; border-radius: 8px; }
</style>
