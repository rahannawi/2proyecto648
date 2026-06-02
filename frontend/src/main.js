import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import { authStore } from './store/auth';
import './index.css';

// Inicializar el estado de autenticación de forma sincrónica antes de montar la app
authStore.initialize();

const app = createApp(App);
app.use(router);
app.mount('#app');
