<template>
  <div class="wrapper">
    <header class="topbar">
      <div>
        <h1>Patrulha Atena — Espaco da Mulher</h1>
        <span>Ola, {{ usuario?.nome }}</span>
      </div>
      <button class="btn-sair" @click="sair">Sair</button>
    </header>

    <!-- Acionamento de Emergencia -->
    <section class="card emergencia">
      <h2>Acionamento de Emergencia 24h</h2>
      <p>Sua localizacao sera enviada diretamente para a equipe da Ronda Maria da Penha em Brumado/BA.</p>
      <input v-model="bairro" placeholder="Seu bairro atual (ex: Centro, Sao Felix)" />
      <textarea v-model="descricao" placeholder="Descreva brevemente a situacao (opcional)..."></textarea>
      <button class="btn-panico" @click="acionarEmergencia">ACIONAR PATRULHA AGORA</button>
      <p v-if="feedback" class="feedback">{{ feedback }}</p>
    </section>

    <!-- Minhas Medidas Protetivas -->
    <section class="card">
      <h3>Minhas Medidas Protetivas Ativas</h3>
      <div v-if="medidas.length">
        <div v-for="m in medidas" :key="m.id" class="mp-item">
          <p><strong>Processo:</strong> {{ m.numeroProcesso }}</p>
          <p><strong>Agressor com Restricao:</strong> {{ m.nomeAgressor }}</p>
          <p><strong>Limite de Distanciamento:</strong> {{ m.raioRestricaoMetros }} metros</p>
          <p><strong>Validade:</strong> {{ m.dataValidade }}</p>
        </div>
      </div>
      <p v-else>Nenhuma medida protetiva ativa vinculada no momento.</p>
    </section>

    <!-- Canal de Comunicacao -->
    <section class="card">
      <h3>Canal de Comunicacao com a Ronda</h3>
      <div class="chat-lista">
        <div v-for="m in mensagens" :key="m.id" class="msg" :class="{ minha: m.remetente?.perfil === 'VITIMA' }">
          <strong>{{ m.remetente?.nome }}:</strong> {{ m.conteudo }}
        </div>
      </div>
      <form class="chat-form" @submit.prevent="enviarMensagem">
        <input v-model="texto" placeholder="Envie uma mensagem ou duvida para a equipe..." required />
        <button type="submit">Enviar</button>
      </form>
    </section>

    <!-- Orientacoes -->
    <section class="card">
      <h3>Orientacoes e Canais de Apoio</h3>
      <ul>
        <li><strong>Policia Militar (Emergencia):</strong> Ligue <strong>190</strong></li>
        <li><strong>Central de Atendimento a Mulher:</strong> Ligue <strong>180</strong> (24h, gratuito e sigiloso)</li>
        <li><strong>Descumprimento de Medida Protetiva:</strong> A aproximacao do agressor abaixo do limite judicial configura crime previsto na Lei Maria da Penha.</li>
      </ul>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';

const router = useRouter();
const usuario = ref(JSON.parse(localStorage.getItem('usuario') || 'null'));
const bairro = ref('Brumado - BA');
const descricao = ref('');
const feedback = ref('');
const medidas = ref([]);
const mensagens = ref([]);
const texto = ref('');

const carregarDados = async () => {
  if (!usuario.value?.id) return;
  const [rMed, rMsg] = await Promise.all([
    api.get(`/medidas/vitima/${usuario.value.id}`),
    api.get(`/mensagens/vitima/${usuario.value.id}`)
  ]);
  medidas.value = rMed.data;
  mensagens.value = rMsg.data;
};

const acionarEmergencia = () => {
  const enviar = async (lat, lng) => {
    await api.post('/ocorrencias', {
      titulo: 'Acionamento via Espaco da Mulher',
      descricao: descricao.value || 'Pedido de apoio emergencial da assistida.',
      bairro: bairro.value,
      latitude: lat,
      longitude: lng,
      vitimaId: usuario.value?.id
    });
    feedback.value = 'Alerta enviado com sucesso! A Ronda Maria da Penha foi notificada.';
    descricao.value = '';
  };

  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      (pos) => enviar(pos.coords.latitude, pos.coords.longitude),
      () => enviar(-14.2055, -41.6670)
    );
  } else {
    enviar(-14.2055, -41.6670);
  }
};

const enviarMensagem = async () => {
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
.wrapper { max-width: 780px; margin: auto; padding: 20px; }
.topbar { display: flex; justify-content: space-between; align-items: center; background: #6d28d9; color: #fff; padding: 18px 24px; border-radius: 10px; margin-bottom: 20px; }
.topbar h1 { margin: 0; font-size: 20px; }
.btn-sair { background: rgba(255,255,255,0.2); color: #fff; border: none; padding: 8px 14px; border-radius: 6px; cursor: pointer; }
.card { background: #fff; padding: 20px; border-radius: 10px; box-shadow: 0 2px 6px rgba(0,0,0,0.05); margin-bottom: 20px; }
.emergencia { background: #fff1f2; border: 1px solid #fecdd3; }
.emergencia h2 { margin-top: 0; color: #be123c; }
.emergencia input, .emergencia textarea { width: 100%; padding: 10px; border: 1px solid #fda4af; border-radius: 6px; margin-bottom: 10px; }
.btn-panico { width: 100%; padding: 15px; background: #e11d48; color: #fff; border: none; border-radius: 8px; font-weight: bold; font-size: 16px; cursor: pointer; }
.feedback { color: #065f46; font-weight: bold; margin-top: 10px; }
.mp-item { background: #f8fafc; padding: 12px; border-left: 4px solid #6d28d9; border-radius: 4px; margin-bottom: 10px; }
.chat-lista { max-height: 240px; overflow-y: auto; margin-bottom: 12px; }
.msg { padding: 8px 12px; background: #f1f5f9; border-radius: 8px; margin-bottom: 6px; }
.msg.minha { background: #ede9fe; }
.chat-form { display: flex; gap: 8px; }
.chat-form input { flex: 1; padding: 10px; border: 1px solid #cbd5e1; border-radius: 6px; }
.chat-form button { background: #6d28d9; color: #fff; border: none; padding: 10px 16px; border-radius: 6px; cursor: pointer; font-weight: bold; }
</style>
