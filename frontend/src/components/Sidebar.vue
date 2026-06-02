<template>
  <aside class="glass-panel" :style="sidebarContainer">
    
    <!-- SECCIÓN DE CABECERA: Logotipo y Datos del Usuario -->
    <div style="display: flex; align-items: center; gap: 1rem; margin-bottom: 3rem;">
      <div style="display: flex; padding: 0.5rem; background-color: var(--primary-color); border-radius: 10px;">
        <Server :size="24" color="white" />
      </div>
      <div>
        <span style="font-size: 1.25rem; font-weight: 700; letter-spacing: -0.025em; display: block;">Net-Inventory</span>
        <span v-if="user" style="font-size: 0.75rem; color: var(--text-muted);">
          {{ roleName }} - {{ firstName }}
        </span>
      </div>
    </div>

    <!-- MENÚ DE NAVEGACIÓN -->
    <nav style="flex: 1;">
      <router-link to="/dashboard" v-slot="{ isActive }" style="text-decoration: none;">
        <div :style="isActive ? activeStyle : navStyle">
          <Archive :size="20" /> Equipos
        </div>
      </router-link>

      <router-link to="/prestamos" v-slot="{ isActive }" style="text-decoration: none;">
        <div :style="isActive ? activeStyle : navStyle">
          <FileText :size="20" /> Préstamos
        </div>
      </router-link>

      <router-link to="/proveedores" v-slot="{ isActive }" style="text-decoration: none;">
        <div :style="isActive ? activeStyle : navStyle">
          <Truck :size="20" /> Proveedores
        </div>
      </router-link>

      <router-link to="/reseñas" v-slot="{ isActive }" style="text-decoration: none;">
        <div :style="isActive ? activeStyle : navStyle">
          <MessageSquare :size="20" /> Reseñas
        </div>
      </router-link>

      <router-link v-if="isAdmin" to="/usuarios" v-slot="{ isActive }" style="text-decoration: none;">
        <div :style="isActive ? activeStyle : navStyle">
          <Users :size="20" /> Usuarios
        </div>
      </router-link>
    </nav>

    <!-- PIE DE LA BARRA LATERAL: Cerrar Sesión -->
    <div style="margin-top: auto; padding-top: 2rem; border-top: 1px solid var(--glass-border);">
      <a href="#" @click.prevent="handleLogout" :style="logoutStyle">
        <LogOut :size="20" /> Cerrar Sesión
      </a>
    </div>

  </aside>
</template>

<script setup>
import { computed } from 'vue';
import { useRouter } from 'vue-router';
import { Server, Users, Archive, FileText, Truck, LogOut, MessageSquare } from 'lucide-vue-next';
import { authStore } from '../store/auth';

const router = useRouter();

const user = computed(() => authStore.user);

const roleName = computed(() => {
  if (!user.value) return '';
  return user.value.role === 0 ? 'Admin' : user.value.role === 1 ? 'Técnico' : 'Usuario';
});

const firstName = computed(() => {
  if (!user.value) return '';
  return user.value.name.split(' ')[0];
});

const isAdmin = computed(() => {
  return user.value && user.value.role === 0;
});

const isNotUsuario = computed(() => {
  return user.value && user.value.role !== 2;
});

const handleLogout = () => {
  authStore.logout();
  router.push('/login');
};

// Estilos de la interfaz
const sidebarContainer = {
  width: '280px',
  margin: '1.5rem',
  padding: '1.5rem',
  display: 'flex',
  flexDirection: 'column',
  height: 'calc(100vh - 3rem)',
  boxSizing: 'border-box'
};

const navStyle = {
  display: 'flex',
  alignItems: 'center',
  gap: '0.75rem',
  padding: '0.875rem 1rem',
  borderRadius: '8px',
  color: 'var(--text-muted)',
  cursor: 'pointer',
  marginBottom: '0.5rem',
  transition: 'all 0.2s',
  fontWeight: '500'
};

const activeStyle = {
  ...navStyle,
  backgroundColor: 'var(--primary-color)',
  color: 'white',
  boxShadow: '0 4px 12px rgba(79, 70, 229, 0.3)'
};

const logoutStyle = {
  ...navStyle,
  color: '#ef4444',
  textDecoration: 'none',
  marginBottom: 0
};
</script>
