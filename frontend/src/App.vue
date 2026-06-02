<template>
  <div :style="appLayout">
    <!-- Barra lateral de navegación (se muestra solo si el usuario está autenticado y no está en la vista de Login) -->
    <Sidebar v-if="showSidebar" />
    
    <!-- Contenido principal de cada página -->
    <main :style="mainContent">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { useRoute } from 'vue-router';
import Sidebar from './components/Sidebar.vue';
import { authStore } from './store/auth';

const route = useRoute();

// Mostrar sidebar si hay sesión activa y no estamos en la página de login
const showSidebar = computed(() => {
  return authStore.isAuthenticated && route.path !== '/login' && route.path !== '/';
});

// Estilos dinámicos para el layout general
const appLayout = computed(() => {
  return showSidebar.value ? {
    display: 'flex',
    minHeight: '100vh',
    width: '100%'
  } : {
    display: 'block',
    minHeight: '100vh',
    width: '100%'
  };
});

// Estilos dinámicos para el contenedor principal
const mainContent = computed(() => {
  return showSidebar.value ? {
    flex: 1,
    padding: '1.5rem',
    display: 'flex',
    flexDirection: 'column',
    overflowY: 'auto',
    maxHeight: '100vh'
  } : {
    width: '100%',
    minHeight: '100vh'
  };
});
</script>
