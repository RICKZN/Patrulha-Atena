<template>
  <div class="layout">
    <!-- Barra superior exclusiva para celular -->
    <header class="mobile-bar">
      <button
        type="button"
        class="btn-menu-mobile"
        @click="menuMobileAberto = !menuMobileAberto"
        aria-label="Abrir menu"
      >
        {{ menuMobileAberto ? '✕' : '☰' }}
      </button>
      <div class="mobile-brand">
        <strong>Patrulha Atena</strong>
        <span>Ronda Maria da Penha</span>
      </div>
      <span v-if="naoLidas > 0" class="mobile-badge">{{ naoLidas }}</span>
    </header>

    <!-- Fundo escuro ao abrir menu no celular -->
    <div
      v-if="menuMobileAberto"
      class="backdrop"
      @click="menuMobileAberto = false"
    ></div>

    <!-- Sidebar (minimizável e iniciando minimizada por padrão) -->
    <aside
      class="sidebar"
      :class="{
        minimizada: sidebarMinimizada,
        'aberta-mobile': menuMobileAberto
      }"
    >
      <div class="sidebar-top">
        <div v-if="!sidebarMinimizada || menuMobileAberto" class="brand-text">
          <h2>Patrulha Atena</h2>
          <p class="role">Módulo Polícia Militar</p>
        </div>

        <button
          type="button"
          class="btn-toggle-sidebar"
          @click="alternarSidebar"
          :title="sidebarMinimizada ? 'Expandir menu' : 'Minimizar menu'"
        >
          {{ sidebarMinimizada ? '»' : '«' }}
        </button>
      </div>

      <nav>
        <button
          v-for="item in menuItens"
          :key="item.id"
          type="button"
          :class="{ active: aba === item.id }"
          :title="item.label"
          @click="selecionarAba(item.id)"
        >
          <span class="nav-icon">{{ item.icon }}</span>
          <span v-if="!sidebarMinimizada || menuMobileAberto" class="nav-label">{{ item.label }}</span>
        </button>
      </nav>

      <button type="button" class="btn-sair" @click="sair" title="Encerrar Sessão">
        <span class="nav-icon">🚪</span>
        <span v-if="!sidebarMinimizada || menuMobileAberto">Encerrar Sessão</span>
      </button>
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
        <div class="kpi">
          <span>Ocorrências</span>
          <strong>{{ relatorio.totalOcorrencias }}</strong>
        </div>
        <div class="kpi critico">
          <span>Com Medida Ativa</span>
          <strong>{{ relatorio.ocorrenciasComMedidaAtiva }}</strong>
        </div>
        <div class="kpi">
          <span>Viaturas em Ronda</span>
          <strong>{{ relatorio.viaturasEmRonda }}</strong>
        </div>
        <div class="kpi">
          <span>Medidas Vigentes</span>
          <strong>{{ relatorio.medidasProtetivasAtivas }}</strong>
        </div>
      </div>

      <!-- ABA 1: MAPA E OCORRÊNCIAS -->
      <div v-if="aba === 'mapa'">
        <MapaOcorrencias :viaturas="viaturas" :ocorrencias="ocorrencias" :vitimas="vitimas" />

        <div class="card">
          <h3>Notificações Internas Recentes</h3>
          <div
            v-for="n in notificacoes"
            :key="n.id"
            class="notif-item"
            :class="{ alerta: n.tipo === 'ALERTA_MEDIDA' }"
          >
            <div>
              <strong>{{ n.titulo }}</strong>
              <p>{{ n.mensagem }}</p>
            </div>
            <button v-if="!n.lida" class="btn-sm" @click="marcarLida(n.id)">Marcar lida</button>
          </div>
        </div>

        <div class="card">
          <h3>Central de Ocorrências</h3>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Assistida</th>
                  <th>Bairro</th>
                  <th>Descrição</th>
                  <th>Medida Protetiva</th>
                  <th>Status</th>
                  <th>Ação</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="o in ocorrencias"
                  :key="o.id"
                  :class="{ 'tr-critico': o.possuiMedidaProtetivaAtiva }"
                >
                  <td>#{{ o.id }}</td>
                  <td>{{ o.vitima?.nome || 'N/A' }}</td>
                  <td>{{ o.bairro }}</td>
                  <td>{{ o.descricao }}</td>
                  <td>
                    <span v-if="o.possuiMedidaProtetivaAtiva" class="badge-danger">SIM — URGENTE</span>
                    <span v-else class="badge-ok">Não consta</span>
                  </td>
                  <td>{{ o.status }}</td>
                  <td>
                    <button
                      v-if="o.status === 'ABERTA'"
                      class="btn-sm"
                      @click="mudarStatus(o.id, 'EM_ATENDIMENTO')"
                    >
                      Despachar
                    </button>
                    <button
                      v-if="o.status === 'EM_ATENDIMENTO'"
                      class="btn-sm verde"
                      @click="mudarStatus(o.id, 'CONCLUIDA')"
                    >
                      Concluir
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- ABA 2: MEDIDAS PROTETIVAS -->
      <div v-if="aba === 'medidas'" class="card">
        <h3>Gerenciamento de Medidas Protetivas</h3>
        <form class="form-grid" @submit.prevent="salvarMedida">
          <input v-model="novaMedida.numeroProcesso" placeholder="Número do Processo" required />
          <input v-model="novaMedida.nomeAgressor" placeholder="Nome do Agressor" required />
          <input v-model="novaMedida.cpfAgressor" placeholder="CPF do Agressor" />
          <input
            v-model.number="novaMedida.raioRestricaoMetros"
            type="number"
            inputmode="numeric"
            placeholder="Raio (metros)"
            required
          />
          <select v-model="novaMedida.vitimaId" required>
            <option disabled value="">Selecione a Vítima</option>
            <option v-for="v in vitimas" :key="v.id" :value="v.id">{{ v.nome }}</option>
          </select>
          <button type="submit" class="btn-primary">Cadastrar Medida</button>
        </form>

        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Processo</th>
                <th>Vítima</th>
                <th>Agressor</th>
                <th>Raio</th>
                <th>Status</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="m in medidas" :key="m.id">
                <td>{{ m.numeroProcesso }}</td>
                <td>{{ m.vitima?.nome }}</td>
                <td>{{ m.nomeAgressor }}</td>
                <td>{{ m.raioRestricaoMetros }}m</td>
                <td>{{ m.ativa ? 'VIGENTE' : 'ENCERRADA' }}</td>
                <td>
                  <button
                    type="button"
                    class="btn-sm perigo"
                    :disabled="excluindoId === `medida-${m.id}`"
                    @click="deletarMedida(m)"
                  >
                    {{ excluindoId === `medida-${m.id}` ? 'A excluir...' : 'Excluir' }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- ABA 3: VIATURAS E FILTRO POR LOCALIZAÇÃO -->
      <div v-if="aba === 'viaturas'" class="card">
        <h3>Viaturas e Corpos Policiais</h3>
        <div class="filtro-bar">
          <input
            v-model="filtroArea"
            placeholder="Filtrar patrulhamento por bairro / área..."
            @input="buscarViaturas"
          />
        </div>

        <form class="form-grid" @submit.prevent="salvarViatura">
          <input v-model="novaViatura.prefixo" placeholder="Prefixo (ex: RMP-03)" required />
          <input v-model="novaViatura.placa" placeholder="Placa" required />
          <input v-model="novaViatura.policiaisResponsaveis" placeholder="Policiais Responsáveis" required />
          <input v-model="novaViatura.areaCobertura" placeholder="Área de Cobertura (Brumado)" required />
          <button type="submit" class="btn-primary">Registrar Viatura</button>
        </form>

        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Prefixo</th>
                <th>Placa</th>
                <th>Policiais</th>
                <th>Área de Cobertura</th>
                <th>Status</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="v in viaturas" :key="v.id">
                <td><strong>{{ v.prefixo }}</strong></td>
                <td>{{ v.placa }}</td>
                <td>{{ v.policiaisResponsaveis }}</td>
                <td>{{ v.areaCobertura }}</td>
                <td>{{ v.emRonda ? 'EM RONDA' : 'INATIVA' }}</td>
                <td>
                  <button
                    type="button"
                    class="btn-sm perigo"
                    :disabled="excluindoId === `viatura-${v.id}`"
                    @click="deletarViatura(v)"
                  >
                    {{ excluindoId === `viatura-${v.id}` ? 'A excluir...' : 'Excluir' }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- ABA 4: CADASTRO DE MULHERES ASSISTIDAS -->
      <div v-if="aba === 'clientes'" class="card">
        <h3>Cadastro de Mulheres Assistidas</h3>
        <form class="form-grid" @submit.prevent="salvarVitima">
          <input v-model="novaVitima.nome" placeholder="Nome Completo" required />
          <input
            v-model="novaVitima.cpf"
            type="text"
            inputmode="numeric"
            placeholder="CPF"
            maxlength="14"
            @input="formatarCpfVitima"
            required
          />
          <input v-model="novaVitima.email" type="email" inputmode="email" placeholder="E-mail" required />
          <input v-model="novaVitima.telefone" type="tel" inputmode="tel" placeholder="Telefone" required />
          <input v-model="novaVitima.endereco" placeholder="Endereço / Bairro (Brumado/BA)" required />
          <button type="submit" class="btn-primary" :disabled="salvandoVitima">
            {{ salvandoVitima ? 'Localizando e Salvando...' : 'Cadastrar Assistida' }}
          </button>
        </form>

        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Nome</th>
                <th>CPF</th>
                <th>E-mail</th>
                <th>Telefone</th>
                <th>Endereço</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="v in vitimas" :key="v.id">
                <td>{{ v.nome }}</td>
                <td>{{ v.cpf || 'N/A' }}</td>
                <td>{{ v.email }}</td>
                <td>{{ v.telefone }}</td>
                <td>{{ v.endereco }}</td>
                <td>
                  <button
                    type="button"
                    class="btn-sm perigo"
                    :disabled="excluindoId === `vitima-${v.id}`"
                    @click="deletarVitima(v)"
                  >
                    {{ excluindoId === `vitima-${v.id}` ? 'A excluir...' : 'Excluir' }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- ABA 5: CANAL DE COMUNICAÇÃO -->
      <div v-if="aba === 'chat'" class="card">
        <h3>Canal de Comunicação com Assistidas</h3>
        <select v-model="vitimaChatId" class="select-chat" @change="carregarMensagens">
          <option disabled value="">Selecione a Assistida</option>
          <option v-for="v in vitimas" :key="v.id" :value="v.id">{{ v.nome }}</option>
        </select>

        <div class="chat-box" v-if="vitimaChatId">
          <div
            v-for="m in mensagens"
            :key="m.id"
            class="msg"
            :class="{ minha: m.remetente?.perfil === 'AGENTE' }"
          >
            <strong>{{ m.remetente?.nome }}:</strong> {{ m.conteudo }}
          </div>
          <form class="chat-form" @submit.prevent="enviarMensagem">
            <input v-model="textoMensagem" placeholder="Digite uma orientação ou resposta..." required />
            <button type="submit" class="btn-primary">Enviar</button>
          </form>
        </div>
      </div>

      <!-- ABA 6: RELATÓRIOS AUTOMATIZADOS E AUDITORIA LGPD -->
      <div v-if="aba === 'relatorios'">
        <div class="card">
          <h3>Gerador Automatizado de Relatórios</h3>
          <p>Exporte todos os registros consolidados de ocorrências, riscos e medidas protetivas em CSV.</p>
          <button class="btn-primary" @click="baixarCsv">Baixar Relatório CSV</button>
        </div>

        <div class="card">
          <h3>Registro de Atividades / Auditoria (LGPD)</h3>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Data/Hora</th>
                  <th>Usuário</th>
                  <th>Ação</th>
                  <th>Detalhes</th>
                </tr>
              </thead>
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

// Inicia minimizada por padrão
const sidebarMinimizada = ref(true);
const menuMobileAberto = ref(false);
const salvandoVitima = ref(false);
const excluindoId = ref(null);

const menuItens = [
  { id: 'mapa', icon: '🗺️', label: 'Mapa e Ocorrências' },
  { id: 'medidas', icon: '⚖️', label: 'Medidas Protetivas' },
  { id: 'viaturas', icon: '🚓', label: 'Viaturas e Rondas' },
  { id: 'clientes', icon: '🛡️', label: 'Mulheres Assistidas' },
  { id: 'chat', icon: '💬', label: 'Canal de Comunicação' },
  { id: 'relatorios', icon: '📊', label: 'Relatórios e Logs' }
];

const alternarSidebar = () => {
  if (window.innerWidth <= 768) {
    menuMobileAberto.value = false;
    return;
  }
  sidebarMinimizada.value = !sidebarMinimizada.value;
};

const selecionarAba = (id) => {
  aba.value = id;
  menuMobileAberto.value = false;
};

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

const criarEstadoInicialVitima = () => ({
  nome: '',
  cpf: '',
  email: '',
  telefone: '',
  endereco: '',
  latitude: -14.2055,
  longitude: -41.6670,
  perfil: 'VITIMA'
});

const novaVitima = ref(criarEstadoInicialVitima());

const formatarCpfVitima = () => {
  const digitos = novaVitima.value.cpf.replace(/\D/g, '').slice(0, 11);
  novaVitima.value.cpf = digitos
    .replace(/(\d{3})(\d)/, '$1.$2')
    .replace(/(\d{3})(\d)/, '$1.$2') .replace(/(\d{3})(\d{1,2})$/, '$1-$2');
};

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

const deletarMedida = async (medida) => {
  if (!window.confirm(`Deseja realmente excluir a medida protetiva do processo "${medida.numeroProcesso}"?`)) {
    return;
  }
  excluindoId.value = `medida-${medida.id}`;
  try {
    await api.delete(`/medidas/${medida.id}`);
    await carregarDados();
  } catch (err) {
    alert(err.response?.data?.message || 'Não foi possível excluir a medida protetiva.');
  } finally {
    excluindoId.value = null;
  }
};

const salvarViatura = async () => {
  await api.post('/viaturas', novaViatura.value);
  novaViatura.value = { prefixo: '', placa: '', policiaisResponsaveis: '', areaCobertura: '', latitudeAtual: -14.2045, longitudeAtual: -41.6645, emRonda: true };
  await carregarDados();
};

const deletarViatura = async (viatura) => {
  if (!window.confirm(`Deseja realmente excluir a viatura "${viatura.prefixo}"?`)) {
    return;
  }
  excluindoId.value = `viatura-${viatura.id}`;
  try {
    await api.delete(`/viaturas/${viatura.id}`);
    await carregarDados();
  } catch (err) {
    alert(err.response?.data?.message || 'Não foi possível excluir a viatura.');
  } finally {
    excluindoId.value = null;
  }
};

const salvarVitima = async () => {
  salvandoVitima.value = true;
  try {
    const query = encodeURIComponent(`${novaVitima.value.endereco}, Brumado, Bahia, Brasil`);
    const res = await fetch(`https://nominatim.openstreetmap.org/search?format=json&q=${query}&limit=1`);
    const geo = await res.json();
    if (geo.length > 0) {
      novaVitima.value.latitude = parseFloat(geo[0].lat);
      novaVitima.value.longitude = parseFloat(geo[0].lon);
    }
  } catch {
    // Mantém coordenadas centrais de Brumado se o serviço de geocodificação falhar
  }

 try {
    await api.post('/usuarios', novaVitima.value);
    novaVitima.value = criarEstadoInicialVitima();
    await carregarDados();
  } catch (err) {
    alert(err.response?.data?.message || 'Erro ao cadastrar assistida.');
  } finally {
    salvandoVitima.value = false;
  }
};

const deletarVitima = async (vitima) => {
  if (!window.confirm(`Deseja realmente excluir "${vitima.nome}"?`)) return;
  excluindoId.value = `vitima-${vitima.id}`;
  try {
    await api.delete(`/usuarios/${vitima.id}`);
    await carregarDados();
  } catch (err) {
    alert(err.response?.data?.message || 'Não foi possível excluir.');
  } finally {
    excluindoId.value = null;
  }
};

const carregarMensagens = async () => {
  if (!vitimaChatId.value) return;
  const { data } = await api.get(`/comunicacao/${vitimaChatId.value}`);
  mensagens.value = data;
};

const enviarMensagem = async () => {
  if (!textoMensagem.value.trim()) return;
  await api.post('/comunicacao', {
    destinatarioId: vitimaChatId.value,
    conteudo: textoMensagem.value
  });
  textoMensagem.value = '';
  await carregarMensagens();
};

const baixarCsv = async () => {
  const response = await api.get('/relatorios/csv', { responseType: 'blob' });
  const url = window.URL.createObjectURL(new Blob([response.data]));
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', 'relatorio-patrulha-atena.csv');
  document.body.appendChild(link);
  link.click();
  link.remove();
};

const sair = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('usuario');
  router.push('/login');
};

onMounted(() => {
  carregarDados();
});
</script>
