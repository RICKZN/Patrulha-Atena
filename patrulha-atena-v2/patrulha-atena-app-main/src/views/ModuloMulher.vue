<template>
  <div class="wrapper">
    <header class="topbar">
      <div class="topbar-info">
        <h1>Patrulha Atena</h1>
        <span>Olá, {{ usuario?.nome }}</span>
      </div>
      <button type="button" class="btn-sair" @click="sair">Sair</button>
    </header>

    <!-- Acionamento de Emergência -->
    <section class="card emergencia">
      <div class="emergencia-header">
        <h2>Emergência 24h</h2>
        <span class="gps-tag">📍 GPS Ativo</span>
      </div>
      <p>Sua localização exata será enviada para a equipe da Ronda Maria da Penha em Brumado/BA.</p>

      <input
        v-model="bairro"
        placeholder="Seu bairro atual (ex: Centro, São Félix)"
      />
      <textarea
        v-model="descricao"
        rows="2"
        placeholder="Descreva brevemente a situação (opcional)..."
      ></textarea>

      <button
        type="button"
        class="btn-panico"
        :disabled="enviandoSos"
        @click="acionarEmergencia"
      >
        {{ enviandoSos ? 'LOCALIZANDO E ENVIANDO...' : '🚨 ACIONAR PATRULHA AGORA' }}
      </button>

      <p v-if="feedback" class="feedback">{{ feedback }}</p>
    </section>

    <!-- Discagem Rápida no Celular -->
    <section class="quick-calls">
      <a href="tel:190" class="call-btn pm">
        <strong>Ligar 190</strong>
        <span>Polícia Militar</span>
      </a>
      <a href="tel:180" class="call-btn central">
        <strong>Ligar 180</strong>
        <span>Central da Mulher</span>
      </a>
    </section>

    <!-- Minhas Medidas Protetivas -->
    <section class="card">
      <h3>Minhas Medidas Protetivas Ativas</h3>
      <div v-if="medidas.length" class="mp-lista">
        <div v-for="m in medidas" :key="m.id" class="mp-item">
          <div class="mp-topo">
            <strong>Processo {{ m.numeroProcesso }}</strong>
            <span class="mp-raio">{{ m.raioRestricaoMetros }}m</span>
          </div>
          <p><strong>Agressor:</strong> {{ m.nomeAgressor }}</p>
          <p><strong>Validade:</strong> {{ m.dataValidade }}</p>
<p :style="{ color: calcularTempoRestante(m.dataValidade).expirada ? '#dc2626' : '#6d28d9', fontWeight: '600' }">
  Tempo restante: {{ calcularTempoRestante(m.dataValidade).texto }}
</p>
        </div>
      </div>
      <p v-else class="vazio">Nenhuma medida protetiva ativa vinculada no momento.</p>
    </section>

    <!-- Canal de Comunicação -->
    <section class="card">
      <h3>Canal com a Ronda</h3>
      <div class="chat-lista" ref="chatBox">
        <div
          v-for="m in mensagens"
          :key="m.id"
          class="msg"
          :class="{ minha: m.remetente?.perfil === 'VITIMA' }"
        >
          <small>{{ m.remetente?.nome }}</small>
          <div>{{ m.conteudo }}</div>
        </div>
        <p v-if="!mensagens.length" class="vazio">Nenhuma mensagem ainda.</p>
      </div>
      <form class="chat-form" @submit.prevent="enviarMensagem">
        <input
          v-model="texto"
          placeholder="Escreva para a equipe..."
          required
        />
        <button type="submit">Enviar</button>
      </form>
    </section>

    <!-- Orientações -->
    <section class="card">
      <h3>Orientações Importantes</h3>
      <ul class="lista-info">
        <li><strong>Descumprimento de Medida:</strong> A aproximação do agressor abaixo do limite judicial é crime (Lei Maria da Penha).</li>
        <li><strong>Atendimento 180:</strong> Gratuito, 24h e sigiloso em todo o Brasil.</li>
      </ul>
    </section>
  </div>
  <div class="card-mapa-mulher">
  <div class="mapa-header">
    <h3>Georreferenciamento — Rondas Ativas (Raio de 18m)</h3>
    <button type="button" class="btn-atualizar-mapa" @click="atualizarRondasNoMapa" :disabled="modoDemo">
      Atualizar viaturas
    </button>
    <button type="button" class="btn-atualizar-mapa" @click="alternarModoDemo">
      {{ modoDemo ? 'Encerrar simulação' : 'Simular mapa' }}
    </button>
    <button type="button" class="btn-atualizar-mapa" @click="alternarGpsMulher" :disabled="modoDemo">
      {{ gpsMulherAtivo ? 'Pausar meu GPS' : 'Ativar meu GPS ao vivo' }}
    </button>
  </div>
  <p class="mapa-status">
    <strong v-if="modoDemo" class="aviso-demo-mulher">DADOS FICTÍCIOS — SIMULAÇÃO</strong>
    <span v-else>GPS: <strong>{{ statusGps }}</strong></span> | Rondas ativas na cidade: <strong>{{ totalRondasAtivas }}</strong> |
    Viaturas no seu raio de 18m: <strong>{{ rondasNoRaio18m }}</strong>
  </p>
  <div ref="mapaMulherRef" class="mapa-container-mulher"></div>
</div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { obterCenarioDemo } from '../utils/simulacaoDemo';

const mapaMulherRef = ref(null);
let mapaMulher = null;
let camadaDinamica = null;
let marcadorMulher = null;
let raioProtecao = null;
let watcherGpsMulher = null;
let intervaloRondas = null;
let intervaloDemoMulher = null;
const gpsMulherAtivo = ref(false);
const modoDemo = ref(false);
const marcadoresViaturas = new Map();
let marcadorAgressorDemo = null;
const rondasNoRaio18m = ref(0);
const totalRondasAtivas = ref(0);
const statusGps = ref('GPS desligado');

// Coordenada padrão de Brumado enquanto o dispositivo ainda não informa o GPS.
const posicaoMulher = ref([-14.2134, -41.6653]);

const alternarModoDemo = () => {
  modoDemo.value = !modoDemo.value;
  if (modoDemo.value) {
    if (watcherGpsMulher !== null && navigator.geolocation) navigator.geolocation.clearWatch(watcherGpsMulher);
    watcherGpsMulher = null;
    gpsMulherAtivo.value = false;
    statusGps.value = 'GPS desligado';
  } else {
    marcadoresViaturas.forEach((marcador, id) => {
      if (String(id).startsWith('DEMO-')) {
        marcador.remove();
        marcadoresViaturas.delete(id);
      }
    });
    posicaoMulher.value = [-14.2134, -41.6653];
    marcadorMulher.setLatLng(posicaoMulher.value);
    raioProtecao.setLatLng(posicaoMulher.value);
    marcadorMulher.setPopupContent('<strong>Sua localização atual</strong>');
    raioProtecao.setPopupContent('Raio de monitoramento ativo (18m)');
    mapaMulher.setView(posicaoMulher.value, 18);
  }
  if (modoDemo.value && !intervaloDemoMulher) {
    intervaloDemoMulher = setInterval(atualizarRondasNoMapa, 1200);
  } else if (!modoDemo.value && intervaloDemoMulher) {
    clearInterval(intervaloDemoMulher);
    intervaloDemoMulher = null;
  }
  atualizarRondasNoMapa();
};

const alternarGpsMulher = () => {
  if (gpsMulherAtivo.value) {
    if (watcherGpsMulher !== null && navigator.geolocation) navigator.geolocation.clearWatch(watcherGpsMulher);
    watcherGpsMulher = null;
    gpsMulherAtivo.value = false;
    statusGps.value = 'Pausado; usando a última posição do aparelho';
    return;
  }
  if (!navigator.geolocation) {
    statusGps.value = 'GPS indisponível; usando Brumado como referência';
    return;
  }

  statusGps.value = 'Aguardando autorização do GPS...';
  gpsMulherAtivo.value = true;
  watcherGpsMulher = navigator.geolocation.watchPosition((posicao) => {
    posicaoMulher.value = [posicao.coords.latitude, posicao.coords.longitude];
    statusGps.value = 'Ao vivo';
    marcadorMulher.setLatLng(posicaoMulher.value);
    raioProtecao.setLatLng(posicaoMulher.value);
    mapaMulher.panTo(posicaoMulher.value, { animate: true });
    atualizarRondasNoMapa();
  }, (erro) => {
    if (erro.code === 1) {
      if (watcherGpsMulher !== null) navigator.geolocation.clearWatch(watcherGpsMulher);
      gpsMulherAtivo.value = false;
      watcherGpsMulher = null;
      statusGps.value = 'Permissão negada; usando Brumado como referência';
    } else {
      statusGps.value = 'GPS temporariamente indisponível; tentando novamente';
    }
  }, { enableHighAccuracy: true, maximumAge: 3000, timeout: 15000 });
};

const atualizarRondasNoMapa = async () => {
  if (!mapaMulher || !camadaDinamica) return;
  if (modoDemo.value) {
    const cenario = obterCenarioDemo();
    posicaoMulher.value = cenario.assistida.posicao;
    marcadorMulher.setLatLng(posicaoMulher.value);
    marcadorMulher.setPopupContent('<strong>Assistida fictícia</strong><br/>SIMULAÇÃO — posição fictícia');
    raioProtecao.setLatLng(posicaoMulher.value);
    raioProtecao.setPopupContent('Raio fictício de proteção — simulação');
    mapaMulher.panTo(posicaoMulher.value, { animate: true });
    const [latDemo, lngDemo] = posicaoMulher.value;
    const idsDemo = new Set();
    let dentroDoRaioDemo = 0;

    cenario.viaturas.forEach((viatura) => {
      const [vLat, vLng] = viatura.posicao;
      const distancia = mapaMulher.distance([latDemo, lngDemo], [vLat, vLng]);
      if (distancia <= 18) dentroDoRaioDemo++;
      const id = viatura.id;
      idsDemo.add(id);
      let marcador = marcadoresViaturas.get(id);
      if (!marcador) {
        marcador = L.circleMarker([vLat, vLng], { radius: 8, color: '#1d4ed8', fillColor: '#3b82f6', fillOpacity: 1 })
          .addTo(camadaDinamica).bindPopup('');
        marcadoresViaturas.set(id, marcador);
      } else {
        marcador.setLatLng([vLat, vLng]);
      }
      marcador.setPopupContent(`<strong>${viatura.prefixo}</strong><br/>SIMULAÇÃO — posição fictícia`);
    });
    marcadoresViaturas.forEach((marcador, id) => {
      if (!idsDemo.has(id)) {
        marcador.remove();
        marcadoresViaturas.delete(id);
      }
    });

    const [aLat, aLng] = cenario.agressor.posicao;
    if (!marcadorAgressorDemo) {
      marcadorAgressorDemo = L.circleMarker([aLat, aLng], { radius: 8, color: '#b91c1c', fillColor: '#ef4444', fillOpacity: 1 })
        .addTo(camadaDinamica).bindPopup('');
    } else {
      marcadorAgressorDemo.setLatLng([aLat, aLng]);
    }
    marcadorAgressorDemo.setPopupContent('<strong>Agressor fictício</strong><br/>SIMULAÇÃO — posição fictícia');
    totalRondasAtivas.value = cenario.viaturas.length;
    rondasNoRaio18m.value = dentroDoRaioDemo;
    return;
  }
  if (marcadorAgressorDemo) {
    marcadorAgressorDemo.remove();
    marcadorAgressorDemo = null;
  }
  const [lat, lng] = posicaoMulher.value;

  try {
    const { data: viaturas } = await api.get('/viaturas/posicoes');
    const ativas = (viaturas || []).filter((viatura) => viatura.emRonda);
    totalRondasAtivas.value = ativas.length;
    let dentroDoRaio = 0;
    const idsVisiveis = new Set();

    ativas.forEach((viatura) => {
      const vLat = Number(viatura.latitudeAtual);
      const vLng = Number(viatura.longitudeAtual);
      if (viatura.latitudeAtual == null || viatura.longitudeAtual == null || !Number.isFinite(vLat) || !Number.isFinite(vLng)) return;

      const distancia = mapaMulher.distance([lat, lng], [vLat, vLng]);
      if (distancia <= 18) dentroDoRaio++;

      const id = String(viatura.id);
      idsVisiveis.add(id);
      let marcador = marcadoresViaturas.get(id);
      if (!marcador) {
        marcador = L.circleMarker([vLat, vLng], {
          radius: 8,
          color: '#1d4ed8',
          fillColor: '#3b82f6',
          fillOpacity: 1
        }).addTo(camadaDinamica).bindPopup('');
        marcadoresViaturas.set(id, marcador);
      } else {
        marcador.setLatLng([vLat, vLng]);
      }
      marcador.setPopupContent(
        `<strong>Viatura ${viatura.prefixo}</strong><br/>Área: ${viatura.areaCobertura || 'Brumado'}<br/>Distância: ${Math.round(distancia)}m<br/>Última atualização: ${viatura.ultimaAtualizacao ? new Date(viatura.ultimaAtualizacao).toLocaleTimeString('pt-BR') : '—'}`
      );
    });

    marcadoresViaturas.forEach((marcador, id) => {
      if (!idsVisiveis.has(id)) {
        marcador.remove();
        marcadoresViaturas.delete(id);
      }
    });
    rondasNoRaio18m.value = dentroDoRaio;
  } catch (erro) {
    console.error('Erro ao carregar posições das rondas:', erro);
  }
};

const inicializarMapaMulher = () => {
  if (!mapaMulherRef.value || mapaMulher) return;
  mapaMulher = L.map(mapaMulherRef.value).setView(posicaoMulher.value, 18);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors',
    maxZoom: 19
  }).addTo(mapaMulher);

  camadaDinamica = L.layerGroup().addTo(mapaMulher);
  marcadorMulher = L.circleMarker(posicaoMulher.value, {
    radius: 8,
    color: '#6d28d9',
    fillColor: '#8b5cf6',
    fillOpacity: 1
  }).bindPopup('<strong>Sua localização atual</strong>').addTo(camadaDinamica);
  raioProtecao = L.circle(posicaoMulher.value, {
    radius: 18,
    color: '#7c3aed',
    fillColor: '#7c3aed',
    fillOpacity: 0.15,
    weight: 2
  }).bindPopup('Raio de monitoramento ativo (18m)').addTo(camadaDinamica);

  atualizarRondasNoMapa();
};

onMounted(() => {
  inicializarMapaMulher();
  intervaloRondas = setInterval(atualizarRondasNoMapa, 5000);
});

const router = useRouter();
const usuario = ref(JSON.parse(localStorage.getItem('usuario') || 'null'));
const bairro = ref('Brumado - BA');
const descricao = ref('');
const feedback = ref('');
const enviandoSos = ref(false);
const medidas = ref([]);
const mensagens = ref([]);
const texto = ref('');
const chatBox = ref(null);

const rolarChat = async () => {
  await nextTick();
  if (chatBox.value) {
    chatBox.value.scrollTop = chatBox.value.scrollHeight;
  }
};

const carregarDados = async () => {
  if (!usuario.value?.id) return;
  const [rMed, rMsg] = await Promise.all([
    api.get(`/medidas/vitima/${usuario.value.id}`),
    api.get(`/mensagens/vitima/${usuario.value.id}`)
  ]);
  medidas.value = rMed.data;
  mensagens.value = rMsg.data;
  rolarChat();
};

const agora = ref(Date.now());
let timerValidade = null;

onMounted(() => {
  timerValidade = setInterval(() => {
    agora.value = Date.now();
  }, 1000);
});

onUnmounted(() => {
  if (timerValidade) clearInterval(timerValidade);
  if (intervaloRondas) clearInterval(intervaloRondas);
  if (intervaloDemoMulher) clearInterval(intervaloDemoMulher);
  if (watcherGpsMulher !== null && navigator.geolocation) navigator.geolocation.clearWatch(watcherGpsMulher);
  watcherGpsMulher = null;
  gpsMulherAtivo.value = false;
  if (mapaMulher) mapaMulher.remove();
  mapaMulher = null;
});

const calcularTempoRestante = (dataValidade) => {
  if (!dataValidade) return { texto: 'Sem validade definida', expirada: false };

  // Considera válida até 23:59:59 da data informada
  const limite = new Date(`${dataValidade}T23:59:59`).getTime();
  const diff = limite - agora.value;

  if (diff <= 0) {
    return { texto: 'EXPIRADA', expirada: true };
  }

  const dias = Math.floor(diff / (1000 * 60 * 60 * 24));
  const horas = Math.floor((diff / (1000 * 60 * 60)) % 24);
  const minutos = Math.floor((diff / 1000 / 60) % 60);
  const segundos = Math.floor((diff / 1000) % 60);

  const pad = (n) => String(n).padStart(2, '0');
  return {
    texto: `${dias}d ${pad(horas)}h ${pad(minutos)}m ${pad(segundos)}s`,
    expirada: false
  };
};

const acionarEmergencia = () => {
  if (enviandoSos.value) return;
  enviandoSos.value = true;
  feedback.value = '';

  const enviar = async (lat, lng) => {
    try {
      await api.post('/ocorrencias', {
        titulo: 'Acionamento via Espaco da Mulher',
        descricao: descricao.value || 'Pedido de apoio emergencial da assistida.',
        bairro: bairro.value,
        latitude: lat,
        longitude: lng,
        vitimaId: usuario.value?.id
      });
      feedback.value = 'Alerta enviado! A Ronda Maria da Penha já recebeu sua localização.';
      descricao.value = '';
    } catch {
      feedback.value = 'Falha ao enviar pela rede. Ligue 190 imediatamente.';
    } finally {
      enviandoSos.value = false;
    }
  };

  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      (pos) => enviar(pos.coords.latitude, pos.coords.longitude),
      () => enviar(-14.2055, -41.6670),
      { enableHighAccuracy: true, timeout: 7000, maximumAge: 0 }
    );
  } else {
    enviar(-14.2055, -41.6670);
  }
};

const enviarMensagem = async () => {
  if (!texto.value.trim()) return;
  await api.post('/mensagens', { vitimaId: usuario.value.id, conteudo: texto.value });
  texto.value = '';
  await carregarDados();
};

const sair = () => {
  localStorage.clear();
  router.push('/');
};

onMounted(carregarDados);
</script>

<style scoped>
  .card-mapa-mulher {
  background: #ffffff;
  border-radius: 14px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.mapa-header {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.mapa-status {
  font-size: 0.9rem;
  color: #4b5563;
  margin-bottom: 10px;
}

.mapa-container-mulher {
  width: 100%;
  height: 280px;
  border-radius: 10px;
  z-index: 1;
}

.btn-atualizar-mapa {
  background-color: #6d28d9;
  color: #fff;
  border: none;
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
}

.aviso-demo-mulher {
  color: #b91c1c;
}

.btn-atualizar-mapa:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}
.wrapper {
  max-width: 720px;
  margin: auto;
  padding: 12px 14px 28px;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #6d28d9;
  color: #fff;
  padding: 14px 18px;
  border-radius: 14px;
  margin-bottom: 14px;
}

.topbar h1 {
  margin: 0;
  font-size: 18px;
}

.topbar span {
  font-size: 13px;
  opacity: 0.9;
}

.btn-sair {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  border: none;
  padding: 8px 14px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
}

.card {
  background: #fff;
  padding: 16px;
  border-radius: 14px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-bottom: 14px;
}

.card h3 {
  margin: 0 0 12px;
  font-size: 16px;
  color: #1e293b;
}

.emergencia {
  background: #fff1f2;
  border: 1.5px solid #fda4af;
}

.emergencia-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.emergencia h2 {
  margin: 0;
  font-size: 18px;
  color: #be123c;
}

.gps-tag {
  background: #ffe4e6;
  color: #be123c;
  font-size: 12px;
  font-weight: 700;
  padding: 4px 8px;
  border-radius: 999px;
}

.emergencia p {
  font-size: 13px;
  color: #881337;
  margin: 0 0 12px;
}

.emergencia input,
.emergencia textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #fda4af;
  border-radius: 10px;
  margin-bottom: 10px;
  font-size: 16px;
  background: #fff;
}

.btn-panico {
  width: 100%;
  min-height: 64px;
  padding: 16px;
  background: #e11d48;
  color: #fff;
  border: none;
  border-radius: 12px;
  font-weight: 800;
  font-size: 17px;
  letter-spacing: 0.4px;
  box-shadow: 0 6px 16px rgba(225, 29, 72, 0.35);
  cursor: pointer;
}

.btn-panico:active:not(:disabled) {
  transform: scale(0.98);
  background: #be123c;
}

.btn-panico:disabled {
  opacity: 0.7;
}

.feedback {
  background: #ecfdf5;
  color: #065f46;
  border: 1px solid #a7f3d0;
  padding: 10px 12px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 13px;
  margin-top: 12px !important;
}

.quick-calls {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-bottom: 14px;
}

.call-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 12px;
  border-radius: 12px;
  text-decoration: none;
  color: #fff;
  text-align: center;
}

.call-btn.pm {
  background: #1e3a8a;
}

.call-btn.central {
  background: #5b21b6;
}

.call-btn strong {
  font-size: 16px;
}

.call-btn span {
  font-size: 12px;
  opacity: 0.9;
}

.mp-item {
  background: #f8fafc;
  padding: 12px;
  border-left: 4px solid #6d28d9;
  border-radius: 8px;
  margin-bottom: 10px;
}

.mp-topo {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.mp-raio {
  background: #ede9fe;
  color: #5b21b6;
  font-weight: 700;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 999px;
}

.mp-item p {
  margin: 4px 0;
  font-size: 14px;
}

.chat-lista {
  max-height: 240px;
  overflow-y: auto;
  margin-bottom: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.msg {
  padding: 10px 12px;
  background: #f1f5f9;
  border-radius: 12px;
  max-width: 85%;
  align-self: flex-start;
  font-size: 14px;
}

.msg small {
  display: block;
  font-size: 11px;
  font-weight: 700;
  color: #475569;
  margin-bottom: 2px;
}

.msg.minha {
  background: #ede9fe;
  align-self: flex-end;
}

.chat-form {
  display: flex;
  gap: 8px;
}

.chat-form input {
  flex: 1;
  padding: 11px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  font-size: 16px;
}

.chat-form button {
  background: #6d28d9;
  color: #fff;
  border: none;
  padding: 0 16px;
  border-radius: 10px;
  cursor: pointer;
  font-weight: 700;
}

.lista-info {
  padding-left: 18px;
  margin: 0;
  font-size: 13px;
  color: #334155;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.vazio {
  font-size: 13px;
  color: #64748b;
  margin: 0;
}
</style>
