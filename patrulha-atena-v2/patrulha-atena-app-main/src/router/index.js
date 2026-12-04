import { createRouter, createWebHistory } from 'vue-router';
import LoginView from '../views/LoginView.vue';
import PoliciaView from '../views/PoliciaView.vue';
import MulherView from '../views/MulherView.vue';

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

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');
  const usuario = JSON.parse(localStorage.getItem('usuario') || 'null');
  const autenticado = Boolean(token && usuario);

  // 1. Se a rota exige login e não há sessão salva, vai para o Login
  if (to.meta.requiresAuth && !autenticado) {
    return next('/');
  }

  // 2. Se já está logado e tentou abrir '/' (Login), manda direto para o painel dele
  if (to.meta.guestOnly && autenticado) {
    return next(usuario.perfil === 'AGENTE' ? '/policia' : '/mulher');
  }

  // 3. Garante que um perfil não acesse a tela do outro
  if (to.meta.role && autenticado && usuario.perfil !== to.meta.role) {
    return next(usuario.perfil === 'AGENTE' ? '/policia' : '/mulher');
  }

  // 4. Caso contrário, permanece exatamente na página em que estava
  return next();
});

export default router;
