<template>
  <div class="layout">
    <aside class="sidebar">
      <h2>Patrulha Atena</h2>
      <p class="role">Modulo Policia Militar</p>
      <nav>
        <button :class="{ active: aba === 'mapa' }" @click="aba = 'mapa'">Mapa e Ocorrencias</button>
        <button :class="{ active: aba === 'medidas' }" @click="aba = 'medidas'">Medidas Protetivas</button>
        <button :class="{ active: aba === 'viaturas' }" @click="aba = 'viaturas'">Viaturas e Rondas</button>
        <button :class="{ active: aba === 'clientes' }" @click="aba = 'clientes'">Mulheres Assistidas</button>
        <button :class="{ active: aba === 'chat' }" @click="aba = 'chat'">Canal de Comunicacao</button>
        <button :class="{ active: aba === 'relatorios' }" @click="aba = 'relatorios'">Relatorios e Logs</button>
      </nav>
      <button class="btn-sair" @click="sair">Encerrar Sessao</button>
    </aside>

    <main class="content">
      <header class="header">
        <div>
          <h1>Painel Operacional — Ronda Maria da Penha</h1>
          <small>Agente: {{ usuario?.nome }} | Brumado - BA</small>
        </div>
        <div class="notificacoes-badge" v-if="naoLidas > 0">
          {{ naoLidas }} alerta(s) pendente(s)
        </div>
      </header>

      <!-- Cards de Resumo -->
      <div v-if="relatorio" class="kpis">
        <div class="kpi"><span>Ocorrencias</span><strong>{{ relatorio.totalOcorrencias }}</strong></div>
        <div class="kpi critico"><span>Com Medida Ativa</span><strong>{{ relatorio.ocorrenciasComMedidaAtiva }}</strong></div>
        <div class="kpi"><span>Viaturas em Ronda</span><strong>{{ relatorio.viaturasEmRonda }}</strong></div>
        <div class="kpi"><span>Medidas Vigentes</span><strong>{{ relatorio.medidasProtetivasAtivas }}</strong></div>
      </div>

      <!-- ABA 1: MAPA E OCORRENCIAS -->
      <div v-if="aba === 'mapa'">
        <MapaOcorrencias :viaturas="viaturas" :ocorrencias="ocorrencias" />

        <div class="card">
          <h3>Notificacoes Internas Recentes</h3>
          <div v-for="n in notificacoes" :key="n.id" class="notif-item" :class="{ alerta: n.tipo === 'ALERTA_MEDIDA' }">
            <div>
              <strong>{{ n.titulo }}</strong>
              <p>{{ n.mensagem }}</p>
            </div>
            <button v-if="!n.lida" @click="marcarLida(n.id)">Marcar lida</button>
          </div>
        </div>

        <div class="card">
          <h3>Central de Ocorrencias</h3>
          <table>
            <thead>
              <tr>
                <th>ID</th><th>Assistida</th><th>Bairro</th><th>Descricao</th><th>Medida Protetiva</th><th>Status</th><th>Acao</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="o in ocorrencias" :key="o.id" :class="{ 'tr-critico': o.possuiMedidaProtetivaAtiva }">
                <td>#{{ o.id }}</td>
                <td>{{ o.vitima?.nome || 'N/A' }}</td>
                <td>{{ o.bairro }}</td>
                <td>{{ o.descricao }}</td>
                <td>
                  <span v-if="o.possuiMedidaProtetivaAtiva" class="badge-danger">SIM — URGENTE</span>
                  <span v-else class="badge-ok">Nao consta</span>
                </td>
                <td>{{ o.status }}</td>
                <td>
                  <button v-if="o.status === 'ABERTA'" class="btn-sm" @click="mudarStatus(o.id, 'EM_ATENDIMENTO')">Despachar</button>
                  <button v-if="o.status === 'EM_ATENDIMENTO'" class="btn-sm verde" @click="mudarStatus(o.id, 'CONCLUIDA')">Concluir</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- ABA 2: MEDIDAS PROTETIVAS -->
      <div v-if="aba === 'medidas'" class="card">
        <h3>Gerenciamento de Medidas Protetivas</h3>
        <form class="form-grid" @submit.prevent="salvarMedida">
          <input v-model="novaMedida.numeroProcesso" placeholder="Numero do Processo" required />
          <input v-model="novaMedida.nomeAgressor" placeholder="Nome do Agressor" required />
          <input v-model="novaMedida.cpfAgressor" placeholder="CPF do Agressor" />
          <input v-model.number="novaMedida.raioRestricaoMetros" type="number" placeholder="Raio (metros)" required />
          <select v-model="novaMedida.vitimaId" required>
            <option disabled value="">Selecione a Vitima</option>
            <option v-for="v in vitimas" :key="v.id" :value="v.id">{{ v.nome }}</option>
          </select>
          <button type="submit" class="btn-primary">Cadastrar Medida</button>
        </form>

        <table>
          <thead><tr><th>Processo</th><th>Vitima</th><th>Agressor</th><th>Raio</th><th>Status</th></tr></thead>
          <tbody>
            <tr v-for="m in medidas" :key="m.id">
              <td>{{ m.numeroProcesso }}</td>
              <td>{{ m.vitima?.nome }}</td>
              <td>{{ m.nomeAgressor }}</td>
              <td>{{ m.raioRestricaoMetros }}m</td>
              <td>{{ m.ativa ? 'VIGENTE' : 'ENCERRADA' }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- ABA 3: VIATURAS E FILTRO POR LOCALIZACAO -->
      <div v-if="aba === 'viaturas'" class="card">
        <h3>Viaturas e Corpos Policiais</h3>
        <div class="filtro-bar">
          <input v-model="filtroArea" placeholder="Filtrar patrulhamento por bairro / area de cobertura..." @input="buscarViaturas" />
        </div>

        <form class="form-grid" @submit.prevent="salvarViatura">
          <input v-model="novaViatura.prefixo" placeholder="Prefixo (ex: RMP-03)" required />
          <input v-model="novaViatura.placa" placeholder="Placa" required />
          <input v-model="novaViatura.policiaisResponsaveis" placeholder="Policiais Responsaveis" required />
          <input v-model="novaViatura.areaCobertura" placeholder="Area de Cobertura (Brumado)" required />
          <button type="submit" class="btn-primary">Registrar Viatura</button>
        </form>

        <table>
          <thead><tr><th>Prefixo</th><th>Placa</th><th>Policiais</th><th>Area de Cobertura</th><th>Status</th></tr></thead>
          <tbody>
            <tr v-for="v in viaturas" :key="v.id">
              <td><strong>{{ v.prefixo }}</strong></td>
              <td>{{ v.placa }}</td>
              <td>{{ v.policiaisResponsaveis }}</td>
              <td>{{ v.areaCobertura }}</td>
              <td>{{ v.emRonda ? 'EM RONDA' : 'INATIVA' }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- ABA 4: CADASTRO DE MULHERES ASSISTIDAS -->
      <div v-if="aba === 'clientes'" class="card">
        <h3>Cadastro de Mulheres Assistidas</h3>
        <form class="form-grid" @submit.prevent="salvarVitima">
          <input v-model="novaVitima.nome" placeholder="Nome Completo" required />
          <input v-model="novaVitima.email" type="email" placeholder="E-mail" required />
          <input v-model="novaVitima.telefone" placeholder="Telefone" required />
          <input v-model="novaVitima.endereco" placeholder="Endereco (Brumado/BA)" required />
          <button type="submit" class="btn-primary">Cadastrar Assistida</button>
        </form>

        <table>
          <thead><tr><th>Nome</th><th>E-mail</th><th>Telefone</th><th>Endereco</th></tr></thead>
          <tbody>
            <tr v-for="v in vitimas" :key="v.id">
              <td>{{ v.nome }}</td><td>{{ v.email }}</td><td>{{ v.telefone }}</td><td>{{ v.endereco }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- ABA 5: CANAL DE COMUNICACAO -->
      <div v-if="aba === 'chat'" class="card">
        <h3>Canal de Comunicacao com Assistidas</h3>
        <select v-model="vitimaChatId" @change="carregarMensagens" style="margin-bottom: 12px; padding: 8px;">
          <option disabled value="">Selecione a Assistida</option>
          <option v-for="v in vitimas" :key="v.id" :value="v.id">{{ v.nome }}</option>
        </select>

        <div class="chat-box" v-if="vitimaChatId">
          <div v-for="m in mensagens" :key="m.id" class="msg" :class="{ minha: m.remetente?.perfil === 'AGENTE' }">
            <strong>{{ m.remetente?.nome }}:</strong> {{ m.conteudo }}
          </div>
          <form class="chat-form" @submit.prevent="enviarMensagem">
            <input v-model="textoMensagem" placeholder="Digite uma orientacao ou resposta..." required />
            <button type="submit" class="btn-primary">Enviar</button>
          </form>
        </div>
      </div>

      <!-- ABA 6: RELATORIOS AUTOMATIZADOS E AUDITORIA LGPD -->
      <div v-if="aba === 'relatorios'">
        <div class="card">
          <h3>Gerador Automatizado de Relatorios</h3>
          <p>Exporte todos os registros consolidados de ocorrencias, riscos e medidas protetivas em CSV.</p>
          <button class="btn-primary" @click="baixarCsv">Baixar Relatorio CSV</button>
        </div>

        <div class="card">
          <h3>Registro de Atividades / Auditoria (LGPD)</h3>
          <table>
            <thead><tr><th>Data/Hora</th><th>Usuario</th><th>Acao</th><th>Detalhes</th></tr></thead>
            <tbody>
              <tr v-for="l in logs" :key="l.id">
                <td>{{ new Date(l.dataHora).toLocaleString('pt-BR') }}</td>
                <td>{{ l.usuarioEmail }}</td>
                <td><strong>{{ l.acao }}</strong></td>
                <td>{{ l.detalhes }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';
import MapaOcorrencias from '../componentes/MapaOcorrencias.vue';

const router = useRouter();
const usuario = ref(JSON.parse(localStorage.getItem('usuario') || 'null'));
const aba = ref('mapa');

const ocorrencias = ref([]);
const viaturas = ref([]);
const medidas = ref([]);
const vitimas = ref([]);
const notificacoes = ref([]);
const relatorio = ref(null);
const logs = ref([]);
const filtroArea = ref('');

const vitimaChatId = ref('');
const mensagens = ref([]);
const textoMensagem = ref('');

const novaMedida = ref({ numeroProcesso: '', nomeAgressor: '', cpfAgressor: '', raioRestricaoMetros: 500, vitimaId: '' });
const novaViatura = ref({ prefixo: '', placa: '', policiaisResponsaveis: '', areaCobertura: '', latitudeAtual: -14.2045, longitudeAtual: -41.6645, emRonda: true });
const novaVitima = ref({ nome: '', email: '', telefone: '', endereco: '', perfil: 'VITIMA' });

const naoLidas = computed(() => notificacoes.value.filter(n => !n.lida).length);

const carregarDados = async () => {
  const [rOc, rViat, rMed, rVit, rNot, rRel, rLog] = await Promise.all([
    api.get('/ocorrencias'),
    api.get('/viaturas'),
    api.get('/medidas'),
    api.get('/usuarios/vitimas'),
    api.get('/notificacoes'),
    api.get('/relatorios/resumo'),
    api.get('/auditoria')
  ]);
  ocorrencias.value = rOc.data;
  viaturas.value = rViat.data;
  medidas.value = rMed.data;
  vitimas.value = rVit.data;
  notificacoes.value = rNot.data;
  relatorio.value = rRel.data;
  logs.value = rLog.data;
};

const buscarViaturas = async () => {
  const { data } = await api.get('/viaturas', { params: { area: filtroArea.value } });
  viaturas.value = data;
};

const mudarStatus = async (id, status) => {
  await api.patch(`/ocorrencias/${id}/status`, { status });
  await carregarDados();
};

const marcarLida = async (id) => {
  await api.patch(`/notificacoes/${id}/lida`);
  await carregarDados();
};

const salvarMedida = async () => {
  await api.post('/medidas', { ...novaMedida.value, vitima: { id: novaMedida.value.vitimaId } });
  novaMedida.value = { numeroProcesso: '', nomeAgressor: '', cpfAgressor: '', raioRestricaoMetros: 500, vitimaId: '' };
  await carregarDados();
};

const salvarViatura = async () => {
  await api.post('/viaturas', novaViatura.value);
  novaViatura.value = { prefixo: '', placa: '', policiaisResponsaveis: '', areaCobertura: '', latitudeAtual: -14.2045, longitudeAtual: -41.6645, emRonda: true };
  await carregarDados();
};

const salvarVitima = async () => {
  await api.post('/usuarios', novaVitima.value);
  novaVitima.value = { nome: '', email: '', telefone: '', endereco: '', perfil: 'VITIMA' };
  await carregarDados();
};

const carregarMensagens = async () => {
  if (!vitimaChatId.value) return;
  const { data } = await api.get(`/mensagens/vitima/${vitimaChatId.value}`);
  mensagens.value = data;
};

const enviarMensagem = async () => {
  await api.post('/mensagens', { vitimaId: vitimaChatId.value, conteudo: textoMensagem.value });
  textoMensagem.value = '';
  await carregarMensagens();
};

const baixarCsv = async () => {
  const res = await api.get('/relatorios/exportar-csv', { responseType: 'blob' });
  const url = URL.createObjectURL(res.data);
  const a = document.createElement('a');
  a.href = url;
  a.download = 'relatorio-patrulha-atena.csv';
  a.click();
};

const sair = () => {
  localStorage.clear();
  router.push('/');
};

onMounted(carregarDados);
</script>

<style scoped>
.layout { display: flex; min-height: 100vh; }
.sidebar { width: 240px; background: #1e1b4b; color: #fff; padding: 20px; display: flex; flex-direction: column; }
.sidebar h2 { margin: 0; font-size: 20px; }
.role { font-size: 12px; color: #a5b4fc; margin-bottom: 24px; }
.sidebar nav { display: flex; flex-direction: column; gap: 8px; flex: 1; }
.sidebar nav button { background: transparent; color: #e2e8f0; border: none; padding: 10px 12px; text-align: left; border-radius: 6px; cursor: pointer; font-size: 14px; }
.sidebar nav button.active, .sidebar nav button:hover { background: #4338ca; color: #fff; }
.btn-sair { background: #dc2626; color: #fff; border: none; padding: 10px; border-radius: 6px; cursor: pointer; font-weight: bold; }
.content { flex: 1; padding: 24px; overflow-y: auto; }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.header h1 { margin: 0; font-size: 22px; }
.notificacoes-badge { background: #dc2626; color: #fff; padding: 6px 12px; border-radius: 20px; font-size: 13px; font-weight: bold; }
.kpis { display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 14px; margin-bottom: 20px; }
.kpi { background: #fff; padding: 16px; border-radius: 10px; box-shadow: 0 2px 6px rgba(0,0,0,0.05); }
.kpi span { display: block; font-size: 13px; color: #64748b; }
.kpi strong { font-size: 24px; }
.kpi.critico strong { color: #dc2626; }
.card { background: #fff; padding: 20px; border-radius: 10px; box-shadow: 0 2px 6px rgba(0,0,0,0.05); margin-bottom: 20px; }
.form-grid { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; }
.form-grid input, .form-grid select, .filtro-bar input { padding: 9px; border: 1px solid #cbd5e1; border-radius: 6px; flex: 1; min-width: 160px; }
.filtro-bar { margin-bottom: 14px; display: flex; }
table { width: 100%; border-collapse: collapse; margin-top: 10px; font-size: 14px; }
th, td { padding: 10px; border-bottom: 1px solid #e2e8f0; text-align: left; }
.tr-critico { background: #fef2f2; }
.badge-danger { background: #dc2626; color: #fff; padding: 3px 8px; border-radius: 4px; font-size: 12px; font-weight: bold; }
.badge-ok { color: #64748b; font-size: 12px; }
.btn-primary { background: #6d28d9; color: #fff; border: none; padding: 10px 16px; border-radius: 6px; cursor: pointer; font-weight: 600; }
.btn-sm { background: #0284c7; color: #fff; border: none; padding: 6px 10px; border-radius: 4px; cursor: pointer; font-size: 12px; }
.btn-sm.verde { background: #16a34a; }
.notif-item { display: flex; justify-content: space-between; align-items: center; padding: 10px; border-radius: 6px; background: #f8fafc; margin-bottom: 8px; border-left: 4px solid #64748b; }
.notif-item.alerta { background: #fef2f2; border-left-color: #dc2626; }
.notif-item p { margin: 4px 0 0; font-size: 13px; }
.chat-box { border: 1px solid #e2e8f0; border-radius: 8px; padding: 14px; }
.msg { padding: 8px 12px; background: #f1f5f9; border-radius: 8px; margin-bottom: 8px; }
.msg.minha { background: #ede9fe; }
.chat-form { display: flex; gap: 8px; margin-top: 12px; }
.chat-form input { flex: 1; padding: 9px; border: 1px solid #cbd5e1; border-radius: 6px; }
</style>
