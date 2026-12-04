import { createRouter, createWebHistory } from 'vue-router';
import Login from '../views/Login.vue';
import ModuloPolicia from '../views/ModuloPolicia.vue';
import ModuloMulher from '../views/ModuloMulher.vue';

const routes = [
  { path: '/', component: Login },
  { path: '/policia', component: ModuloPolicia },
  { path: '/mulher', component: ModuloMulher }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;
