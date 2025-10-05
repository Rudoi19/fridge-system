<template>
  <nav class="navbar navbar-expand-lg navbar-dark navbar-theme border-bottom">
    <div class="container">
      <RouterLink class="navbar-brand fw-semibold" :to="{ name: 'profiles' }">Профіль</RouterLink>

      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMain"
              aria-controls="navMain" aria-expanded="false" aria-label="Перемкнути навігацію">
        <span class="navbar-toggler-icon"></span>
      </button>

      <div id="navMain" class="collapse navbar-collapse">
        <ul class="navbar-nav me-auto mb-2 mb-lg-0">
          <li class="nav-item">
            <RouterLink class="nav-link" active-class="active" :to="{ name: 'inventory' }">Холодильник</RouterLink>
          </li>
          <li class="nav-item">
            <RouterLink class="nav-link" active-class="active" :to="{ name: 'shopping' }">Списки покупок</RouterLink>
          </li>
          <li class="nav-item">
            <RouterLink class="nav-link" active-class="active" :to="{ name: 'recipes' }">Рецепти</RouterLink>
          </li>
        </ul>

        <button class="btn btn-outline-secondary" @click="logout" v-if="auth.isAuthenticated">Вийти</button>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'
const auth = useAuthStore()
const router = useRouter()
const logout = () => { auth.logout(); router.push({ name: 'sign-in' }) }
</script>

<style>
body.auth-theme .navbar-theme {
  --bs-navbar-color: var(--c-muted);
  --bs-navbar-hover-color: var(--bs-body-color);
  --bs-navbar-active-color: var(--bs-body-color);
  --bs-navbar-brand-color: var(--bs-body-color);
  --bs-navbar-brand-hover-color: var(--c-accent);
  --bs-navbar-toggler-border-color: var(--c-input-border);

  background: linear-gradient(180deg, rgba(255,255,255,.04), rgba(255,255,255,0));
  border-color: var(--c-card-border);
  backdrop-filter: blur(6px);
}

body.auth-theme .navbar-theme .nav-link { padding: .35rem .75rem; border-radius: .5rem; }
body.auth-theme .navbar-theme .nav-link:hover { color: var(--bs-body-color); }
body.auth-theme .navbar-theme .nav-link.active {
  color: var(--bs-body-color);
  background: rgba(var(--c-accent-rgb), .18);
}

body.auth-theme .navbar-theme .navbar-brand { letter-spacing: .2px; }

body.auth-theme .navbar-theme .navbar-toggler { border-color: var(--c-input-border); }
body.auth-theme .navbar-theme .navbar-toggler:focus {
  box-shadow: 0 0 0 .2rem rgba(var(--c-accent-rgb), .25);
}

body.auth-theme .navbar-theme .btn.btn-outline-secondary {
  --bs-btn-color: var(--c-muted);
  --bs-btn-border-color: var(--c-input-border);
  --bs-btn-hover-bg: rgba(var(--c-accent-rgb), .1);
  --bs-btn-hover-border-color: var(--c-accent);
  --bs-btn-active-bg: rgba(var(--c-accent-rgb), .16);
  --bs-btn-active-border-color: var(--c-accent);
}

body.theme-ocean .navbar-theme {
  --bs-navbar-toggler-icon-bg: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 30 30'%3e%3cpath stroke='%23A9B4CF' stroke-linecap='round' stroke-miterlimit='10' stroke-width='2' d='M4 7h22M4 15h22M4 23h22'/%3e%3c/svg%3e");
}
body.theme-plum .navbar-theme {
  --bs-navbar-toggler-icon-bg: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 30 30'%3e%3cpath stroke='%23C7C0DD' stroke-linecap='round' stroke-miterlimit='10' stroke-width='2' d='M4 7h22M4 15h22M4 23h22'/%3e%3c/svg%3e");
}
body.theme-sunset .navbar-theme {
  --bs-navbar-toggler-icon-bg: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 30 30'%3e%3cpath stroke='%23F1D1A2' stroke-linecap='round' stroke-miterlimit='10' stroke-width='2' d='M4 7h22M4 15h22M4 23h22'/%3e%3c/svg%3e");
}
</style>