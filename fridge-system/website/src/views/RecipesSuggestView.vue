<template>
  <div class="card shadow-sm recipe-card">
    <div class="card-body">
      <div class="d-flex align-items-center justify-content-between mb-3">
        <h3 class="mb-0">Рекомендований рецепт</h3>
        <button class="btn btn-outline-primary" @click="load" :disabled="loading">
          <span v-if="loading" class="spinner-border spinner-border-sm me-1"></span>
          Оновити
        </button>
      </div>

      <p class="text-muted mb-3">
        Слот: <span class="badge bg-secondary">{{ slotLabel }}</span>
      </p>

      <div class="row justify-content-center">
        <div class="col-12 col-lg-10">
          <div v-if="recipe" class="card h-100 border-0 inner-recipe-card shadow-sm">
            <div class="card-body">
              <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
                <h4 class="card-title mb-0">{{ recipe.title || 'Рецепт' }}</h4>
                <!-- було: bg-info text-dark -->
                <span class="badge badge-accent">{{ ttMeal(recipe?.mealType || resp.generatedForSlot) }}</span>
              </div>

              <div v-if="recipe.usesExpiring?.length" class="mt-3">
                <small class="text-success d-block mb-1">Використано «ризикові» продукти:</small>
                <div class="d-flex flex-wrap gap-2">
                  <span
                      v-for="(p, i) in recipe.usesExpiring"
                      :key="i"
                      class="badge badge-soft-success"
                  >{{ p }}</span>
                </div>
              </div>

              <div class="mt-3 position-relative">
                <div
                    class="note"
                    :class="{'collapsed': !isExpanded}"
                    :style="collapsedStyle"
                >
                  {{ recipe.note }}
                </div>

                <div v-if="showFade" class="fade-edge" />

                <div class="d-flex gap-2 mt-3">
                  <button class="btn btn-sm btn-outline-secondary" @click="isExpanded = !isExpanded">
                    {{ isExpanded ? 'Згорнути' : 'Розгорнути' }}
                  </button>
                  <button class="btn btn-sm btn-outline-dark" @click="copy(recipe.note)">
                    <i class="bi bi-clipboard me-1" /> Скопіювати
                  </button>
                </div>
              </div>

              <div v-if="recipe.ingredients?.length" class="mt-4">
                <h6 class="mb-2">Інгредієнти</h6>
                <ul class="mb-0">
                  <li v-for="(ing, i) in recipe.ingredients" :key="i">{{ ing }}</li>
                </ul>
              </div>

              <div v-if="recipe.steps?.length" class="mt-3">
                <h6 class="mb-2">Кроки</h6>
                <ol class="mb-0">
                  <li v-for="(s, i) in recipe.steps" :key="i">{{ s }}</li>
                </ol>
              </div>
            </div>
          </div>

          <div v-else-if="!loading" class="alert alert-secondary mb-0">
            Поки що немає рекомендацій.
          </div>
        </div>
      </div>

      <div v-if="error" class="alert alert-danger mt-3 mb-0">{{ error }}</div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import api from '../api'

const loading = ref(false)
const error = ref(null)
const resp = reactive({ generatedForSlot: null, recipes: [] })

const isExpanded = ref(false)
const MAX_HEIGHT = 260

const recipe = computed(() => resp.recipes && resp.recipes.length ? resp.recipes[0] : null)

const showFade = computed(() => !isExpanded.value && recipe.value?.note && recipe.value.note.length > 400)
const collapsedStyle = computed(() => !isExpanded.value ? { maxHeight: MAX_HEIGHT + 'px', overflow: 'hidden' } : {})

const MEAL_UA = { BREAKFAST:'Сніданок', LUNCH:'Обід', DINNER:'Вечеря' }
function ttMeal(v){ return v ? (MEAL_UA[String(v).toUpperCase()] || '—') : '—' }
const slotLabel = computed(() => ttMeal(resp.generatedForSlot))

async function load(){
  loading.value = true; error.value = null; isExpanded.value = false
  try{
    const { data } = await api.get('/api/recipes/suggest', { params: { limit: 1 } })
    resp.generatedForSlot = data.generatedForSlot
    resp.recipes = data.recipes || []
  }catch(e){ error.value = e?.response?.data?.message || 'Помилка отримання рецептів' }
  finally{ loading.value = false }
}
async function copy(text){ try{ await navigator.clipboard.writeText(text || '') }catch{} }
onMounted(load)
</script>

<style scoped>
.note{ white-space: pre-wrap; line-height: 1.45; }
.note.collapsed{ mask-image: linear-gradient(180deg, #000 75%, transparent); }
.fade-edge{
  position: absolute; left: 0; right: 0; bottom: 0; height: 48px;
  background: linear-gradient(180deg, rgba(0,0,0,0), var(--c-card-bg));
  pointer-events: none;
}
.recipe-card{ border-radius: 12px; }
.inner-recipe-card{ border-radius: 12px; }
body.auth-theme .recipe-card,
body.auth-theme .inner-recipe-card{
  background-color: var(--c-card-bg);
  border: 1px solid var(--c-card-border);
}
body.auth-theme .card-title{ color: var(--bs-body-color); }

body.auth-theme .btn.btn-outline-primary{
  --bs-btn-color: var(--c-accent);
  --bs-btn-border-color: var(--c-accent);
  --bs-btn-hover-bg: rgba(var(--c-accent-rgb), .12);
  --bs-btn-hover-border-color: var(--c-accent-strong);
  --bs-btn-active-bg: rgba(var(--c-accent-rgb), .18);
  --bs-btn-active-border-color: var(--c-accent-strong);
}

body.auth-theme .badge-accent{
  display:inline-block;
  padding:.35rem .6rem;
  border-radius:.5rem;
  background-color: rgba(var(--c-accent-rgb), .18);
  color: var(--bs-body-color);
  border: 1px solid rgba(var(--c-accent-rgb), .35);
}

body.auth-theme .badge-soft-success{
  background-color: rgba(16,185,129,.15) !important;
  color: #bbf7d0 !important;
  border: 1px solid rgba(16,185,129,.35);
  border-radius:.5rem;
  padding:.3rem .55rem;
  display:inline-block;
}

body.auth-theme .text-muted{ color: var(--c-muted) !important; }

body.auth-theme .alert-danger{
  background-color: rgba(239,68,68,.12); border-color: rgba(239,68,68,.35); color:#fecaca;
}
body.auth-theme .alert-secondary{
  background-color: rgba(148,163,184,.12); border-color: rgba(148,163,184,.35); color:var(--c-muted);
}
</style>