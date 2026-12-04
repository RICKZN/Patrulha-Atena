import { createRouter, createWebHistory } from 'vue-router';
import Login from '../views/Login.vue';
import ModuloPolicia from '../views/ModuloPolicia.vue';
import ModuloMulher from '../views/ModuloMulher.vue';

const routes = [
  {
    path: '/',
    name: 'Login',
    component: Login
  },
  {
    path: '/policia',
    name: 'Policia',
    component: ModuloPolicia,
    meta: { requiresAuth: true }
  },
  {
    path: '/mulher',
    name: 'Mulher',
    component: ModuloMulher,
    meta: { requiresAuth: true }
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

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');
  let usuario = null;

  try {
    usuario = JSON.parse(localStorage.getItem('usuario') || 'null');
  } catch {
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
  }

  const logado = Boolean(token && usuario);

  // Se não está logado e tenta abrir rota protegida -> volta para '/' (Login)
  if (to.meta.requiresAuth && !logado) {
    return next('/');
  }

  // Se já está logado e abre '/' (Login) -> vai direto para o painel dele
  if (to.path === '/' && logado) {
    return next(usuario.perfil === 'AGENTE' ? '/policia' : '/mulher');
  }

  // Ao recarregar (F5) em /policia ou /mulher, mantém na página atual
  return next();
});

export default router;
