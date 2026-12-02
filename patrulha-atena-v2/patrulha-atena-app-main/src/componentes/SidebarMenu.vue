<template>
  <!-- Barra superior visível apenas no celular -->
  <header class="mobile-topbar">
    <button
      type="button"
      class="btn-toggle-mobile"
      @click="abertaMobile = !abertaMobile"
      aria-label="Abrir menu"
    >
      {{ abertaMobile ? '✕' : '☰' }}
    </button>
    <span class="mobile-title">Patrulha Atena</span>
  </header>

  <!-- Fundo escuro ao abrir no celular -->
  <div
    v-if="abertaMobile"
    class="sidebar-backdrop"
    @click="abertaMobile = false"
  ></div>

  <aside
    class="sidebar"
    :class="{
      minimizada: minimizada,
      'aberta-mobile': abertaMobile
    }"
  >
    <div class="sidebar-header">
      <div v-if="!minimizada" class="brand-info">
        <strong>Patrulha Atena</strong>
        <small>PMBA • Brumado</small>
      </div>

      <!-- Botão padrão de minimizar/expandir -->
      <button
        type="button"
        class="btn-minimizar"
        @click="alternarSidebar"
        :title="minimizada ? 'Expandir menu' : 'Minimizar menu'"
      >
        {{ minimizada ? '»' : '«' }}
      </button>
    </div>

    <nav class="sidebar-nav">
      <slot :minimizada="minimizada" :fecharMobile="() => (abertaMobile = false)">
        <!-- Itens de exemplo caso não passe via slot -->
        <router-link to="/policia" class="nav-item" @click="abertaMobile = false">
          <span class="icon">🚓</span>
          <span v-if="!minimizada" class="label">Painel Operacional</span>
        </router-link>
        <router-link to="/mulher" class="nav-item" @click="abertaMobile = false">
          <span class="icon">🛡️</span>
          <span v-if="!minimizada" class="label">Área Protegida</span>
        </router-link>
      </slot>
    </nav>

    <div class="sidebar-footer">
      <button type="button" class="btn-sair" @click="sair">
        <span class="icon">🚪</span>
        <span v-if="!minimizada" class="label">Sair</span>
      </button>
    </div>
  </aside>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const minimizada = ref(false);
const abertaMobile = ref(false);

onMounted(() => {
  // No celular já inicia recolhida; no desktop respeita a última escolha
  if (window.innerWidth <= 768) {
    minimizada.value = false;
    abertaMobile.value = false;
  } else {
    minimizada.value = localStorage.getItem('sidebar_minimizada') === 'true';
  }
});

const alternarSidebar = () => {
  if (window.innerWidth <= 768) {
    abertaMobile.value = false;
    return;
  }
  minimizada.value = !minimizada.value;
  localStorage.setItem('sidebar_minimizada', String(minimizada.value));
};

const sair = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('usuario');
  router.push('/login');
};
</script>

<style scoped>
.mobile-topbar {
  display: none;
}

.sidebar {
  width: 250px;
  min-height: 100dvh;
  background: #312e81;
  color: #fff;
  display: flex;
  flex-direction: column;
  transition: width 0.22s ease, transform 0.25s ease;
  flex-shrink: 0;
  z-index: 1000;
}

.sidebar.minimizada {
  width: 72px;
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 14px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
  min-height: 64px;
}

.sidebar.minimizada .sidebar-header {
  justify-content: center;
}

.brand-info {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  white-space: nowrap;
}

.brand-info strong {
  font-size: 16px;
}

.brand-info small {
  font-size: 12px;
  color: #c7d2fe;
}

.btn-minimizar {
  background: rgba(255, 255, 255, 0.14);
  color: #fff;
  border: none;
  border-radius: 8px;
  width: 36px;
  height: 36px;
  min-height: 36px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
}

.btn-minimizar:hover {
  background: rgba(255, 255, 255, 0.25);
}

.sidebar-nav {
  flex: 1;
  padding: 12px 10px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

:deep(.nav-item) {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 10px;
  color: #e0e7ff;
  text-decoration: none;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
}

:deep(.nav-item:hover),
:deep(.nav-item.router-link-active) {
  background: rgba(255, 255, 255, 0.16);
  color: #fff;
}

.sidebar.minimizada :deep(.nav-item) {
  justify-content: center;
  padding: 12px 0;
}

.icon {
  font-size: 18px;
  flex-shrink: 0;
}

.sidebar-footer {
  padding: 12px 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.12);
}

.btn-sair {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 10px;
  background: rgba(220, 38, 38, 0.22);
  color: #fecaca;
  border: 1px solid rgba(248, 113, 113, 0.35);
  border-radius: 10px;
  font-weight: 600;
  cursor: pointer;
}

/* Adaptação para celular: inicia minimizada/oculta e abre sobre a tela */
@media (max-width: 768px) {
  .mobile-topbar {
    display: flex;
    align-items: center;
    gap: 12px;
    position: sticky;
    top: 0;
    z-index: 900;
    background: #312e81;
    color: #fff;
    padding: 10px 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  }

  .btn-toggle-mobile {
    background: rgba(255, 255, 255, 0.15);
    color: #fff;
    border: none;
    border-radius: 8px;
    width: 42px;
    height: 42px;
    font-size: 20px;
    cursor: pointer;
  }

  .mobile-title {
    font-weight: 700;
    font-size: 16px;
  }

  .sidebar {
    position: fixed;
    top: 0;
    left: 0;
    bottom: 0;
    width: 260px !important;
    transform: translateX(-100%);
  }

  .sidebar.aberta-mobile {
    transform: translateX(0);
  }

  .sidebar-backdrop {
    position: fixed;
    inset: 0;
    background: rgba(15, 23, 42, 0.55);
    z-index: 999;
  }
}
</style>
