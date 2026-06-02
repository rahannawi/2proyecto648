<template>
  <div>
    <!-- Encabezado -->
    <header style="margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center;">
      <div>
        <h1 style="font-size: 1.875rem; font-weight: 700; color: var(--text-light);">Reseñas de la Empresa</h1>
        <p style="color: var(--text-muted); margin-top: 0.25rem;">
          Opiniones, comentarios y críticas constructivas sobre la organización
        </p>
      </div>
      <!-- Muestra el botón de "+ Nueva Reseña" solo si se cumple la condición (Usuario General) -->
      <button v-if="canCreateReview" class="btn-primary" @click="showModal = true">
        + Nueva Reseña
      </button>
    </header>

    <!-- Panel de Tarjetas (Grid de Reseñas) -->
    <div class="animate-fade-in">
      <div v-if="loading" style="text-align: center; padding: 2rem; color: var(--text-muted);">
        Cargando reseñas...
      </div>
      <div v-else-if="reviews.length === 0" class="glass-panel" style="padding: 3rem; text-align: center; color: var(--text-muted);">
        <MessageSquare :size="48" style="margin-bottom: 1rem; opacity: 0.5; color: var(--primary-color);" />
        <h3>No hay reseñas registradas aún</h3>
        <p style="margin-top: 0.5rem; font-size: 0.875rem;">Sé el primero en dejar tu reseña sobre la empresa.</p>
      </div>
      <div v-else style="display: grid; grid-template-columns: repeat(auto-fill, minmax(350px, 1fr)); gap: 1.5rem;">
        <!-- Card de Reseña -->
        <div 
          v-for="item in reviews" 
          :key="item.id" 
          class="glass-panel" 
          style="padding: 1.5rem; display: flex; flex-direction: column; justify-content: space-between; border-left: 4px solid var(--primary-color);"
        >
          <div>
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem;">
              <div style="display: flex; align-items: center; gap: 0.5rem; color: var(--text-muted); font-size: 0.875rem;">
                <UserIcon :size="16" />
                <span style="font-weight: 600; color: var(--text-light);">{{ item.author ? item.author.name : 'Anónimo' }}</span>
              </div>
              
              <!-- Selector interactivo de estado DIRECTO en la tarjeta si es Admin -->
              <div v-if="isAdmin" style="position: relative;">
                <select 
                  class="select-field" 
                  style="padding: 0.25rem 2rem 0.25rem 0.75rem; font-size: 0.75rem; margin-bottom: 0; width: 130px; height: 30px; line-height: 1; border-radius: 6px;"
                  :value="item.status || ''"
                  @change="(e) => handleDirectStatusChange(item, e.target.value)"
                >
                  <option value="">Sin estado</option>
                  <option value="Pendiente">Pendiente</option>
                  <option value="Resuelta">Resuelta</option>
                </select>
              </div>
              
              <!-- Badge de Estado de solo lectura si no es Admin -->
              <span v-else-if="item.status" class="badge" :class="getStatusBadgeClass(item.status)">
                {{ item.status }}
              </span>
            </div>
            <!-- Comentario -->
            <p style="color: var(--text-light); line-height: 1.5; font-size: 0.95rem; font-style: italic; margin-bottom: 1.25rem;">
              "{{ item.comment }}"
            </p>
            
            <!-- Equipo Asociado -->
            <div v-if="item.equipment" style="display: flex; align-items: center; gap: 0.5rem; color: var(--text-muted); font-size: 0.85rem; margin-bottom: 1.25rem; background: rgba(255, 255, 255, 0.05); padding: 0.4rem 0.8rem; border-radius: 6px; width: fit-content;">
              <Cpu :size="14" style="color: var(--primary-color);" />
              <span>Equipo: <strong style="color: var(--text-light);">{{ item.equipment.name }}</strong></span>
            </div>
          </div>
          <!-- Fecha y Hora / Botón Editar -->
          <div style="display: flex; justify-content: space-between; align-items: center; border-top: 1px solid var(--glass-border); padding-top: 0.75rem;">
            <div style="display: flex; align-items: center; gap: 0.5rem; color: var(--text-muted); font-size: 0.8rem;">
              <Calendar :size="14" />
              <span>{{ formatDate(item.date) }}</span>
            </div>
            <!-- Botón Editar para Técnico únicamente -->
            <button 
              v-if="isTechnical" 
              style="background: none; border: none; color: var(--primary-color); cursor: pointer; display: flex; align-items: center; gap: 0.25rem; font-size: 0.85rem; font-weight: 600;" 
              @click="openEditModal(item)"
            >
              <Edit :size="14" />
              Editar
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- MODAL 1: REDACTAR RESEÑA (Usuario General) -->
    <div v-if="showModal" class="modal-overlay">
      <div class="glass-panel modal-content" style="background-color: var(--bg-dark);">
        <h2 style="margin-bottom: 1rem; color: var(--text-light);">Escribe tu Reseña</h2>
        <p style="color: var(--text-muted); font-size: 0.875rem; margin-bottom: 1.5rem;">
          Comparte tus comentarios, sugerencias o críticas constructivas sobre la empresa.
        </p>
        <form @submit.prevent="handleSubmit">
          <textarea 
            required 
            class="input-field" 
            rows="5" 
            placeholder="Escribe tu comentario aquí..." 
            style="resize: none; font-family: inherit; padding: 0.75rem; box-sizing: border-box;" 
            v-model="newComment"
          />

          <label style="display: block; margin-bottom: 0.5rem; font-size: 0.875rem; color: var(--text-muted);">
            Asociar a Equipo (Opcional)
          </label>
          <select class="select-field" v-model="newEquipmentId">
            <option value="">Ninguno</option>
            <option 
              v-for="eq in equipments" 
              :key="eq.id" 
              :value="eq.id.toString()"
            >
              {{ eq.name }} ({{ eq.brand }} {{ eq.model }})
            </option>
          </select>

          <div style="display: flex; gap: 1rem; margin-top: 1.5rem;">
            <button type="button" class="btn-secondary" style="flex: 1;" @click="showModal = false">Cancelar</button>
            <button type="submit" class="btn-primary" style="flex: 1;">Enviar Reseña</button>
          </div>
        </form>
      </div>
    </div>

    <!-- MODAL 2: EDITAR RESEÑA (Solo Técnico) -->
    <div v-if="showEditModal" class="modal-overlay">
      <div class="glass-panel modal-content" style="background-color: var(--bg-dark);">
        <h2 style="margin-bottom: 1rem; color: var(--text-light); display: flex; align-items: center; gap: 0.5rem;">
          <Edit :size="20" style="color: var(--primary-color);" />
          Editar Reseña
        </h2>
        <p style="color: var(--text-muted); font-size: 0.875rem; margin-bottom: 1.5rem;">
          Modifica el comentario o asocia un equipo a esta reseña.
        </p>
        <form @submit.prevent="handleEditSubmit">
          
          <label style="display: block; margin-bottom: 0.5rem; font-size: 0.875rem; color: var(--text-muted);">
            Comentario
          </label>
          <textarea 
            required 
            class="input-field" 
            rows="4" 
            placeholder="Escribe el comentario aquí..." 
            style="resize: none; font-family: inherit; padding: 0.75rem; box-sizing: border-box;" 
            v-model="editComment"
          />

          <label style="display: block; margin-bottom: 0.5rem; font-size: 0.875rem; color: var(--text-muted);">
            Asociar a Equipo (Opcional)
          </label>
          <select class="select-field" v-model="editEquipmentId">
            <option value="">Sin equipo asociado</option>
            <option 
              v-for="eq in equipments" 
              :key="eq.id" 
              :value="eq.id.toString()"
            >
              {{ eq.name }} ({{ eq.brand }} {{ eq.model }})
            </option>
          </select>

          <div style="display: flex; gap: 1rem; margin-top: 1.5rem;">
            <button type="button" class="btn-secondary" style="flex: 1;" @click="showEditModal = false">Cancelar</button>
            <button type="submit" class="btn-primary" style="flex: 1;">Guardar Cambios</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { MessageSquare, Calendar, User as UserIcon, Edit, Cpu } from 'lucide-vue-next';
import { authStore } from '../store/auth';

const reviews = ref([]);
const equipments = ref([]);
const loading = ref(true);

// Modal Redactar Reseña
const showModal = ref(false);
const newComment = ref('');
const newEquipmentId = ref('');

// Modal Editar Reseña (Técnico)
const showEditModal = ref(false);
const selectedReview = ref(null);
const editComment = ref('');
const editStatus = ref('');
const editEquipmentId = ref('');

const currentUser = computed(() => authStore.user);
const canCreateReview = computed(() => currentUser.value && currentUser.value.role === 2);
const isAdmin = computed(() => currentUser.value && currentUser.value.role === 0);
const isTechnical = computed(() => currentUser.value && currentUser.value.role === 1);

// Consultar reseñas de la API
const fetchReviews = async () => {
  try {
    const res = await fetch('http://localhost:5219/api/Reviews');
    const data = await res.json();
    // Ordenar de forma descendente por fecha
    reviews.value = data.sort((a, b) => new Date(b.date).getTime() - new Date(a.date).getTime());
  } catch (err) {
    console.error('Error fetching reviews:', err);
  } finally {
    loading.value = false;
  }
};

// Consultar equipos de la API
const fetchEquipments = async () => {
  try {
    const res = await fetch('http://localhost:5219/api/Equipments');
    if (res.ok) {
      equipments.value = await res.json();
    }
  } catch (err) {
    console.error('Error fetching equipments:', err);
  }
};

onMounted(() => {
  fetchReviews();
  fetchEquipments();
});

// Guardar nueva reseña (Usuario)
const handleSubmit = async () => {
  if (!currentUser.value) return;

  try {
    const payload = {
      comment: newComment.value,
      status: null, // No tiene estado asignado inicialmente
      author: {
        id: currentUser.value.id
      },
      equipment: newEquipmentId.value ? { id: parseInt(newEquipmentId.value) } : null
    };

    const res = await fetch('http://localhost:5219/api/Reviews', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    if (res.ok) {
      showModal.value = false;
      newComment.value = '';
      newEquipmentId.value = '';
      fetchReviews();
    }
  } catch (err) {
    console.error('Error creating review:', err);
  }
};

// Cambiar el estado directamente en la tarjeta (Administrador)
const handleDirectStatusChange = async (review, newStatus) => {
  try {
    const payload = {
      id: review.id,
      comment: review.comment,
      status: newStatus || null, // Se guarda null en la BD si queda sin estado
      date: review.date,
      author: {
        id: review.author ? review.author.id : null
      },
      equipment: review.equipment ? { id: review.equipment.id } : null
    };

    const res = await fetch(`http://localhost:5219/api/Reviews/${review.id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    if (res.ok) {
      fetchReviews(); // Recargar reseñas
    } else {
      const errMsg = await res.text();
      console.error('Error updating status:', errMsg);
    }
  } catch (err) {
    console.error('Error updating status:', err);
  }
};

// Abrir Modal de Edición (Técnico)
const openEditModal = (review) => {
  selectedReview.value = review;
  editComment.value = review.comment;
  editStatus.value = review.status || '';
  editEquipmentId.value = review.equipment ? review.equipment.id.toString() : '';
  showEditModal.value = true;
};

// Guardar cambios de reseña (Técnico)
const handleEditSubmit = async () => {
  if (!selectedReview.value) return;

  try {
    const payload = {
      id: selectedReview.value.id,
      comment: editComment.value,
      status: editStatus.value || null, // Mantiene el estado que ya tenía
      date: selectedReview.value.date,
      author: {
        id: selectedReview.value.author ? selectedReview.value.author.id : null
      },
      equipment: editEquipmentId.value ? { id: parseInt(editEquipmentId.value) } : null
    };

    const res = await fetch(`http://localhost:5219/api/Reviews/${selectedReview.value.id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    if (res.ok) {
      showEditModal.value = false;
      selectedReview.value = null;
      fetchReviews();
    } else {
      const errMsg = await res.text();
      console.error('Error updating review:', errMsg);
    }
  } catch (err) {
    console.error('Error updating review:', err);
  }
};

// Formateador de fecha
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return `${date.toLocaleDateString()} ${date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;
};

// Clases CSS para badges de estado
const getStatusBadgeClass = (status) => {
  if (status === 'Resuelta') return 'badge-success';
  return 'badge-warning'; // Pendiente
};
</script>



