import { createRouter, createWebHistory } from 'vue-router';
import { authStore } from '../store/auth';
import Login from '../pages/Login.vue';
import Dashboard from '../pages/Dashboard.vue';
import Loans from '../pages/Loans.vue';
import Providers from '../pages/Providers.vue';
import Reviews from '../pages/Reviews.vue';
import Users from '../pages/Users.vue';

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: Dashboard,
    meta: { requiresAuth: true }
  },
  {
    path: '/prestamos',
    name: 'Loans',
    component: Loans,
    meta: { requiresAuth: true }
  },
  {
    path: '/proveedores',
    name: 'Providers',
    component: Providers,
    meta: { requiresAuth: true }
  },
  {
    path: '/reseñas',
    name: 'Reviews',
    component: Reviews,
    meta: { requiresAuth: true }
  },
  {
    path: '/usuarios',
    name: 'Users',
    component: Users,
    meta: { requiresAuth: true, adminOnly: true }
  },
  // Redireccionar cualquier otra ruta no válida al login o dashboard
  {
    path: '/:pathMatch(.*)*',
    redirect: () => authStore.isAuthenticated ? '/dashboard' : '/login'
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

// Guardias de navegación (Protección de rutas)
router.beforeEach((to, from, next) => {
  // Inicializamos el estado desde localStorage antes de evaluar
  authStore.initialize();

  const isAuth = authStore.isAuthenticated;
  const user = authStore.user;

  if (to.meta.requiresAuth && !isAuth) {
    // Si la ruta requiere autenticación y el usuario no está logueado
    next('/login');
  } else if (to.meta.adminOnly && (!user || user.role !== 0)) {
    // Si la ruta es exclusiva de Admin y el usuario no tiene rol 0 (ADMIN)
    next('/dashboard');
  } else if (to.path === '/login' && isAuth) {
    // Si el usuario ya está autenticado y quiere entrar al login, redirigir al dashboard
    next('/dashboard');
  } else {
    next();
  }
});

export default router;
