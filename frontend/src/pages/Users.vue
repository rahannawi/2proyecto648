<template>
  <div>
    <!-- Encabezado -->
    <header style="margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center;">
      <div>
        <h1 style="font-size: 1.875rem; font-weight: 700; color: var(--text-light);">Gestión de Usuarios</h1>
        <p style="color: var(--text-muted); margin-top: 0.25rem;">Administradores y Usuarios del sistema</p>
      </div>
      <button class="btn-primary" @click="showModal = true">+ Añadir Usuario</button>
    </header>

    <!-- Tabla de Usuarios registrados (en Glassmorphism) -->
    <div class="glass-panel animate-fade-in" style="padding: 1.5rem; overflow-x: auto;">
      <div v-if="loading" style="text-align: center; padding: 2rem; color: var(--text-muted);">
        Cargando usuarios...
      </div>
      <div v-else>
        <table class="custom-table">
          <thead>
            <tr>
              <th>Nombre</th>
              <th>Email</th>
              <th>Rol</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="users.length === 0">
              <td colspan="4" style="text-align: center; padding: 2rem; color: var(--text-muted);">No hay usuarios registrados</td>
            </tr>
            <tr v-else v-for="item in users" :key="item.id">
              <td style="font-weight: 500; color: var(--text-light);">{{ item.name }}</td>
              <td>{{ item.email }}</td>
              
              <!-- Rol con color adaptativo -->
              <td>
                <span class="badge" :class="roleBadgeClass(item.role)">
                  {{ roleLabel(item.role) }}
                </span>
              </td>
              
              <td>
                <button 
                  style="background: none; border: none; color: var(--primary-color); cursor: pointer; font-weight: 600;" 
                  @click="openDetails(item)"
                >
                  Ver detalle
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- MODAL 1: REGISTRO DE NUEVO USUARIO (AÑADIR PERSONAL) -->
    <div v-if="showModal" class="modal-overlay">
      <div class="glass-panel modal-content" style="background-color: var(--bg-dark);">
        <h2 style="margin-bottom: 1.5rem; color: var(--text-light);">Nuevo Usuario</h2>
        <form @submit.prevent="handleSubmit">
          <input required class="input-field" placeholder="Nombre completo" v-model="newUser.name" />
          <input required type="email" class="input-field" placeholder="Correo Electrónico" v-model="newUser.email" />
          <input required type="password" class="input-field" placeholder="Contraseña" v-model="newUser.passwordHash" />
          
          <!-- Selector de Rol -->
          <label style="font-size: 0.75rem; color: var(--text-muted); display: block; margin-bottom: 0.25rem;">Rol de acceso:</label>
          <select class="select-field" v-model="newUser.role">
            <option :value="2">Usuario</option>
            <option :value="1">Técnico</option>
            <option :value="0">Administrador</option>
          </select>
          
          <div style="display: flex; gap: 1rem; margin-top: 1.5rem;">
            <button type="button" class="btn-secondary" style="flex: 1;" @click="showModal = false">Cancelar</button>
            <button type="submit" class="btn-primary" style="flex: 1;">Guardar</button>
          </div>
        </form>
      </div>
    </div>

    <!-- MODAL 2: VER DETALLES DEL USUARIO Y SU CONTRASEÑA -->
    <div v-if="selectedUser" class="modal-overlay">
      <div class="glass-panel modal-content" style="background-color: var(--bg-dark); max-width: 450px;">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem;">
          <h2 style="margin: 0; color: var(--text-light);">Detalles del Usuario</h2>
          <button style="background: none; border: none; color: var(--text-muted); cursor: pointer; font-size: 1.5rem;" @click="selectedUser = null">&times;</button>
        </div>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; color: var(--text-light); margin-bottom: 1.5rem;">
          <div><strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">ID:</strong> #{{ selectedUser.id }}</div>
          <div><strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">Nombre:</strong> {{ selectedUser.name }}</div>
          <div style="grid-column: 1 / -1;"><strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">Correo Electrónico:</strong> {{ selectedUser.email }}</div>
          <div>
            <strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">Rol:</strong>
            <span class="badge" :class="roleBadgeClass(selectedUser.role)" style="margin-top: 0.25rem;">
              {{ roleLabel(selectedUser.role) }}
            </span>
          </div>
          <div>
            <strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">Contraseña:</strong>
            <span style="font-family: monospace; font-size: 0.9rem; color: #fbbf24; fontWeight: 600;">
              {{ selectedUser.passwordHash || '—' }}
            </span>
          </div>
        </div>
        <div style="text-align: right;">
          <button class="btn-primary" @click="selectedUser = null">Cerrar</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';

const users = ref([]);
const loading = ref(true);
const showModal = ref(false);
const selectedUser = ref(null);

const newUser = ref({
  name: '',
  email: '',
  passwordHash: '',
  role: 2 // Por defecto Usuario
});

// Cargar usuarios
const fetchUsers = async () => {
  try {
    const res = await fetch('http://localhost:5219/api/Users');
    const data = await res.json();
    users.value = data;
  } catch (err) {
    console.error('Error fetching users:', err);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchUsers();
});

// Registrar usuario
const handleSubmit = async () => {
  try {
    const payload = {
      name: newUser.value.name,
      email: newUser.value.email,
      passwordHash: newUser.value.passwordHash,
      role: newUser.value.role // El backend mapeará automáticamente este ordinal a su correspondiente Enum en Java
    };

    const res = await fetch('http://localhost:5219/api/Users', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    if (res.ok) {
      showModal.value = false;
      newUser.value = { name: '', email: '', passwordHash: '', role: 2 };
      fetchUsers();
    }
  } catch (err) {
    console.error('Error creating user:', err);
  }
};

// Ver detalles
const openDetails = (user) => {
  selectedUser.value = user;
};

// Clases CSS para badges de roles
const roleBadgeClass = (role) => {
  const roleCode = typeof role === 'string' ? parseRoleString(role) : role;
  if (roleCode === 0 || role === 'ADMIN') return 'badge-info';
  if (roleCode === 1 || role === 'TECNICO') return 'badge-warning';
  return 'badge-secondary';
};

const roleLabel = (role) => {
  if (role === 0 || role === 'ADMIN') return 'Admin';
  if (role === 1 || role === 'TECNICO') return 'Técnico';
  return 'Usuario';
};

const parseRoleString = (roleStr) => {
  if (roleStr === 'ADMIN') return 0;
  if (roleStr === 'TECNICO') return 1;
  return 2;
};
</script>
