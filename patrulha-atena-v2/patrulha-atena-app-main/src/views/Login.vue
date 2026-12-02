<template>
  <div class="auth-bg">
    <div class="auth-card">
      <div class="brand">
        <div class="badge">PMBA • Brumado / BA</div>
        <h1>Patrulha Atena</h1>
        <p>Ronda Maria da Penha</p>
      </div>

      <form @submit.prevent="entrar">
        <label for="email">E-mail</label>
        <input
          id="email"
          v-model="email"
          type="email"
          inputmode="email"
          autocomplete="email"
          autocapitalize="none"
          required
          placeholder="usuario@exemplo.com"
        />

        <label for="senha">Senha</label>
        <div class="senha-wrapper">
          <input
            id="senha"
            v-model="senha"
            :type="mostrarSenha ? 'text' : 'password'"
            autocomplete="current-password"
            required
            placeholder="******"
          />
          <button
            type="button"
            class="btn-ver-senha"
            @click="mostrarSenha = !mostrarSenha"
          >
            {{ mostrarSenha ? 'Ocultar' : 'Ver' }}
          </button>
        </div>

        <button type="submit" class="btn-login" :disabled="carregando">
          {{ carregando ? 'Acessando...' : 'Acessar Plataforma' }}
        </button>
      </form>

      <p v-if="erro" class="msg-erro">{{ erro }}</p>

      <div class="demo-box">
        <span>Acesso Rápido (Demonstração):</span>
        <div class="demo-btns">
          <button type="button" @click="setDemo('agente@patrulhaatena.ba.gov.br')">
            🚓 Agente PM
          </button>
          <button type="button" @click="setDemo('maria@exemplo.com')">
            🛡️ Mulher Assistida
          </button>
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
const mostrarSenha = ref(false);
const erro = ref('');
const carregando = ref(false);

const setDemo = (e) => {
  email.value = e;
  senha.value = '123456';
  erro.value = '';
};

const entrar = async () => {
  erro.value = '';
  carregando.value = true;
  try {
    const { data } = await api.post('/auth/login', {
      email: email.value.trim(),
      senha: senha.value
    });
    localStorage.setItem('token', data.token);
    localStorage.setItem('usuario', JSON.stringify(data));
    router.push(data.perfil === 'AGENTE' ? '/policia' : '/mulher');
  } catch (err) {
    if (err.response && (err.response.status === 401 || err.response.status === 403)) {
      erro.value = 'E-mail ou senha incorretos.';
    } else {
      erro.value = 'Não foi possível conectar ao servidor. Verifique sua internet e tente novamente.';
    }
  } finally {
    carregando.value = false;
  }
};
</script>

<style scoped>
.auth-bg {
  min-height: 100dvh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #312e81, #6d28d9);
  padding: 16px;
}

.auth-card {
  background: #fff;
  padding: 28px 22px;
  border-radius: 16px;
  width: 100%;
  max-width: 420px;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.25);
}

.brand {
  text-align: center;
  margin-bottom: 24px;
}

.badge {
  display: inline-block;
  background: #ede9fe;
  color: #5b21b6;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.4px;
  padding: 4px 10px;
  border-radius: 999px;
  margin-bottom: 8px;
}

.brand h1 {
  margin: 0;
  color: #4c1d95;
  font-size: 25px;
}

.brand p {
  margin: 4px 0 0;
  color: #64748b;
  font-size: 14px;
}

label {
  display: block;
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 6px;
  color: #1e293b;
}

input {
  width: 100%;
  padding: 12px 14px;
  border: 1.5px solid #cbd5e1;
  border-radius: 10px;
  margin-bottom: 16px;
  font-size: 16px;
  transition: border-color 0.2s;
}

input:focus {
  outline: none;
  border-color: #6d28d9;
}

.senha-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.senha-wrapper input {
  margin-bottom: 0;
  padding-right: 72px;
}

.btn-ver-senha {
  position: absolute;
  right: 8px;
  background: transparent;
  border: none;
  color: #6d28d9;
  font-weight: 600;
  font-size: 13px;
  padding: 6px 10px;
  min-height: 36px;
  cursor: pointer;
}

.btn-login {
  width: 100%;
  padding: 14px;
  background: #6d28d9;
  color: #fff;
  border: none;
  border-radius: 10px;
  font-weight: 700;
  font-size: 16px;
  cursor: pointer;
  transition: transform 0.1s, background 0.2s;
}

.btn-login:active:not(:disabled) {
  transform: scale(0.98);
  background: #5b21b6;
}

.btn-login:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.msg-erro {
  background: #fef2f2;
  color: #dc2626;
  border: 1px solid #fecaca;
  border-radius: 8px;
  padding: 10px 12px;
  font-size: 13px;
  text-align: center;
  margin-top: 14px;
}

.demo-box {
  margin-top: 22px;
  padding-top: 16px;
  border-top: 1px solid #e2e8f0;
  text-align: center;
  font-size: 13px;
  color: #475569;
}

.demo-btns {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.demo-btns button {
  flex: 1;
  padding: 10px 8px;
  background: #f8fafc;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  cursor: pointer;
  font-weight: 600;
  font-size: 13px;
  color: #1e293b;
}

.demo-btns button:active {
  background: #ede9fe;
  border-color: #8b5cf6;
}

@media (max-width: 360px) {
  .auth-card {
    padding: 22px 16px;
  }
  .demo-btns {
    flex-direction: column;
  }
}
</style>
