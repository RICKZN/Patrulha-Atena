import { createRouter, createWebHistory } from 'vue-router';
import LoginView from '../views/Login.vue';
import PoliciaView from '../views/ModuloPolicia.vue';
import MulherView from '../views/ModuloMulher.vue';

const routes = [
  {
    path: '/',
    name: 'Login',
    component: Login,
    meta: { guestOnly: true }
  },
  {
    path: '/policia',
    name: 'Policia',
    component: ModuloPolicia,
    meta: { requiresAuth: true, role: 'AGENTE' }
  },
  {
    path: '/mulher',
    name: 'Mulher',
    component: ModuloMulher,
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

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');
  const usuario = JSON.parse(localStorage.getItem('usuario') || 'null');
  const autenticado = Boolean(token && usuario);


  if (to.meta.requiresAuth && !autenticado) {
    return next('/');
  }


  if (to.meta.guestOnly && autenticado) {
    return next(usuario.perfil === 'AGENTE' ? '/policia' : '/mulher');
  }


  if (to.meta.role && autenticado && usuario.perfil !== to.meta.role) {
    return next(usuario.perfil === 'AGENTE' ? '/policia' : '/mulher');
  }


  return next();
});

export default router;
