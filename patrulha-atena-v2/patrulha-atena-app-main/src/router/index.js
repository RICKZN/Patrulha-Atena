import { createRouter, createWebHistory } from 'vue-router';

// Localiza automaticamente os componentes dentro de src/ (telas, paginas, views, etc.)
const componentes = import.meta.glob('../**/*.vue');

const buscarTela = (palavraChave) => {
  const caminho = Object.keys(componentes).find((path) =>
    path.toLowerCase().includes(palavraChave.toLowerCase())
  );
  return caminho ? componentes[caminho] : () => Promise.resolve({ template: '<div>Tela não encontrada</div>' });
};

const routes = [
  {
    path: '/',
    name: 'Login',
    component: buscarTela('login'),
    meta: { guestOnly: true }
  },
  {
    path: '/policia',
    name: 'Policia',
    component: buscarTela('policia'),
    meta: { requiresAuth: true, role: 'AGENTE' }
  },
  {
    path: '/mulher',
    name: 'Mulher',
    component: buscarTela('mulher'),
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

  if (to.meta.requiresAuth && !sessao) {
    return to.path === '/' ? next() : next('/');
  }

  if (sessao) {
    const rotaPadrao = sessao.perfil === 'AGENTE' ? '/policia' : '/mulher';

    if (to.meta.guestOnly) {
      return to.path === rotaPadrao ? next() : next(rotaPadrao);
    }

    if (to.meta.role && sessao.perfil && sessao.perfil !== to.meta.role) {
      return to.path === rotaPadrao ? next() : next(rotaPadrao);
    }
  }

  return next();
});

export default router;
