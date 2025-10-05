<template>
  <div class="row justify-content-center">
    <div class="col-12 col-lg-10">
      <div class="card shadow-sm profile-card">
        <div class="card-body p-4">
          <div class="d-flex align-items-center mb-3">
            <h3 class="mb-0">Профіль</h3>
            <span v-if="loading" class="ms-3 spinner-border spinner-border-sm" aria-hidden="true"></span>
          </div>

          <form @submit.prevent="save" novalidate>
            <div class="row g-3">
              <div class="col-md-6">
                <label class="form-label">Ім’я</label>
                <input class="form-control" v-model="form.firstName" placeholder="Іван" />
              </div>

              <div class="col-md-6">
                <label class="form-label">Прізвище</label>
                <input class="form-control" v-model="form.lastName" placeholder="Петренко" />
              </div>

              <div class="col-md-4">
                <label class="form-label">Рік народження</label>
                <input class="form-control" type="number" v-model.number="form.birthYear" min="1900" max="2100" placeholder="1999" />
              </div>

              <div class="col-md-4">
                <label class="form-label">Стать</label>
                <select class="form-select" v-model="form.sex">
                  <option :value="null">—</option>
                  <option value="MALE">Чоловіча</option>
                  <option value="FEMALE">Жіноча</option>
                  <option value="OTHER">Інша</option>
                </select>
              </div>

              <div class="col-md-4">
                <label class="form-label">Ціль</label>
                <select class="form-select" v-model="form.goal">
                  <option :value="null">—</option>
                  <option value="LOSE">Схуднення</option>
                  <option value="GAIN">Набір маси</option>
                  <option value="MAINTAIN">Підтримка ваги</option>
                </select>
              </div>

              <div class="col-md-6">
                <label class="form-label">Ріст (см)</label>
                <div class="input-group">
                  <input class="form-control" type="number" v-model.number="form.height" step="0.1" min="0" placeholder="180" />
                  <span class="input-group-text">см</span>
                </div>
              </div>

              <div class="col-md-6">
                <label class="form-label">Вага (кг)</label>
                <div class="input-group">
                  <input class="form-control" type="number" v-model.number="form.weight" step="0.1" min="0" placeholder="75" />
                  <span class="input-group-text">кг</span>
                </div>
              </div>
            </div>

            <div class="d-flex align-items-center gap-2 mt-4">
              <button class="btn btn-primary" :disabled="saving">
                <span v-if="saving" class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>
                Зберегти
              </button>
              <button type="button" class="btn btn-outline-secondary" @click="resetToServer" :disabled="saving || loading">
                Скинути
              </button>
              <small class="text-muted ms-auto">Оновлено: {{ lastSaved || '—' }}</small>
            </div>

            <div v-if="error" class="alert alert-danger mt-3 mb-0" role="alert">
              {{ error }}
            </div>
            <div v-if="saved" class="alert alert-success mt-3 mb-0" role="alert">
              Збережено успішно
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import api from '../api'

const form = reactive({
  firstName: null,
  lastName: null,
  birthYear: null,
  height: null,
  weight: null,
  goal: null,
  sex: null
})

const loading = ref(false)
const saving = ref(false)
const error = ref(null)
const saved = ref(false)
const lastSaved = ref(null)

const load = async () => {
  loading.value = true
  error.value = null
  try {
    const { data } = await api.get('/api/user/profile')
    Object.assign(form, data || {})
  } catch (e) {
    error.value = e?.response?.data?.message || 'Не вдалося завантажити профіль'
  } finally {
    loading.value = false
  }
}

const resetToServer = async () => {
  await load()
  saved.value = false
}

const save = async () => {
  saving.value = true; error.value = null; saved.value = false
  try {
    const { data } = await api.post('/api/user/profile', form)
    Object.assign(form, data || {})
    saved.value = true
    lastSaved.value = new Date().toLocaleString('uk-UA')
    setTimeout(() => (saved.value = false), 1800)
  } catch (e) {
    error.value = e?.response?.data?.message || 'Помилка збереження'
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style>
body.auth-theme .profile-card {
  background-color: var(--c-card-bg);
  border: 1px solid var(--c-card-border);
}
body.auth-theme .profile-card h3 {
  color: var(--bs-body-color);
  letter-spacing: .2px;
}

body.auth-theme .form-control,
body.auth-theme .form-select {
  background-color: var(--c-input-bg);
  border-color: var(--c-input-border);
  color: var(--bs-body-color);
}
body.auth-theme .form-control::placeholder { color: var(--c-muted); opacity: .8; }
body.auth-theme .form-select:focus,
body.auth-theme .form-control:focus {
  border-color: var(--c-accent);
  box-shadow: 0 0 0 .25rem rgba(var(--c-accent-rgb), .25);
}

body.auth-theme .input-group-text {
  background-color: var(--c-input-bg);
  border-color: var(--c-input-border);
  color: var(--c-muted);
}

body.auth-theme .btn.btn-primary {
  background-image: linear-gradient(to bottom, var(--c-accent), var(--c-accent-strong));
  border-color: var(--c-accent);
}
body.auth-theme .btn.btn-primary:disabled {
  opacity: .7;
}
body.auth-theme .btn.btn-outline-secondary {
  --bs-btn-color: var(--c-muted);
  --bs-btn-border-color: var(--c-input-border);
  --bs-btn-hover-bg: rgba(var(--c-accent-rgb), .1);
  --bs-btn-hover-border-color: var(--c-accent);
  --bs-btn-active-bg: rgba(var(--c-accent-rgb), .16);
  --bs-btn-active-border-color: var(--c-accent);
}

body.auth-theme .text-muted { color: var(--c-muted) !important; }
body.auth-theme .spinner-border { color: var(--c-accent); }

body.auth-theme .alert-danger {
  background-color: rgba(239, 68, 68, .12);   /* red-500 @ 12% */
  border-color: rgba(239, 68, 68, .35);
  color: #fecaca; /* red-200 */
}
body.auth-theme .alert-success {
  background-color: rgba(16, 185, 129, .12);  /* emerald-500 @ 12% */
  border-color: rgba(16, 185, 129, .35);
  color: #bbf7d0; /* green-200 */
}
</style>