<template>
  <div class="card shadow-sm inventory-card">
    <div class="card-body">
      <div class="d-flex align-items-center justify-content-between mb-3">
        <h3 class="mb-0">Мій холодильник</h3>
        <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#addModal">+ Додати продукт</button>
      </div>

      <div class="table-responsive">
        <table class="table align-middle table-theme">
          <thead class="table-header">
          <tr>
            <th>Продукт</th>
            <th>Придатний до</th>
            <th class="text-end">Дії</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="it in sortedItems" :key="it.id">
            <td class="fw-medium">{{ it.productName }}</td>
            <td>
              <span :class="badgeFor(it.expiresAt).cls">{{ badgeFor(it.expiresAt).text }}</span>
            </td>
            <td class="text-end">
              <button class="btn btn-outline-secondary btn-sm me-2" @click="openEdit(it)">Редагувати</button>
              <button class="btn btn-outline-danger btn-sm" @click="remove(it)">Видалити</button>
            </td>
          </tr>
          <tr v-if="!items.length">
            <td colspan="3" class="text-center text-muted py-4">Поки що порожньо</td>
          </tr>
          </tbody>
        </table>
      </div>

      <div v-if="error" class="alert alert-danger mt-3 mb-0">{{ error }}</div>
    </div>
  </div>

  <div class="modal fade" id="addModal" tabindex="-1" ref="addRef">
    <div class="modal-dialog">
      <form class="modal-content" @submit.prevent="create">
        <div class="modal-header">
          <h5 class="modal-title">Новий продукт</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
        </div>
        <div class="modal-body">
          <div class="mb-3">
            <label class="form-label">Назва</label>
            <input class="form-control" v-model.trim="newItem.productName" required />
          </div>
          <div>
            <label class="form-label">Придатний до (опційно)</label>
            <input class="form-control" type="date" v-model="newItem.expiresAt" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" data-bs-dismiss="modal" type="button">Скасувати</button>
          <button class="btn btn-primary" :disabled="saving">
            <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>Додати
          </button>
        </div>
      </form>
    </div>
  </div>

  <div class="modal fade" id="editModal" tabindex="-1" ref="editRef">
    <div class="modal-dialog">
      <form class="modal-content" @submit.prevent="saveEdit">
        <div class="modal-header">
          <h5 class="modal-title">Редагувати</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
        </div>
        <div class="modal-body">
          <div class="mb-3">
            <label class="form-label">Назва</label>
            <input class="form-control" v-model.trim="editItem.productName" required />
          </div>
          <div>
            <label class="form-label">Придатний до (опційно)</label>
            <input class="form-control" type="date" v-model="editItem.expiresAt" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" data-bs-dismiss="modal" type="button">Скасувати</button>
          <button class="btn btn-primary" :disabled="saving">
            <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>Зберегти
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import {ref, reactive, onMounted, computed} from 'vue'
import api from '../api'
import { badgeForExpiry } from '../utils/datetime'
import { Modal } from 'bootstrap'

const items = ref([])
const error = ref(null)
const saving = ref(false)

const addRef = ref(null)
const editRef = ref(null)
let addModal, editModal

const newItem = reactive({ productName: '', expiresAt: '' })
const editItem = reactive({ id: null, productName: '', expiresAt: '' })

const load = async () => {
  error.value = null
  const { data } = await api.get('/api/user/inventory')
  items.value = data || []
}

const create = async () => {
  saving.value = true
  try {
    await api.post('/api/user/inventory', {
      productName: newItem.productName,
      expiresAt: newItem.expiresAt || null
    })
    newItem.productName = ''; newItem.expiresAt = ''
    addModal.hide()
    await load()
  } catch (e) {
    error.value = e?.response?.data?.message || 'Помилка створення'
  } finally { saving.value = false }
}

const openEdit = (it) => {
  editItem.id = it.id
  editItem.productName = it.productName
  editItem.expiresAt = it.expiresAt || ''
  editModal.show()
}
const expiryTs = (d) => {
  if (!d) return Number.POSITIVE_INFINITY
  const t = new Date(d).getTime()
  return Number.isFinite(t) ? t : Number.POSITIVE_INFINITY
}

const sortedItems = computed(() => {
  return [...items.value].sort((a, b) => {
    const diff = expiryTs(a.expiresAt) - expiryTs(b.expiresAt)
    if (diff !== 0) return diff
    const an = (a.productName || '').toString()
    const bn = (b.productName || '').toString()
    return an.localeCompare(bn, 'uk', { sensitivity: 'base' })
  })
})

const saveEdit = async () => {
  saving.value = true
  try {
    await api.put(`/api/user/inventory/${editItem.id}`, {
      productName: editItem.productName,
      expiresAt: editItem.expiresAt || null
    })
    editModal.hide()
    await load()
  } catch (e) {
    error.value = e?.response?.data?.message || 'Помилка оновлення'
  } finally { saving.value = false }
}

const remove = async (it) => {
  if (!confirm(`Видалити "${it.productName}"?`)) return
  await api.delete(`/api/user/inventory/${it.id}`)
  await load()
}

const badgeFor = (d) => badgeForExpiry(d)

onMounted(async () => {
  await load()
  addModal = new Modal(addRef.value)
  editModal = new Modal(editRef.value)
})
</script>

<style>
body.auth-theme .inventory-card{
  background-color: var(--c-card-bg);
  border: 1px solid var(--c-card-border);
}
body.auth-theme .inventory-card h3{ color: var(--bs-body-color); }

body.auth-theme .table-theme{
  --bs-table-color: var(--bs-body-color);
  --bs-table-bg: transparent;
  --bs-table-border-color: rgba(255,255,255,.08);
  --bs-table-striped-bg: rgba(255,255,255,.03);
  --bs-table-hover-bg: rgba(var(--c-accent-rgb), .08);
  --bs-table-striped-color: var(--bs-body-color);
  --bs-table-hover-color: var(--bs-body-color);
}
body.auth-theme .table-theme tbody tr:hover{
  transition: background-color .15s ease;
}
body.auth-theme .table-header{
  background-color: rgba(255,255,255,.04);
  color: var(--c-muted);
  border-bottom: 1px solid var(--c-card-border);
}
body.auth-theme .table-theme .fw-medium{ color: var(--bs-body-color); }

body.auth-theme .btn.btn-primary{
  background-image: linear-gradient(to bottom, var(--c-accent), var(--c-accent-strong));
  border-color: var(--c-accent);
}
body.auth-theme .btn.btn-outline-secondary{
  --bs-btn-color: var(--c-muted);
  --bs-btn-border-color: var(--c-input-border);
  --bs-btn-hover-bg: rgba(var(--c-accent-rgb), .1);
  --bs-btn-hover-border-color: var(--c-accent);
  --bs-btn-active-bg: rgba(var(--c-accent-rgb), .16);
  --bs-btn-active-border-color: var(--c-accent);
}
body.auth-theme .btn.btn-outline-danger{
  --bs-btn-color: #fca5a5; /* red-300 */
  --bs-btn-border-color: rgba(239,68,68,.55);
  --bs-btn-hover-bg: rgba(239,68,68,.12);
  --bs-btn-hover-border-color: rgba(239,68,68,.75);
  --bs-btn-active-bg: rgba(239,68,68,.18);
  --bs-btn-active-border-color: rgba(239,68,68,.9);
}

body.auth-theme .badge{ border: 1px solid transparent; }
body.auth-theme .badge.bg-success,
body.auth-theme .badge.text-bg-success{
  background-color: rgba(16,185,129,.15) !important;
  color: #bbf7d0 !important;
  border-color: rgba(16,185,129,.35);
}
body.auth-theme .badge.bg-warning,
body.auth-theme .badge.text-bg-warning{
  background-color: rgba(245,158,11,.18) !important;
  color: #fde68a !important;
  border-color: rgba(245,158,11,.4);
}
body.auth-theme .badge.bg-danger,
body.auth-theme .badge.text-bg-danger{
  background-color: rgba(239,68,68,.18) !important;
  color: #fecaca !important;
  border-color: rgba(239,68,68,.4);
}
body.auth-theme .badge.bg-secondary,
body.auth-theme .badge.text-bg-secondary{
  background-color: rgba(148,163,184,.16) !important;/* slate-400 */
  color: var(--c-muted) !important;
  border-color: rgba(148,163,184,.35);
}

body.auth-theme .modal-content{
  background-color: var(--c-card-bg);
  color: var(--bs-body-color);
  border: 1px solid var(--c-card-border);
}
body.auth-theme .modal-header,
body.auth-theme .modal-footer{
  border-color: var(--c-card-border);
  background-color: rgba(255,255,255,.03);
}
body.auth-theme .btn-close{
  filter: invert(1) grayscale(100%) opacity(.85);
}
body.auth-theme .modal .form-control{
  background-color: var(--c-input-bg);
  border-color: var(--c-input-border);
  color: var(--bs-body-color);
}
body.auth-theme .modal .form-control:focus{
  border-color: var(--c-accent);
  box-shadow: 0 0 0 .25rem rgba(var(--c-accent-rgb), .25);
}
</style>