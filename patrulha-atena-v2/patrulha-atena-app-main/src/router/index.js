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
    localStorage.clear();
  }

  const logado = Boolean(token && usuario && usuario.perfil);

  if (to.meta.requiresAuth && !logado) {
    return next('/');
  }

  if (to.path === '/' && logado) {
    return next(usuario.perfil === 'AGENTE' ? '/policia' : '/mulher');
  }

  return next();
});

export default router;
