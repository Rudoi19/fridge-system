<template>
  <div class="row justify-content-center mt-5">
    <div class="col-md-6 col-lg-5">
      <div class="card shadow-sm">
        <div class="card-body p-4">
          <h3 class="mb-3">Реєстрація</h3>

          <form @submit.prevent="submit" novalidate class="vstack gap-3">
            <div>
              <label class="form-label" for="username">Логін</label>
              <input
                  id="username"
                  class="form-control"
                  v-model.trim="username"
                  required
                  minlength="5"
                  maxlength="50"
                  autocomplete="username"
              />
            </div>

            <div>
              <label class="form-label" for="phone">Телефон</label>
              <input
                  id="phone"
                  class="form-control"
                  type="tel"
                  v-model.trim="phoneNumber"
                  required
                  maxlength="15"
                  placeholder="+380XXXXXXXXX"
                  inputmode="tel"
                  autocomplete="tel"
              />
            </div>

            <div>
              <label class="form-label" for="password">Пароль</label>
              <input
                  id="password"
                  class="form-control"
                  type="password"
                  v-model="password"
                  required
                  minlength="8"
                  maxlength="255"
                  autocomplete="new-password"
              />
            </div>

            <div>
              <label class="form-label" for="password2">Підтвердження</label>
              <input
                  id="password2"
                  class="form-control"
                  type="password"
                  v-model="password2"
                  required
                  minlength="8"
                  maxlength="255"
                  autocomplete="new-password"
              />
            </div>

            <div class="d-flex align-items-center justify-content-between mt-2">
              <button class="btn btn-primary" :disabled="loading">
                <span v-if="loading" class="spinner-border spinner-border-sm me-1"></span>
                Зареєструватися
              </button>
              <RouterLink to="/sign-in" class="btn btn-link">Вхід</RouterLink>
            </div>

            <div v-if="error" class="alert alert-danger mt-2 mb-0" role="alert">
              {{ error }}
            </div>
          </form>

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
const phoneNumber = ref('')
const password = ref('')
const password2 = ref('')
const loading = ref(false)
const error = ref(null)

const e164 = /^\+?[1-9]\d{1,14}$/

const submit = async () => {
  error.value = null

  if (username.value.length < 5) { error.value = 'Логін має містити щонайменше 5 символів'; return }
  if (password.value.length < 8) { error.value = 'Пароль має містити щонайменше 8 символів'; return }
  if (password.value !== password2.value) { error.value = 'Паролі не співпадають'; return }
  if (!e164.test(phoneNumber.value)) { error.value = 'Невірний формат телефону'; return }

  loading.value = true
  try {
    await auth.signUp(username.value, password.value, phoneNumber.value)
    router.push({ name: 'profiles' })
  } catch (e) {
    error.value = e?.response?.data?.message || 'Помилка реєстрації'
  } finally {
    loading.value = false
  }
}
</script>