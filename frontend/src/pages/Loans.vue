<template>
  <div>
    <!-- Encabezado -->
    <header style="margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center;">
      <div>
        <h1 style="font-size: 1.875rem; font-weight: 700; color: var(--text-light);">Préstamos</h1>
        <p style="color: var(--text-muted); margin-top: 0.25rem;">Registro de asignaciones de equipos</p>
      </div>
      <!-- Solo el Técnico (role === 1) puede crear nuevos préstamos -->
      <button v-if="isTechnical" class="btn-primary" @click="handleOpenModal">
        + Nuevo Préstamo
      </button>
    </header>

    <!-- Tabla de Préstamos -->
    <div class="glass-panel animate-fade-in" style="padding: 1.5rem; overflow-x: auto;">
      <div v-if="loading" style="text-align: center; padding: 2rem; color: var(--text-muted);">
        Cargando préstamos...
      </div>
      <div v-else>
        <table class="custom-table">
          <thead>
            <tr>
              <th>Equipo</th>
              <th>Asignado A</th>
              <th>Aprobado Por</th>
              <th>Fecha Inicio</th>
              <th>Fecha Devolución</th>
              <th>Estado</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loans.length === 0">
              <td colspan="6" style="text-align: center; padding: 2rem; color: var(--text-muted);">
                No hay préstamos registrados
              </td>
            </tr>
            <tr v-else v-for="item in loans" :key="item.id">
              <td>
                <div style="font-weight: 500; color: var(--text-light);">
                  {{ item.equipment ? item.equipment.name : 'N/A' }}
                </div>
                <div style="font-size: 0.75rem; color: var(--text-muted);">
                  {{ item.equipment ? item.equipment.serialNumber : '' }}
                </div>
              </td>
              <td>{{ item.borrower ? item.borrower.name : '—' }}</td>
              <td>{{ item.approver ? item.approver.name : '—' }}</td>
              <td>{{ formatDate(item.startDate) }}</td>
              <td>{{ item.endDate ? formatDate(item.endDate) : '—' }}</td>
              <td>
                <span class="badge" :class="loanStatusBadgeClass(item.status)">
                  {{ item.status }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- MODAL REGISTRO NUEVO PRÉSTAMO (Técnico Only) -->
    <div v-if="showModal" class="modal-overlay">
      <div class="glass-panel modal-content" style="background-color: var(--bg-dark);">
        <h2 style="margin-bottom: 1.5rem; color: var(--text-light);">Nuevo Préstamo</h2>
        <form @submit.prevent="handleSubmit">
          
          <label style="display: block; margin-bottom: 0.5rem; font-size: 0.875rem; color: var(--text-muted);">
            Equipo a prestar
          </label>
          <!-- Mostrar solo equipos disponibles -->
          <select required class="select-field" v-model="newLoan.equipmentId">
            <option value="" disabled>Selecciona un equipo</option>
            <option 
              v-for="eq in availableEquipments" 
              :key="eq.id" 
              :value="eq.id"
            >
              {{ eq.name }} - {{ eq.serialNumber }}
            </option>
          </select>

          <label style="display: block; margin-bottom: 0.5rem; font-size: 0.875rem; color: var(--text-muted);">
            Asignar a Usuario
          </label>
          <select required class="select-field" v-model="newLoan.borrowerId">
            <option value="" disabled>Selecciona quién recibe</option>
            <option v-for="u in users" :key="u.id" :value="u.id">{{ u.name }}</option>
          </select>

          <label style="display: block; margin-bottom: 0.5rem; font-size: 0.875rem; color: var(--text-muted);">
            Aprobado por
          </label>
          <input 
            type="text" 
            class="input-field" 
            style="opacity: 0.8; cursor: not-allowed;" 
            :value="currentUser ? currentUser.name : ''" 
            disabled 
          />

          <label style="display: block; margin-bottom: 0.5rem; font-size: 0.875rem; color: var(--text-muted);">
            Fecha de Inicio
          </label>
          <input required type="date" class="input-field" v-model="newLoan.startDate" />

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

const loans = ref([]);
const equipments = ref([]);
const users = ref([]);
const loading = ref(true);
const showModal = ref(false);

const newLoan = ref({
  equipmentId: '',
  borrowerId: '',
  approverId: '',
  startDate: new Date().toISOString().split('T')[0]
});

const currentUser = computed(() => authStore.user);
const isTechnical = computed(() => currentUser.value && currentUser.value.role === 1);

// Filtrar equipos disponibles para el modal
const availableEquipments = computed(() => {
  return equipments.value.filter(eq => eq.status === 'Disponible');
});

// Cargar todos los datos necesarios
const fetchData = async () => {
  try {
    const [loansRes, equipmentsRes, usersRes] = await Promise.all([
      fetch('http://localhost:5219/api/Loans'),
      fetch('http://localhost:5219/api/Equipments'),
      fetch('http://localhost:5219/api/Users')
    ]);

    loans.value = await loansRes.json();
    equipments.value = await equipmentsRes.json();
    users.value = await usersRes.json();
  } catch (err) {
    console.error('Error fetching data:', err);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchData();
});

// Configurar formulario al abrir
const handleOpenModal = () => {
  newLoan.value = {
    equipmentId: '',
    borrowerId: '',
    approverId: currentUser.value ? currentUser.value.id : '',
    startDate: new Date().toISOString().split('T')[0]
  };
  showModal.value = true;
};

// Crear préstamo
const handleSubmit = async () => {
  try {
    const loanPayload = {
      startDate: new Date(newLoan.value.startDate).toISOString(),
      status: 'Activo',
      equipment: { id: parseInt(newLoan.value.equipmentId) },
      borrower: { id: parseInt(newLoan.value.borrowerId) },
      approver: { id: parseInt(newLoan.value.approverId) }
    };

    const res = await fetch('http://localhost:5219/api/Loans', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(loanPayload)
    });

    if (res.ok) {
      // 2. Modificar estado del equipo a "En uso"
      const selectedEq = equipments.value.find(eq => eq.id === parseInt(newLoan.value.equipmentId));
      if (selectedEq) {
        const updatedEquipment = {
          id: selectedEq.id,
          name: selectedEq.name,
          brand: selectedEq.brand,
          model: selectedEq.model,
          serialNumber: selectedEq.serialNumber,
          status: 'En uso',
          provider: selectedEq.provider ? { id: selectedEq.provider.id } : null
        };

        await fetch(`http://localhost:5219/api/Equipments/${selectedEq.id}`, {
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(updatedEquipment)
        });
      }

      showModal.value = false;
      fetchData(); // Recargar datos
    }
  } catch (err) {
    console.error('Error creating loan:', err);
  }
};

// Formateador de fecha simple
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleDateString();
};

// Clases de CSS para los badges de préstamos
const loanStatusBadgeClass = (status) => {
  if (status === 'Activo') return 'badge-info';
  if (status === 'Devuelto') return 'badge-success';
  if (status === 'Devuelto por Mantenimiento') return 'badge-danger';
  return 'badge-secondary';
};
</script>
