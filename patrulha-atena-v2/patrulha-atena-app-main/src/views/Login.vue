<template>
  <div class="auth-bg">
    <div class="auth-card">
      <div class="brand">
        <h1>Patrulha Atena</h1>
        <p>Ronda Maria da Penha — Brumado / BA</p>
      </div>

      <form @submit.prevent="entrar">
        <label>E-mail</label>
        <input v-model="email" type="email" required placeholder="usuario@exemplo.com" />

        <label>Senha</label>
        <input v-model="senha" type="password" required placeholder="******" />

        <button type="submit" class="btn-login" :disabled="carregando">
          {{ carregando ? 'Entrando...' : 'Acessar Plataforma' }}
        </button>
      </form>

      <p v-if="erro" class="msg-erro">{{ erro }}</p>

      <div class="demo-box">
        <span>Perfis de Demonstracao (PPA 2026):</span>
        <div class="demo-btns">
          <button type="button" @click="setDemo('agente@patrulhaatena.ba.gov.br')">Agente PM</button>
          <button type="button" @click="setDemo('maria@exemplo.com')">Mulher Assistida</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';

const router = useRouter();
const email = ref('');
const senha = ref('');
const erro = ref('');
const carregando = ref(false);

const setDemo = (e) => {
  email.value = e;
  senha.value = '123456';
};

const entrar = async () => {
  erro.value = '';
  carregando.value = true;
  try {
    const { data } = await api.post('/auth/login', { email: email.value, senha: senha.value });
    localStorage.setItem('token', data.token);
    localStorage.setItem('usuario', JSON.stringify(data));
    router.push(data.perfil === 'AGENTE' ? '/policia' : '/mulher');
  } catch {
    erro.value = 'Credenciais invalidas ou servidor back-end offline (porta 8080).';
  } finally {
    carregando.value = false;
  }
};
</script>

<style scoped>
.auth-bg { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #312e81, #6d28d9); padding: 20px; }
.auth-card { background: #fff; padding: 34px; border-radius: 14px; width: 100%; max-width: 420px; box-shadow: 0 12px 32px rgba(0,0,0,0.25); }
.brand { text-align: center; margin-bottom: 24px; }
.brand h1 { margin: 0; color: #4c1d95; font-size: 26px; }
.brand p { margin: 4px 0 0; color: #64748b; font-size: 14px; }
label { display: block; font-weight: 600; font-size: 14px; margin-bottom: 6px; }
input { width: 100%; padding: 11px; border: 1px solid #cbd5e1; border-radius: 8px; margin-bottom: 16px; }
.btn-login { width: 100%; padding: 12px; background: #6d28d9; color: #fff; border: none; border-radius: 8px; font-weight: bold; font-size: 15px; cursor: pointer; }
.msg-erro { color: #dc2626; font-size: 13px; text-align: center; margin-top: 12px; }
.demo-box { margin-top: 22px; padding-top: 16px; border-top: 1px solid #e2e8f0; text-align: center; font-size: 13px; color: #475569; }
.demo-btns { display: flex; gap: 10px; justify-content: center; margin-top: 10px; }
.demo-btns button { flex: 1; padding: 8px; background: #f1f5f9; border: 1px solid #cbd5e1; border-radius: 6px; cursor: pointer; font-weight: 600; }
</style>
