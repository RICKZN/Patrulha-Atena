import { createRouter, createWebHistory } from 'vue-router';
import LoginView from '../telas/LoginView.vue';
import PoliciaView from '../telas/PoliciaView.vue';
import MulherView from '../telas/MulherView.vue';

const routes = [
  {
    path: '/',
    name: 'Login',
    component: LoginView,
    meta: { guestOnly: true }
  },
  {
    path: '/policia',
    name: 'Policia',
    component: PoliciaView,
    meta: { requiresAuth: true, role: 'AGENTE' }
  },
  {
    path: '/mulher',
    name: 'Mulher',
    component: MulherView,
    meta: { requiresAuth: true, role: 'VITIMA' }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

function obterSessao() {
  try {
    const token = localStorage.getItem('token');
    const rawUser = localStorage.getItem('usuario');
    if (!token || !rawUser || rawUser === 'undefined') return null;

    const usuario = JSON.parse(rawUser);
    if (!usuario || typeof usuario !== 'object') return null;

    // Aceita tanto 'perfil' quanto 'role' e remove prefixo 'ROLE_' se existir
    const perfilBruto = String(usuario.perfil || usuario.role || '').replace('ROLE_', '');
    return { token, usuario, perfil: perfilBruto };
  } catch {
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
    return null;
  }
}

router.beforeEach((to, from, next) => {
  const sessao = obterSessao();

  // 1. Não está logado e tentou acessar rota protegida
  if (to.meta.requiresAuth && !sessao) {
    return to.path === '/' ? next() : next('/');
  }

  if (sessao) {
    const rotaPadrao = sessao.perfil === 'AGENTE' ? '/policia' : '/mulher';

    // 2. Já está logado e acessou o Login ('/')
    if (to.meta.guestOnly) {
      return to.path === rotaPadrao ? next() : next(rotaPadrao);
    }

    // 3. Está logado mas em rota de outro perfil (evita loop verificando to.path)
    if (to.meta.role && sessao.perfil && sessao.perfil !== to.meta.role) {
      return to.path === rotaPadrao ? next() : next(rotaPadrao);
    }
  }

  return next();
});

export default router;
