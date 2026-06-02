<template>
  <div style="display: flex; min-height: 100vh; align-items: center; justify-content: center;">
    
    <!-- Tarjeta de Login en diseño premium Glassmorphism -->
    <div class="glass-panel animate-fade-in" style="padding: 3rem; width: 100%; max-width: 420px; box-sizing: border-box;">
      
      <!-- Cabecera del formulario: logotipo e información -->
      <div style="text-align: center; margin-bottom: 2rem;">
        <div style="display: inline-flex; padding: 1rem; background-color: var(--primary-color); border-radius: 16px; margin-bottom: 1rem;">
          <Server :size="32" color="white" />
        </div>
        <h1 style="font-size: 1.5rem; font-weight: 700; letter-spacing: -0.025em; color: var(--text-light);">Net-Inventory</h1>
        <p style="color: var(--text-muted); margin-top: 0.5rem; font-size: 0.875rem;">
          Ingresa al sistema de administración
        </p>
      </div>

      <!-- Sección de visualización de errores (si existen) -->
      <div v-if="error" style="background-color: #fee2e2; color: #ef4444; padding: 0.75rem; border-radius: 8px; margin-bottom: 1rem; font-size: 0.875rem; text-align: center;">
        {{ error }}
      </div>

      <!-- Formulario interactivo -->
      <form @submit.prevent="handleLogin">
        
        <!-- Input para el correo electrónico -->
        <div style="margin-bottom: 1rem; position: relative;">
          <Mail :size="18" style="position: absolute; top: 14px; left: 14px; color: var(--text-muted);" />
          <input 
            type="email" 
            placeholder="Correo electrónico" 
            class="input-field" 
            style="padding-left: 2.5rem; box-sizing: border-box;"
            v-model="email"
            required
          />
        </div>
        
        <!-- Input para la contraseña -->
        <div style="margin-bottom: 2rem; position: relative;">
          <Lock :size="18" style="position: absolute; top: 14px; left: 14px; color: var(--text-muted);" />
          <input 
            type="password" 
            placeholder="Contraseña" 
            class="input-field" 
            style="padding-left: 2.5rem; box-sizing: border-box;"
            v-model="password"
            required
          />
        </div>

        <!-- Botón de envío -->
        <button type="submit" class="btn-primary" style="width: 100%;" :style="{ opacity: isLoading ? 0.7 : 1 }" :disabled="isLoading">
          {{ isLoading ? 'Conectando...' : 'Iniciar Sesión' }}
        </button>
      </form>

    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { Server, Lock, Mail } from 'lucide-vue-next';
import { authStore } from '../store/auth';

const router = useRouter();

const email = ref('');
const password = ref('');
const error = ref('');
const isLoading = ref(false);

const handleLogin = async () => {
  error.value = '';
  isLoading.value = true;

  try {
    const response = await fetch('http://localhost:5219/api/Users/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: email.value, password: password.value })
    });

    if (!response.ok) {
      throw new Error('Credenciales incorrectas');
    }

    const userData = await response.json();
    authStore.login(userData);
    router.push('/dashboard');
  } catch (err) {
    error.value = 'Credenciales incorrectas o servidor inactivo';
  } finally {
    isLoading.value = false;
  }
};
</script>
