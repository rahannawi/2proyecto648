<template>
  <div>
    <!-- Encabezado -->
    <header style="margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center;">
      <div>
        <h1 style="font-size: 1.875rem; font-weight: 700; color: var(--text-light);">Directorio de Proveedores</h1>
        <p style="color: var(--text-muted); margin-top: 0.25rem;">Gestión de contactos corporativos</p>
      </div>
      <!-- Lógica de Rol: Solo el Administrador (role === 0) puede registrar nuevos proveedores -->
      <button v-if="isAdmin" class="btn-primary" @click="showModal = true">
        + Añadir Proveedor
      </button>
    </header>

    <!-- Tabla de Proveedores -->
    <div class="glass-panel animate-fade-in" style="padding: 1.5rem; overflow-x: auto;">
      <div v-if="loading" style="text-align: center; padding: 2rem; color: var(--text-muted);">
        Cargando proveedores...
      </div>
      <div v-else>
        <table class="custom-table">
          <thead>
            <tr>
              <th>Empresa</th>
              <th>Contacto</th>
              <th>Teléfono</th>
              <th>Email</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="providers.length === 0">
              <td colspan="4" style="text-align: center; padding: 2rem; color: var(--text-muted);">
                No hay proveedores registrados
              </td>
            </tr>
            <tr v-else v-for="item in providers" :key="item.id">
              <td style="font-weight: 500; color: var(--text-light);">{{ item.name }}</td>
              <td>{{ item.contactName }}</td>
              <td>{{ item.phone }}</td>
              <td>{{ item.email }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- MODAL: REGISTRO DE NUEVO PROVEEDOR (Admin Only) -->
    <div v-if="showModal" class="modal-overlay">
      <div class="glass-panel modal-content" style="background-color: var(--bg-dark);">
        <h2 style="margin-bottom: 1.5rem; color: var(--text-light);">Nuevo Proveedor</h2>
        <form @submit.prevent="handleSubmit">
          <input required class="input-field" placeholder="Empresa" v-model="newProvider.name" />
          <input required class="input-field" placeholder="Nombre de Contacto" v-model="newProvider.contactName" />
          <input required class="input-field" placeholder="Teléfono" v-model="newProvider.phone" />
          <input required type="email" class="input-field" placeholder="Correo Electrónico" v-model="newProvider.email" />
          
          <!-- Botones -->
          <div style="display: flex; gap: 1rem; margin-top: 1.5rem;">
            <button type="button" class="btn-secondary" style="flex: 1;" @click="showModal = false">Cancelar</button>
            <button type="submit" class="btn-primary" style="flex: 1;">Guardar</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { authStore } from '../store/auth';

const providers = ref([]);
const loading = ref(true);
const showModal = ref(false);

const newProvider = ref({
  name: '',
  contactName: '',
  phone: '',
  email: ''
});

const isAdmin = computed(() => authStore.user && authStore.user.role === 0);

// Cargar proveedores
const fetchProviders = async () => {
  try {
    const res = await fetch('http://localhost:5219/api/Providers');
    const data = await res.json();
    providers.value = data;
  } catch (err) {
    console.error('Error fetching providers:', err);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchProviders();
});

// Guardar proveedor
const handleSubmit = async () => {
  try {
    const res = await fetch('http://localhost:5219/api/Providers', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(newProvider.value)
    });

    if (res.ok) {
      showModal.value = false;
      newProvider.value = { name: '', contactName: '', phone: '', email: '' };
      fetchProviders();
    }
  } catch (err) {
    console.error('Error creating provider:', err);
  }
};
</script>
