<template>
  <div>
    <!-- Encabezado de la página -->
    <header style="margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center;">
      <div>
        <h1 style="font-size: 1.875rem; font-weight: 700; color: var(--text-light);">Catálogo de Equipos</h1>
        <p style="color: var(--text-muted); margin-top: 0.25rem;">Gestión y consulta de inventario</p>
      </div>
      <!-- Lógica condicional de rol: solo el Administrador (role === 0) puede registrar equipos físicos -->
      <button v-if="isAdmin" class="btn-primary" @click="showRegisterModal = true">+ Registrar Equipo</button>
    </header>

    <!-- Barra de Filtros -->
    <div class="glass-panel" style="padding: 1rem; margin-bottom: 1.5rem; display: flex; gap: 1rem; flex-wrap: wrap;">
      <div style="flex: 1; min-width: 200px;">
        <input type="text" placeholder="Buscar por nombre, marca o serie..." class="input-field" style="margin-bottom: 0;" v-model="searchQuery" />
      </div>
      <div style="width: 180px;">
        <select class="select-field" style="margin-bottom: 0;" v-model="statusFilter">
          <option value="">Todos los estados</option>
          <option value="Disponible">Disponible</option>
          <option value="En uso">En uso</option>
          <option value="Mantenimiento">Mantenimiento</option>
        </select>
      </div>
    </div>

    <!-- Panel del Inventario en formato Glassmorphism -->
    <div class="glass-panel animate-fade-in" style="padding: 1.5rem; overflow-x: auto;">
      <div v-if="loading" style="text-align: center; padding: 2rem; color: var(--text-muted);">
        Cargando inventario...
      </div>
      <div v-else>
        <table class="custom-table">
          <thead>
            <tr>
              <th>Equipo</th>
              <th>Marca / Modelo</th>
              <th>N° Serie</th>
              <th>Estado</th>
              <th>Proveedor</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="filteredEquipments.length === 0">
              <td colspan="6" style="text-align: center; padding: 2rem; color: var(--text-muted);">
                No se encontraron equipos registrados
              </td>
            </tr>
            <tr v-else v-for="item in filteredEquipments" :key="item.id">
              <!-- Información del equipo -->
              <td>
                <div style="font-weight: 500; color: var(--text-light);">{{ item.name }}</div>
                <div style="font-size: 0.75rem; color: var(--text-muted);">ID: #{{ item.id }}</div>
              </td>
              <td>
                <span>{{ item.brand }}</span>
                <br />
                <span style="font-size: 0.75rem; color: var(--text-muted);">{{ item.model }}</span>
              </td>
              <td style="font-family: monospace;">{{ item.serialNumber }}</td>
              
              <!-- Estado físico con badge adaptativo -->
              <td>
                <span class="badge" :class="statusBadgeClass(item.status)">
                  {{ item.status }}
                </span>
              </td>
              <td style="font-size: 0.875rem;">{{ item.provider ? item.provider.name : 'N/A' }}</td>
              
              <!-- Botón de acciones para ver el modal de detalles -->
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

    <!-- MODAL 1: REGISTRO DE NUEVOS EQUIPOS (Admin Only) -->
    <div v-if="showRegisterModal" class="modal-overlay">
      <div class="glass-panel modal-content" style="background-color: var(--bg-dark);">
        <h2 style="margin-bottom: 1.5rem; color: var(--text-light);">Nuevo Equipo</h2>
        <form @submit.prevent="handleRegister">
          <input required class="input-field" placeholder="Nombre (Ej: Router, Laptop)" v-model="newEquipment.name" />
          <input required class="input-field" placeholder="Marca" v-model="newEquipment.brand" />
          <input required class="input-field" placeholder="Modelo" v-model="newEquipment.model" />
          <input required class="input-field" placeholder="Número de Serie" v-model="newEquipment.serialNumber" />
          
          <!-- Selector de estado inicial -->
          <label style="font-size: 0.75rem; color: var(--text-muted); display: block; margin-bottom: 0.25rem;">Estado Inicial:</label>
          <select class="select-field" v-model="newEquipment.status">
            <option value="Disponible">Disponible</option>
            <option value="Mantenimiento">Mantenimiento</option>
          </select>
          
          <!-- Selector de Proveedor relacional -->
          <label style="font-size: 0.75rem; color: var(--text-muted); display: block; margin-bottom: 0.25rem;">Proveedor:</label>
          <select required class="select-field" v-model="newEquipment.providerId">
            <option value="" disabled>Selecciona un proveedor</option>
            <option v-for="p in providers" :key="p.id" :value="p.id">{{ p.name }}</option>
          </select>
          
          <!-- Botones de acción -->
          <div style="display: flex; gap: 1rem; marginTop: 1.5rem;">
            <button type="button" class="btn-secondary" style="flex: 1;" @click="showRegisterModal = false">Cancelar</button>
            <button type="submit" class="btn-primary" style="flex: 1;">Guardar</button>
          </div>
        </form>
      </div>
    </div>

    <!-- MODAL 2: DETALLES DEL EQUIPO Y CAMBIO DE ESTADO FÍSICO -->
    <div v-if="selectedEquipment" class="modal-overlay">
      <div class="glass-panel modal-content" style="background-color: var(--bg-dark); max-width: 520px;">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem;">
          <h2 style="margin: 0; color: var(--text-light);">Detalles del Equipo</h2>
          <button style="background: none; border: none; color: var(--text-muted); cursor: pointer; font-size: 1.5rem;" @click="selectedEquipment = null">&times;</button>
        </div>
        
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; color: var(--text-light); margin-bottom: 1.5rem;">
          <div><strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">ID:</strong> #{{ selectedEquipment.id }}</div>
          <div><strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">Nombre:</strong> {{ selectedEquipment.name }}</div>
          <div><strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">Marca:</strong> {{ selectedEquipment.brand }}</div>
          <div><strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">Modelo:</strong> {{ selectedEquipment.model }}</div>
          <div><strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">N° Serie:</strong> <span style="font-family: monospace;">{{ selectedEquipment.serialNumber }}</span></div>
          
          <!-- LÓGICA DE ACTUALIZACIÓN DE ESTADOS FÍSICOS CON CIERRE AUTOMÁTICO DE PRÉSTAMOS -->
          <div>
            <strong style="color: var(--text-muted); display: block; font-size: 0.875rem; margin-bottom: 0.25rem;">Estado:</strong>
            
            <!-- Restricción de privilegios: Solo Técnico (rol = 1) puede editar el estado físico -->
            <div v-if="!isTechnical">
              <span class="badge" :class="statusBadgeClass(selectedEquipment.status)" style="font-size: 0.875rem; padding: 0.35rem 0.85rem;">
                {{ selectedEquipment.status }}
              </span>
            </div>
            <div v-else>
              <!-- Selector interactivo para Técnico -->
              <select 
                class="select-field" 
                style="padding: 0.5rem 2rem 0.5rem 1rem; font-size: 0.875rem; margin-bottom: 0;"
                :value="selectedEquipment.status" 
                @change="handleStatusChange"
              >
                <option value="Disponible">Disponible</option>
                <option v-if="selectedEquipment.status === 'En uso'" value="En uso">En uso</option>
                <option value="Mantenimiento">Mantenimiento</option>
              </select>
            </div>
          </div>

          <div style="grid-column: 1 / -1;">
            <strong style="color: var(--text-muted); display: block; font-size: 0.875rem;">Proveedor:</strong> 
            {{ selectedEquipment.provider ? selectedEquipment.provider.name : 'N/A' }} 
            {{ selectedEquipment.provider && selectedEquipment.provider.phone ? `(${selectedEquipment.provider.phone})` : '' }}
          </div>
        </div>
        
        <div style="text-align: right;">
          <button class="btn-primary" @click="selectedEquipment = null">Cerrar</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { authStore } from '../store/auth';

const equipments = ref([]);
const providers = ref([]);
const loading = ref(true);
const showRegisterModal = ref(false);
const selectedEquipment = ref(null);

// Filtros
const searchQuery = ref('');
const statusFilter = ref('');

// Formulario nuevo equipo
const newEquipment = ref({
  name: '',
  brand: '',
  model: '',
  serialNumber: '',
  status: 'Disponible',
  providerId: ''
});

// Roles
const isAdmin = computed(() => authStore.user && authStore.user.role === 0);
const isTechnical = computed(() => authStore.user && authStore.user.role === 1);

// Cargar catálogo de equipos
const fetchEquipments = async () => {
  try {
    const res = await fetch('http://localhost:5219/api/Equipments');
    const data = await res.json();
    equipments.value = data;
  } catch (err) {
    console.error('Error fetching equipments:', err);
  } finally {
    loading.value = false;
  }
};

// Cargar proveedores
const fetchProviders = async () => {
  try {
    const res = await fetch('http://localhost:5219/api/Providers');
    const data = await res.json();
    providers.value = data;
  } catch (err) {
    console.error('Error fetching providers:', err);
  }
};

onMounted(() => {
  fetchEquipments();
  fetchProviders();
});

// Filtrar la lista
const filteredEquipments = computed(() => {
  return equipments.value.filter(item => {
    const matchesSearch = 
      item.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      item.brand.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      item.model.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      item.serialNumber.toLowerCase().includes(searchQuery.value.toLowerCase());
    
    const matchesStatus = !statusFilter.value || item.status === statusFilter.value;
    
    return matchesSearch && matchesStatus;
  });
});

// Guardar nuevo equipo (Admin)
const handleRegister = async () => {
  try {
    const response = await fetch('http://localhost:5219/api/Equipments', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: newEquipment.value.name,
        brand: newEquipment.value.brand,
        model: newEquipment.value.model,
        serialNumber: newEquipment.value.serialNumber,
        status: newEquipment.value.status,
        provider: {
          id: parseInt(newEquipment.value.providerId)
        }
      })
    });

    if (response.ok) {
      showRegisterModal.value = false;
      newEquipment.value = { name: '', brand: '', model: '', serialNumber: '', status: 'Disponible', providerId: '' };
      fetchEquipments();
    }
  } catch (err) {
    console.error('Error creating equipment:', err);
  }
};

// Abrir detalle de equipo
const openDetails = (equipment) => {
  selectedEquipment.value = JSON.parse(JSON.stringify(equipment)); // Clonación profunda simple
};

// Lógica de cambio de estado (Técnico)
const handleStatusChange = async (e) => {
  const newStatus = e.target.value;
  const originalStatus = selectedEquipment.value.status;
  
  if (originalStatus === newStatus) return;

  const equipmentId = selectedEquipment.value.id;
  const updatedEquipment = {
    id: selectedEquipment.value.id,
    name: selectedEquipment.value.name,
    brand: selectedEquipment.value.brand,
    model: selectedEquipment.value.model,
    serialNumber: selectedEquipment.value.serialNumber,
    status: newStatus,
    provider: selectedEquipment.value.provider ? { id: selectedEquipment.value.provider.id } : null
  };

  try {
    // Si estaba "En uso" y pasa a "Disponible" o "Mantenimiento", cerrar préstamo automáticamente
    const wasInUse = originalStatus === 'En use' || originalStatus === 'En uso';
    const isReturning = newStatus === 'Disponible' || newStatus === 'Mantenimiento';

    if (wasInUse && isReturning) {
      // 1. Obtener todos los préstamos
      const loansRes = await fetch('http://localhost:5219/api/Loans');
      const loans = await loansRes.json();
      
      // 2. Buscar préstamo activo para el equipo
      const activeLoan = loans.find(l => l.equipment && l.equipment.id === equipmentId && l.status === 'Activo');
      
      if (activeLoan) {
        const targetLoanStatus = newStatus === 'Mantenimiento' ? 'Devuelto por Mantenimiento' : 'Devuelto';
        
        // 3. Crear objeto de préstamo finalizado
        const updatedLoan = {
          id: activeLoan.id,
          startDate: activeLoan.startDate,
          endDate: new Date().toISOString(),
          status: targetLoanStatus,
          equipment: { id: activeLoan.equipment.id },
          borrower: { id: activeLoan.borrower.id },
          approver: { id: activeLoan.approver.id }
        };

        // 4. PUT al API del préstamo
        await fetch(`http://localhost:5219/api/Loans/${activeLoan.id}`, {
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(updatedLoan)
        });
      }
    }

    // Guardar cambio del estado del equipo
    const res = await fetch(`http://localhost:5219/api/Equipments/${equipmentId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(updatedEquipment)
    });

    if (res.ok) {
      selectedEquipment.value.status = newStatus;
      fetchEquipments();
    }
  } catch (err) {
    console.error('Error changing status:', err);
  }
};

// Clases de CSS para los badges de estado
const statusBadgeClass = (status) => {
  if (status === 'Disponible') return 'badge-success';
  if (status === 'En uso') return 'badge-info';
  return 'badge-danger'; // Mantenimiento
};
</script>
