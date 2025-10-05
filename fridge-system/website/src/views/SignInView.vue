<template>
  <div class="auth-theme theme-ocean py-5">
    <div class="row justify-content-center">
      <div class="col-md-6 col-lg-5">
        <div class="card shadow-sm">
          <div class="card-body p-4">
            <h3 class="mb-3">Вхід</h3>
            <form @submit.prevent="submit" novalidate>
              <div class="mb-3">
                <label class="form-label">Логін</label>
                <input class="form-control" v-model.trim="username" required minlength="5" placeholder="user123" />
              </div>
              <div class="mb-3">
                <label class="form-label">Пароль</label>
                <input class="form-control" v-model="password" type="password" required minlength="8" placeholder="••••••••" />
              </div>
              <div class="d-flex align-items-center justify-content-between">
                <button class="btn btn-primary" :disabled="loading">
                  <span v-if="loading" class="spinner-border spinner-border-sm me-1"></span>
                  Увійти
                </button>
                <RouterLink to="/sign-up" class="btn btn-link">Реєстрація</RouterLink>
              </div>
              <div v-if="error" class="alert alert-danger mt-3 mb-0" role="alert">
                {{ error }}
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const auth = useAuthStore()
const router = useRouter()
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref(null)

const submit = async () => {
  error.value = null; loading.value = true
  try {
    await auth.signIn(username.value, password.value)
    router.push({ name: 'profiles' })
  } catch (e) {
    error.value = e?.response?.data?.message || 'Невірні облікові дані або помилка сервера'
  } finally { loading.value = false }
}
</script>

<style scoped>
/* Базове оформлення контейнера теми */
.auth-theme {
  min-height: 100vh;
  background: linear-gradient(180deg, var(--c-bg1), var(--c-bg2)) fixed;
  color: var(--bs-body-color);
}

/* Карта, інпут і кнопки підлаштовані під змінні теми */
.auth-theme .card {
  background-color: var(--c-card-bg);
  border-color: var(--c-card-border);
}

.auth-theme .form-label {
  color: var(--bs-body-color);
  opacity: .9;
}

.auth-theme .form-control {
  --bs-form-control-bg: var(--c-input-bg);
  --bs-form-control-border-color: var(--c-input-border);
  --bs-form-control-color: var(--bs-body-color);
  background-color: var(--c-input-bg);
  border-color: var(--c-input-border);
  color: var(--bs-body-color);
}

.auth-theme .form-control::placeholder {
  color: var(--c-muted);
  opacity: .8;
}

.auth-theme .form-control:focus {
  border-color: var(--c-accent);
  box-shadow: 0 0 0 .25rem rgba(var(--c-accent-rgb), .25);
}

/* Кнопка primary перефарбована в акцент і легкий градієнт */
.auth-theme .btn.btn-primary {
  --bs-btn-bg: var(--c-accent);
  --bs-btn-border-color: var(--c-accent);
  --bs-btn-hover-bg: var(--c-accent-strong);
  --bs-btn-hover-border-color: var(--c-accent-strong);
  background-image: linear-gradient( to bottom, var(--c-accent), var(--c-accent-strong) );
}

.auth-theme .btn.btn-link {
  --bs-btn-color: var(--bs-link-color);
}

/* ===== Палiтри ===== */
/* OCEAN (за замовчуванням): бірюзовий акцент на темно-синьому фоні */
.theme-ocean {
  --bs-body-color: #E6EDF7;

  --c-bg1: #0a1330;
  --c-bg2: #050813;

  --c-card-bg: #0f1a3a;
  --c-card-border: #202a55;

  --c-input-bg: #0b1633;
  --c-input-border: #2b3b7a;

  --c-muted: #A9B4CF;

  --c-accent: #22d3ee;
  --c-accent-strong: #06b6d4;
  --c-accent-rgb: 34, 211, 238;

  --bs-primary: var(--c-accent);
  --bs-primary-rgb: var(--c-accent-rgb);
  --bs-link-color: #7dd3fc;
  --bs-link-hover-color: #bae6fd;
  --bs-border-color: var(--c-card-border);
  --bs-focus-ring-color: rgba(34,211,238,.25);
}

/* PLUM: фіолетовий акцент на графітовому */
.theme-plum {
  --bs-body-color: #ECE9F7;

  --c-bg1: #151226;
  --c-bg2: #0b0a13;

  --c-card-bg: #1d1733;
  --c-card-border: #2a2247;

  --c-input-bg: #18122b;
  --c-input-border: #3b2c66;

  --c-muted: #C7C0DD;

  --c-accent: #a78bfa;         /* violet-400 */
  --c-accent-strong: #8b5cf6;  /* violet-500 */
  --c-accent-rgb: 167, 139, 250;

  --bs-primary: var(--c-accent);
  --bs-primary-rgb: var(--c-accent-rgb);
  --bs-link-color: #c4b5fd;
  --bs-link-hover-color: #ddd6fe;
  --bs-border-color: var(--c-card-border);
  --bs-focus-ring-color: rgba(167,139,250,.25);
}

.theme-sunset {
  --bs-body-color: #FFF7E6;

  --c-bg1: #1b0f06;
  --c-bg2: #0e0804;

  --c-card-bg: #201107;
  --c-card-border: #3a1f0d;

  --c-input-bg: #170c06;
  --c-input-border: #563015;

  --c-muted: #F1D1A2;

  --c-accent: #f59e0b;
  --c-accent-strong: #d97706;
  --c-accent-rgb: 245, 158, 11;

  --bs-primary: var(--c-accent);
  --bs-primary-rgb: var(--c-accent-rgb);
  --bs-link-color: #fbbf24;
  --bs-link-hover-color: #fde68a;
  --bs-border-color: var(--c-card-border);
  --bs-focus-ring-color: rgba(245,158,11,.25);
}
</style>