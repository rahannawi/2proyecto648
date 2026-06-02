import { reactive } from 'vue';

export const authStore = reactive({
  user: null,
  isAuthenticated: false,

  login(userData) {
    // Normalizar rol si viene como texto desde el backend de Java
    if (typeof userData.role === 'string') {
      if (userData.role === 'ADMIN') userData.role = 0;
      else if (userData.role === 'TECNICO') userData.role = 1;
      else if (userData.role === 'USUARIO') userData.role = 2;
    }
    this.user = userData;
    this.isAuthenticated = true;
    localStorage.setItem('netinventory_user', JSON.stringify(userData));
  },

  logout() {
    this.user = null;
    this.isAuthenticated = false;
    localStorage.removeItem('netinventory_user');
  },

  initialize() {
    const storedUser = localStorage.getItem('netinventory_user');
    if (storedUser) {
      try {
        const parsedUser = JSON.parse(storedUser);
        // Normalizar rol
        if (typeof parsedUser.role === 'string') {
          if (parsedUser.role === 'ADMIN') parsedUser.role = 0;
          else if (parsedUser.role === 'TECNICO') parsedUser.role = 1;
          else if (parsedUser.role === 'USUARIO') parsedUser.role = 2;
        }
        this.user = parsedUser;
        this.isAuthenticated = true;
      } catch (e) {
        localStorage.removeItem('netinventory_user');
      }
    }
  }
});
