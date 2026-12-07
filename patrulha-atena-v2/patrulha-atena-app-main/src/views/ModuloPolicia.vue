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

      <div v-if="alertaProximidade" class="alerta-proximidade" role="alert">
        <div>
          <strong>🔔 {{ alertaProximidade.mensagem }}</strong>
          <p v-if="alertaProximidade.enderecoReferencia">
            Alerta baseado no endereço de referência cadastrado; não representa rastreamento ao vivo.
          </p>
          <p v-else-if="alertaProximidade.simulado">Alerta da simulação — dados fictícios.</p>
        </div>
        <button type="button" aria-label="Fechar alerta" @click="alertaProximidade = null">×</button>
      </div>

      <!-- Cards de Resumo -->
      <div v-if="modoDemoMapa" class="kpis">
        <div class="kpi"><span>Viaturas cadastradas</span><strong>{{ viaturas.length }}</strong></div>
        <div class="kpi"><span>Assistidas cadastradas</span><strong>{{ vitimas.length }}</strong></div>
        <div class="kpi critico"><span>Agressores cadastrados</span><strong>{{ agressores.length }}</strong></div>
        <div class="kpi"><span>Modo demonstração</span><strong>Posições simuladas</strong></div>
      </div>
      <div v-else-if="relatorio" class="kpis">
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
        <MapaOcorrencias
          :viaturas="viaturas"
          :ocorrencias="ocorrencias"
          :vitimas="vitimas"
          :medidas="medidas"
          :agressores="agressores"
          :modo-demo="modoDemoMapa"
          @toggle-modo-demo="alternarModoDemoMapa"
          @proximity-alert="notificarProximidade"
        />

        <template v-if="!modoDemoMapa">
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
                      v-if="o.status !== 'CONCLUIDA'"
                      type="button"
                      class="btn-concluir"
                      :disabled="concluindoId === o.id"
                      @click="concluirOcorrencia(o.id)"
                    >
                      {{ concluindoId === o.id ? 'Concluindo...' : 'Concluir' }}
                    </button>
                    <span v-else class="badge-concluida">Concluída</span>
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
        </template>
        <div v-else class="card aviso-demo">
          <strong>Modo demonstração ativo.</strong>
          <span>O mapa usa personagens e rotas fictícias; as tabelas com dados do sistema ficam ocultas nesta tela.</span>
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
          <input type="date" v-model="novaMedida.dataValidade" title="Data de Validade" required />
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
                <th>Validade</th>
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
                <td>
                  <div>{{ m.dataValidade || '—' }}</div>
                  <small :style="{ color: calcularTempoRestante(m.dataValidade).expirada ? '#dc2626' : '#16a34a', fontWeight: 'bold' }">
                    {{ calcularTempoRestante(m.dataValidade).texto }}
                  </small>
                </td>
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
        <div class="rastreamento-viatura">
          <label for="viatura-rastreada">Viatura que está em ronda</label>
          <select id="viatura-rastreada" v-model="viaturaRastreadaId" :disabled="gpsViaturaAtivo">
            <option value="">Selecione a viatura</option>
            <option v-for="v in viaturasAtivas" :key="v.id" :value="String(v.id)">
              {{ v.prefixo }} — {{ v.areaCobertura || 'Área não informada' }}
            </option>
          </select>
          <button type="button" class="btn-primary" @click="alternarRastreamentoViatura">
            {{ gpsViaturaAtivo ? 'Parar GPS da viatura' : 'Iniciar GPS da viatura' }}
          </button>
          <p aria-live="polite">{{ statusGpsViatura }}</p>
        </div>
        <div class="filtro-bar">
          <input
            v-model="filtroArea"
            placeholder="Filtrar patrulhamento por bairro / área..."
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
              <tr v-for="v in viaturasFiltradas" :key="v.id">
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

      <!-- ABA 5: CADASTRO DE AGRESSORES -->
      <div v-if="aba === 'agressores'" class="card">
        <h3>Cadastro de Agressores</h3>
        <p class="texto-auxiliar">O endereço cadastrado aparece como posição de referência no mapa; não é rastreamento ao vivo.</p>
        <form class="form-grid" @submit.prevent="salvarAgressor">
          <input v-model="novoAgressor.nome" placeholder="Nome completo" required />
          <input v-model="novoAgressor.cpf" placeholder="CPF (opcional)" inputmode="numeric" />
          <input v-model="novoAgressor.endereco" placeholder="Endereço / Bairro (Brumado/BA)" required />
          <select v-model="novoAgressor.vitimaId" required>
            <option disabled value="">Selecione a assistida vinculada</option>
            <option v-for="v in vitimas" :key="v.id" :value="v.id">{{ v.nome }}</option>
          </select>
          <button type="submit" class="btn-primary" :disabled="salvandoAgressor">
            {{ salvandoAgressor ? 'Localizando endereço...' : 'Cadastrar agressor' }}
          </button>
        </form>
        <p v-if="statusAgressor" class="texto-auxiliar" aria-live="polite">{{ statusAgressor }}</p>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Nome</th><th>Assistida vinculada</th><th>Endereço no mapa</th><th>Ação</th></tr></thead>
            <tbody>
              <tr v-for="a in agressores" :key="a.id">
                <td>{{ a.nome }}</td>
                <td>{{ a.vitimaNome }}</td>
                <td>{{ a.endereco }}</td>
                <td><button type="button" class="btn-sm perigo" @click="deletarAgressor(a)">Excluir</button></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- ABA 6: CANAL DE COMUNICAÇÃO -->
      <div v-if="aba === 'chat'" class="card">
        <h3>Canal de Comunicação com Assistidas</h3>
        <select v-model="vitimaChatId" class="select-chat" @change="carregarMensagens">
          <option disabled value="">Selecione a Assistida</option>
          <option v-for="v in vitimas" :key="v.id" :value="v.id">{{ v.nome }}</option>
        </select>

        <div class="chat-box" v-if="vitimaChatId" ref="chatBoxPolicia">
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
            <button type="submit" class="btn-primary" :disabled="enviandoMensagemChat">
              {{ enviandoMensagemChat ? 'Enviando...' : 'Enviar' }}
            </button>
          </form>
          <p v-if="erroChatPolicia" class="texto-auxiliar" aria-live="polite">{{ erroChatPolicia }}</p>
        </div>
      </div>

      <!-- ABA 7: RELATÓRIOS AUTOMATIZADOS E AUDITORIA LGPD -->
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
import { ref, computed, nextTick, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';
import MapaOcorrencias from '../componentes/MapaOcorrencias.vue';

const router = useRouter();
const usuario = ref(JSON.parse(localStorage.getItem('usuario') || 'null'));
const aba = ref('mapa');
const modoDemoMapa = ref(false);

// Mantém visíveis todas as abas do módulo ao abrir o painel.
const sidebarMinimizada = ref(false);
const menuMobileAberto = ref(false);
const salvandoVitima = ref(false);
const excluindoId = ref(null);
const alertaProximidade = ref(null);
let timeoutAlertaProximidade = null;
let contextoAudioAlerta = null;

const menuItens = [
  { id: 'mapa', icon: '🗺️', label: 'Mapa e Ocorrências' },
  { id: 'medidas', icon: '⚖️', label: 'Medidas Protetivas' },
  { id: 'viaturas', icon: '🚓', label: 'Viaturas e Rondas' },
  { id: 'clientes', icon: '🛡️', label: 'Mulheres Assistidas' },
  { id: 'agressores', icon: '📍', label: 'Cadastro de Agressores' },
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
  if (id === 'mapa') prepararSomAlerta();
};

const alternarModoDemoMapa = () => {
  if (!modoDemoMapa.value) prepararSomAlerta();
  modoDemoMapa.value = !modoDemoMapa.value;
};

const prepararSomAlerta = () => {
  try {
    const AudioContextApi = window.AudioContext || window.webkitAudioContext;
    if (!AudioContextApi) return;
    contextoAudioAlerta ||= new AudioContextApi();
    if (contextoAudioAlerta.state === 'suspended') contextoAudioAlerta.resume();
  } catch (error) {
    console.warn('Não foi possível preparar o som do alerta:', error);
  }
};

const tocarAlerta = () => {
  try {
    prepararSomAlerta();
    if (!contextoAudioAlerta) return;
    [880, 1100].forEach((frequencia, indice) => {
      const inicio = contextoAudioAlerta.currentTime + indice * 0.24;
      const oscilador = contextoAudioAlerta.createOscillator();
      const volume = contextoAudioAlerta.createGain();
      oscilador.frequency.value = frequencia;
      volume.gain.setValueAtTime(0.0001, inicio);
      volume.gain.exponentialRampToValueAtTime(0.22, inicio + 0.02);
      volume.gain.exponentialRampToValueAtTime(0.0001, inicio + 0.18);
      oscilador.connect(volume);
      volume.connect(contextoAudioAlerta.destination);
      oscilador.start(inicio);
      oscilador.stop(inicio + 0.19);
    });
  } catch (error) {
    console.warn('O navegador bloqueou o som do alerta:', error);
  }
};

const notificarProximidade = (evento) => {
  alertaProximidade.value = {
    ...evento,
    mensagem: `Agressor(${evento.agressorNome}) próximo a vítima(${evento.vitimaNome})`
  };
  tocarAlerta();
  if (timeoutAlertaProximidade) clearTimeout(timeoutAlertaProximidade);
  timeoutAlertaProximidade = setTimeout(() => { alertaProximidade.value = null; }, 15000);
};
  const concluindoId = ref(null);

const concluirOcorrencia = async (id) => {
  if (concluindoId.value === id) return;
  concluindoId.value = id;

  try {
    await api.patch(`/ocorrencias/${id}/status`, {
      status: 'CONCLUIDA',
      observacaoAgente: 'Atendimento concluído pela guarnição.'
    });

    // Atualiza imediatamente na tela sem esperar recarregar tudo
    const item = ocorrencias.value.find((o) => o.id === id);
    if (item) item.status = 'CONCLUIDA';

    // Atualiza os contadores do topo (Ocorrências, Com Medida Ativa, etc.)
    if (typeof carregarDados === 'function') await carregarDados();
  } catch (error) {
    console.error('Erro ao concluir ocorrência:', error);
    alert('Erro ao concluir a ocorrência. Verifique a conexão com o servidor.');
  } finally {
    concluindoId.value = null;
  }
};

const ocorrencias = ref([]);
const viaturas = ref([]);
const medidas = ref([]);
const vitimas = ref([]);
const agressores = ref([]);
const notificacoes = ref([]);
const relatorio = ref(null);
const logs = ref([]);
const filtroArea = ref('');

const vitimaChatId = ref('');
const mensagens = ref([]);
const textoMensagem = ref('');
const chatBoxPolicia = ref(null);
const erroChatPolicia = ref('');
const enviandoMensagemChat = ref(false);
let intervaloChatPolicia = null;

const novaMedida = ref({ numeroProcesso: '', nomeAgressor: '', cpfAgressor: '', raioRestricaoMetros: 500, vitimaId: '' });
const novaViatura = ref({ prefixo: '', placa: '', policiaisResponsaveis: '', areaCobertura: '', latitudeAtual: null, longitudeAtual: null, emRonda: true });
const novoAgressor = ref({ nome: '', cpf: '', endereco: '', vitimaId: '' });
const salvandoAgressor = ref(false);
const statusAgressor = ref('');
const viaturaRastreadaId = ref('');
const gpsViaturaAtivo = ref(false);
const statusGpsViatura = ref('O GPS da viatura só é compartilhado enquanto o rastreamento estiver ativo.');
const viaturasAtivas = computed(() => viaturas.value.filter((v) => v.emRonda));
const viaturasFiltradas = computed(() => {
  const termo = filtroArea.value.trim().toLocaleLowerCase('pt-BR');
  if (!termo) return viaturas.value;
  return viaturas.value.filter((v) => `${v.areaCobertura || ''} ${v.prefixo || ''}`.toLocaleLowerCase('pt-BR').includes(termo));
});
let watcherGpsViatura = null;
let intervaloPosicoesViaturas = null;
let ultimoEnvioGpsViatura = 0;

const criarEstadoInicialVitima = () => ({
  nome: '',
  cpf: '',
  email: '',
  telefone: '',
  endereco: '',
  ultimaLatitude: null,
  ultimaLongitude: null,
  perfil: 'VITIMA'
});

const novaVitima = ref(criarEstadoInicialVitima());

const formatarCpfVitima = () => {
  const digitos = novaVitima.value.cpf.replace(/\D/g, '').slice(0, 11);
  novaVitima.value.cpf = digitos
    .replace(/(\d{3})(\d)/, '$1.$2')
    .replace(/(\d{3})(\d)/, '$1.$2')
    .replace(/(\d{3})(\d{1,2})$/, '$1-$2');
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
  if (intervaloPosicoesViaturas) clearInterval(intervaloPosicoesViaturas);
  if (intervaloChatPolicia) clearInterval(intervaloChatPolicia);
  if (timeoutAlertaProximidade) clearTimeout(timeoutAlertaProximidade);
  pararRastreamentoViatura();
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
const naoLidas = computed(() => notificacoes.value.filter(n => !n.lida).length);

const carregarDados = async () => {
  const [rOc, rViat, rMed, rVit, rAgress, rNot, rRel, rLog] = await Promise.all([
    api.get('/ocorrencias'),
    api.get('/viaturas'),
    api.get('/medidas'),
    api.get('/usuarios/vitimas'),
    api.get('/agressores/mapa'),
    api.get('/notificacoes'),
    api.get('/relatorios/resumo'),
    api.get('/auditoria')
  ]);
  ocorrencias.value = rOc.data;
  viaturas.value = rViat.data;
  medidas.value = rMed.data;
  vitimas.value = rVit.data;
  agressores.value = rAgress.data;
  notificacoes.value = rNot.data;
  relatorio.value = rRel.data;
  logs.value = rLog.data;
};

const atualizarDadosMapa = async () => {
  try {
    const [rOcorrencias, rViaturas, rMedidas, rVitimas, rAgressores] = await Promise.all([
      api.get('/ocorrencias'),
      api.get('/viaturas'),
      api.get('/medidas'),
      api.get('/usuarios/vitimas'),
      api.get('/agressores/mapa')
    ]);
    ocorrencias.value = rOcorrencias.data;
    viaturas.value = rViaturas.data;
    medidas.value = rMedidas.data;
    vitimas.value = rVitimas.data;
    agressores.value = rAgressores.data;
  } catch (error) {
    console.error('Não foi possível atualizar as informações do mapa:', error);
  }
};

const pararRastreamentoViatura = () => {
  if (watcherGpsViatura !== null && navigator.geolocation) navigator.geolocation.clearWatch(watcherGpsViatura);
  watcherGpsViatura = null;
  gpsViaturaAtivo.value = false;
};

const alternarRastreamentoViatura = () => {
  if (gpsViaturaAtivo.value) {
    pararRastreamentoViatura();
    statusGpsViatura.value = 'Rastreamento parado. A posição deixou de ser atualizada.';
    return;
  }
  if (!viaturaRastreadaId.value) {
    statusGpsViatura.value = 'Selecione uma viatura em ronda antes de iniciar.';
    return;
  }
  if (!navigator.geolocation) {
    statusGpsViatura.value = 'Este navegador não oferece acesso ao GPS.';
    return;
  }

  const idViatura = viaturaRastreadaId.value;
  ultimoEnvioGpsViatura = 0;
  gpsViaturaAtivo.value = true;
  statusGpsViatura.value = 'Aguardando autorização e sinal do GPS...';
  watcherGpsViatura = navigator.geolocation.watchPosition(async (posicao) => {
    if (Date.now() - ultimoEnvioGpsViatura < 4000) return;
    ultimoEnvioGpsViatura = Date.now();
    const latitude = posicao.coords.latitude;
    const longitude = posicao.coords.longitude;
    try {
      await api.patch(`/viaturas/${idViatura}/localizacao`, { latitude, longitude });
      const viatura = viaturas.value.find((v) => String(v.id) === idViatura);
      if (viatura) Object.assign(viatura, { latitudeAtual: latitude, longitudeAtual: longitude, ultimaAtualizacao: new Date().toISOString() });
      statusGpsViatura.value = `GPS ativo — posição atualizada às ${new Date().toLocaleTimeString('pt-BR')}.`;
    } catch (error) {
      statusGpsViatura.value = 'Não foi possível enviar a posição ao servidor. Verifique a conexão.';
      console.error('Falha ao enviar posição da viatura:', error);
    }
  }, (erro) => {
    const foiNegada = erro.code === 1;
    pararRastreamentoViatura();
    statusGpsViatura.value = foiNegada
      ? 'A permissão de localização foi negada. Ative-a no navegador para compartilhar o GPS.'
      : 'Não foi possível obter o GPS. Verifique o sinal e tente novamente.';
  }, { enableHighAccuracy: true, maximumAge: 3000, timeout: 15000 });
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
  novaViatura.value = { prefixo: '', placa: '', policiaisResponsaveis: '', areaCobertura: '', latitudeAtual: null, longitudeAtual: null, emRonda: true };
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

const salvarAgressor = async () => {
  salvandoAgressor.value = true;
  statusAgressor.value = '';
  try {
    const query = encodeURIComponent(`${novoAgressor.value.endereco}, Brumado, Bahia, Brasil`);
    const resposta = await fetch(`https://nominatim.openstreetmap.org/search?format=json&q=${query}&limit=1`);
    const locais = await resposta.json();
    if (!locais.length) {
      statusAgressor.value = 'Não localizei esse endereço. Confira o endereço e tente novamente.';
      return;
    }
    await api.post('/agressores', {
      ...novoAgressor.value,
      vitimaId: Number(novoAgressor.value.vitimaId),
      latitude: Number(locais[0].lat),
      longitude: Number(locais[0].lon)
    });
    novoAgressor.value = { nome: '', cpf: '', endereco: '', vitimaId: '' };
    statusAgressor.value = 'Agressor cadastrado e adicionado ao mapa como endereço de referência.';
    await carregarDados();
  } catch (error) {
    statusAgressor.value = error.response?.data?.erro || 'Não foi possível cadastrar o agressor. Verifique a conexão.';
  } finally {
    salvandoAgressor.value = false;
  }
};

const deletarAgressor = async (agressor) => {
  if (!window.confirm(`Deseja excluir o cadastro de ${agressor.nome}?`)) return;
  try {
    await api.delete(`/agressores/${agressor.id}`);
    await carregarDados();
  } catch {
    statusAgressor.value = 'Não foi possível excluir esse cadastro.';
  }
};

const salvarVitima = async () => {
  salvandoVitima.value = true;
  try {
    const query = encodeURIComponent(`${novaVitima.value.endereco}, Brumado, Bahia, Brasil`);
    const res = await fetch(`https://nominatim.openstreetmap.org/search?format=json&q=${query}&limit=1`);
    const geo = await res.json();
    if (!geo.length) {
      alert('Não localizei esse endereço. Confira o endereço para que a assistida possa aparecer no mapa.');
      salvandoVitima.value = false;
      return;
    }
    novaVitima.value.ultimaLatitude = parseFloat(geo[0].lat);
    novaVitima.value.ultimaLongitude = parseFloat(geo[0].lon);
  } catch {
    alert('Não foi possível localizar o endereço. Confira sua conexão e tente novamente.');
    salvandoVitima.value = false;
    return;
  }

  try {
    await api.post('/usuarios', novaVitima.value);
    novaVitima.value = criarEstadoInicialVitima();
    await carregarDados();
  } finally {
    salvandoVitima.value = false;
  }
};

const deletarVitima = async (vitima) => {
  if (!window.confirm(`Deseja realmente excluir o cadastro de "${vitima.nome}"?`)) {
    return;
  }
  excluindoId.value = `vitima-${vitima.id}`;
  try {
    await api.delete(`/usuarios/${vitima.id}`);
    if (String(vitimaChatId.value) === String(vitima.id)) {
      vitimaChatId.value = '';
      mensagens.value = [];
    }
    await carregarDados();
  } catch (err) {
    alert(err.response?.data?.message || 'Não foi possível excluir o cadastro da assistida.');
  } finally {
    excluindoId.value = null;
  }
};

const carregarMensagens = async () => {
  if (!vitimaChatId.value) {
    mensagens.value = [];
    return;
  }
  try {
    const { data } = await api.get(`/mensagens/vitima/${vitimaChatId.value}`);
    const mudou = data.length !== mensagens.value.length || data.at(-1)?.id !== mensagens.value.at(-1)?.id;
    if (mudou) {
      mensagens.value = data;
      await nextTick();
      if (chatBoxPolicia.value) chatBoxPolicia.value.scrollTop = chatBoxPolicia.value.scrollHeight;
    }
    erroChatPolicia.value = '';
  } catch {
    erroChatPolicia.value = 'Não foi possível carregar as mensagens. Verifique a conexão.';
  }
};

const enviarMensagem = async () => {
  if (!vitimaChatId.value || !textoMensagem.value.trim()) return;
  enviandoMensagemChat.value = true;
  erroChatPolicia.value = '';
  try {
    await api.post('/mensagens', { vitimaId: vitimaChatId.value, conteudo: textoMensagem.value.trim() });
    textoMensagem.value = '';
    await carregarMensagens();
  } catch {
    erroChatPolicia.value = 'Não foi possível enviar. Verifique a conexão e tente novamente.';
  } finally {
    enviandoMensagemChat.value = false;
  }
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

onMounted(() => {
  carregarDados();
  intervaloPosicoesViaturas = setInterval(atualizarDadosMapa, 5000);
  intervaloChatPolicia = setInterval(() => {
    if (aba.value === 'chat' && vitimaChatId.value) carregarMensagens();
  }, 3000);
});
</script>

<style scoped>
 .rastreamento-viatura {
  display: grid;
  grid-template-columns: minmax(180px, 1fr) auto;
  gap: 8px 12px;
  align-items: center;
  margin: 14px 0;
  padding: 14px;
  border: 1px solid #c7d2fe;
  border-radius: 10px;
  background: #eef2ff;
}

.rastreamento-viatura label,
.rastreamento-viatura p {
  grid-column: 1 / -1;
  margin: 0;
}

.rastreamento-viatura select {
  min-width: 0;
  padding: 10px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  background: #fff;
}

.rastreamento-viatura p {
  color: #475569;
  font-size: 0.9rem;
}

@media (max-width: 560px) {
  .rastreamento-viatura { grid-template-columns: 1fr; }
  .rastreamento-viatura label,
  .rastreamento-viatura p { grid-column: 1; }
}

  .btn-concluir {
  background-color: #16a34a;
  color: #ffffff;
  border: none;
  padding: 8px 16px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s, transform 0.1s;
  white-space: nowrap;
}

.btn-concluir:hover:not(:disabled) {
  background-color: #15803d;
}

.btn-concluir:active:not(:disabled) {
  transform: scale(0.97);
}

.btn-concluir:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .btn-concluir {
    width: 100%;
    padding: 10px;
    font-size: 0.9rem;
  }
}
.layout {
  display: flex;
  min-height: 100dvh;
}

.mobile-bar {
  display: none;
}

.sidebar {
  width: 245px;
  background: #1e1b4b;
  color: #fff;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  transition: width 0.22s ease, transform 0.25s ease;
  flex-shrink: 0;
  z-index: 1000;
}

.sidebar.minimizada {
  width: 72px;
  padding: 16px 10px;
}

.sidebar-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  min-height: 44px;
}

.sidebar.minimizada .sidebar-top {
  justify-content: center;
}

.brand-text h2 {
  margin: 0;
  font-size: 18px;
  white-space: nowrap;
}

.role {
  font-size: 12px;
  color: #a5b4fc;
  margin: 2px 0 0;
  white-space: nowrap;
}

.btn-toggle-sidebar {
  background: rgba(255, 255, 255, 0.14);
  color: #fff;
  border: none;
  border-radius: 8px;
  width: 38px;
  height: 38px;
  min-height: 38px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
}

.btn-toggle-sidebar:hover {
  background: rgba(255, 255, 255, 0.24);
}

.sidebar nav {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex: 1;
}

.sidebar nav button {
  display: flex;
  align-items: center;
  gap: 12px;
  background: transparent;
  color: #e2e8f0;
  border: none;
  padding: 11px 12px;
  text-align: left;
  border-radius: 10px;
  cursor: pointer;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
}

.sidebar.minimizada nav button {
  justify-content: center;
  padding: 11px 0;
}

.sidebar nav button.active,
.sidebar nav button:hover {
  background: #4338ca;
  color: #fff;
}

.nav-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.btn-sair {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: #dc2626;
  color: #fff;
  border: none;
  padding: 11px;
  border-radius: 10px;
  cursor: pointer;
  font-weight: 700;
  white-space: nowrap;
}

.content {
  flex: 1;
  min-width: 0;
  padding: 20px;
  overflow-y: auto;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
}

.header h1 {
  margin: 0;
  font-size: 20px;
}

.notificacoes-badge {
  background: #dc2626;
  color: #fff;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: bold;
  white-space: nowrap;
}

.alerta-proximidade {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin: 0 0 16px;
  padding: 14px 18px;
  border: 2px solid #dc2626;
  border-radius: 12px;
  color: #7f1d1d;
  background: #fef2f2;
  box-shadow: 0 4px 14px rgba(220, 38, 38, 0.2);
}

.alerta-proximidade p { margin: 6px 0 0; font-size: 13px; }
.alerta-proximidade button { border: 0; background: transparent; color: inherit; font-size: 24px; cursor: pointer; }

.kpis {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(145px, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.kpi {
  background: #fff;
  padding: 14px;
  border-radius: 12px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
}

.kpi span {
  display: block;
  font-size: 12px;
  color: #64748b;
}

.kpi strong {
  font-size: 22px;
}

.kpi.critico strong {
  color: #dc2626;
}

.card {
  background: #fff;
  padding: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  margin-bottom: 18px;
}

.card h3 {
  margin: 0 0 12px;
  font-size: 16px;
}

.form-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
}

.form-grid input,
.form-grid select,
.filtro-bar input,
.select-chat {
  padding: 11px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  flex: 1;
  min-width: 180px;
  font-size: 16px;
}

.select-chat {
  width: 100%;
  margin-bottom: 12px;
}

.filtro-bar {
  margin-bottom: 14px;
  display: flex;
}

.table-wrap {
  width: 100%;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}

table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 8px;
  font-size: 14px;
  min-width: 580px;
}

th,
td {
  padding: 10px;
  border-bottom: 1px solid #e2e8f0;
  text-align: left;
}

.tr-critico {
  background: #fef2f2;
}

.badge-danger {
  background: #dc2626;
  color: #fff;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: bold;
  white-space: nowrap;
}

.badge-ok {
  color: #64748b;
  font-size: 12px;
}

.btn-primary {
  background: #6d28d9;
  color: #fff;
  border: none;
  padding: 11px 16px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
}

.btn-primary:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-sm {
  background: #0284c7;
  color: #fff;
  border: none;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
}

.btn-sm:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.btn-sm.verde {
  background: #16a34a;
}

.btn-sm.perigo {
  background: #dc2626;
}

.btn-sm.perigo:hover:not(:disabled) {
  background: #b91c1c;
}

.notif-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border-radius: 8px;
  background: #f8fafc;
  margin-bottom: 8px;
  border-left: 4px solid #64748b;
}

.notif-item.alerta {
  background: #fef2f2;
  border-left-color: #dc2626;
}

.notif-item p {
  margin: 4px 0 0;
  font-size: 13px;
}

.chat-box {
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 12px;
}

.msg {
  padding: 10px 12px;
  background: #f1f5f9;
  border-radius: 10px;
  margin-bottom: 8px;
  font-size: 14px;
}

.msg.minha {
  background: #ede9fe;
}

.chat-form {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.chat-form input {
  flex: 1;
  padding: 11px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 16px;
}

@media (max-width: 768px) {
  .layout {
    flex-direction: column;
  }

  .mobile-bar {
    display: flex;
    align-items: center;
    gap: 12px;
    position: sticky;
    top: 0;
    z-index: 900;
    background: #1e1b4b;
    color: #fff;
    padding: 10px 14px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  }

  .btn-menu-mobile {
    background: rgba(255, 255, 255, 0.14);
    color: #fff;
    border: none;
    border-radius: 8px;
    width: 42px;
    height: 42px;
    font-size: 20px;
    cursor: pointer;
  }

  .mobile-brand {
    display: flex;
    flex-direction: column;
    flex: 1;
  }

  .mobile-brand strong {
    font-size: 16px;
  }

  .mobile-brand span {
    font-size: 11px;
    color: #a5b4fc;
  }

  .mobile-badge {
    background: #dc2626;
    color: #fff;
    font-size: 12px;
    font-weight: 700;
    padding: 4px 10px;
    border-radius: 999px;
  }

  .backdrop {
    position: fixed;
    inset: 0;
    background: rgba(15, 23, 42, 0.55);
    z-index: 999;
  }

  .sidebar {
    position: fixed;
    top: 0;
    left: 0;
    bottom: 0;
    width: 260px !important;
    padding: 16px 12px !important;
    transform: translateX(-100%);
  }

  .sidebar.aberta-mobile {
    transform: translateX(0);
  }

  .content {
    padding: 14px;
  }

  .header {
    flex-direction: column;
    align-items: flex-start;
  }

  .header h1 {
    font-size: 18px;
  }

  .kpis {
    grid-template-columns: 1fr 1fr;
  }

  .form-grid {
    flex-direction: column;
  }

  .form-grid input,
  .form-grid select,
  .form-grid button {
    width: 100%;
  }

  .notif-item {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
