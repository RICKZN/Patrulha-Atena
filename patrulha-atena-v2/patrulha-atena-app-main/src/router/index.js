import { createRouter, createWebHistory } from 'vue-router';
import Login from '../views/Login.vue';
import ModuloPolicia from '../views/ModuloPolicia.vue';
import ModuloMulher from '../views/ModuloMulher.vue';

const routes = [
  { path: '/', name: 'Login', component: Login },
  { path: '/policia', name: 'ModuloPolicia', component: ModuloPolicia, meta: { role: 'AGENTE' } },
  { path: '/mulher', name: 'ModuloMulher', component: ModuloMulher, meta: { role: 'VITIMA' } }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to, from, next) => {
  const usuario = JSON.parse(localStorage.getItem('usuario') || 'null');
  if (to.meta.role) {
    if (!usuario) return next('/');
    if (usuario.perfil !== to.meta.role) {
      return next(usuario.perfil === 'AGENTE' ? '/policia' : '/mulher');
    }
  }
  next();
});

export default router;
