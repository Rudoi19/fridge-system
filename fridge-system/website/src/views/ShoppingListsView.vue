<template>
  <div class="card shadow-sm shopping-card">
    <div class="card-body">
      <div class="d-flex align-items-center justify-content-between mb-3">
        <h3 class="mb-0">Списки покупок</h3>
        <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#newListModal">+ Новий список</button>
      </div>

      <div class="table-responsive">
        <table class="table align-middle table-theme">
          <thead class="table-header">
          <tr>
            <th>Назва</th>
            <th>Заплановано</th>
            <th>Надіслано</th>
            <th class="text-end">Дії</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="l in lists" :key="l.id">
            <td class="fw-medium">{{ l.title || 'Без назви' }}</td>
            <td>{{ prettyLdt(l.scheduledAt) }}</td>
            <td>
              <span v-if="l.messageSentAt" class="badge badge-soft-success">{{ prettyLdt(l.messageSentAt) }}</span>
              <span v-else class="badge badge-soft-secondary">—</span>
            </td>
            <td class="text-end">
              <button class="btn btn-outline-secondary btn-sm me-2" @click="openEdit(l)">Редагувати</button>
              <button class="btn btn-outline-primary btn-sm me-2" @click="sendNow(l)">Надіслати зараз</button>
              <button class="btn btn-outline-danger btn-sm" @click="del(l)">Видалити</button>
            </td>
          </tr>
          <tr v-if="!lists.length">
            <td colspan="4" class="text-center text-muted py-4">Ще немає списків</td>
          </tr>
          </tbody>
        </table>
      </div>

      <div v-if="error" class="alert alert-danger mt-3 mb-0">{{ error }}</div>
    </div>
  </div>

  <div class="modal fade" id="newListModal" tabindex="-1" ref="newRef">
    <div class="modal-dialog modal-lg">
      <form class="modal-content" @submit.prevent="create">
        <div class="modal-header">
          <h5 class="modal-title">Новий список</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
        </div>
        <div class="modal-body">
          <div class="row g-3">
            <div class="col-md-6">
              <label class="form-label">Назва</label>
              <input class="form-control" v-model.trim="form.title" />
            </div>
            <div class="col-md-6">
              <label class="form-label">Надіслати SMS (дата/час)</label>
              <input class="form-control" type="datetime-local" v-model="form.scheduledAt" />
            </div>
          </div>

          <div class="mt-3">
            <div class="d-flex align-items-center justify-content-between">
              <h6 class="mb-0">Позиції</h6>
              <button class="btn btn-sm btn-outline-primary" type="button" @click="addItem">+ Додати</button>
            </div>

            <div class="table-responsive mt-2">
              <table class="table table-theme compact">
                <thead>
                <tr>
                  <th>Назва</th><th style="width:140px;">К-сть</th><th style="width:120px;">Од.</th><th style="width:60px;"></th>
                </tr>
                </thead>
                <tbody>
                <tr v-for="(it, idx) in form.items" :key="idx">
                  <td><input class="form-control" v-model="it.name" placeholder="Молоко" /></td>
                  <td><input class="form-control" v-model.number="it.qty" type="number" step="0.01" /></td>
                  <td><input class="form-control" v-model="it.unit" placeholder="л/шт/кг" /></td>
                  <td class="text-end">
                    <button class="btn btn-outline-danger btn-sm" type="button" @click="removeItem(idx)">—</button>
                  </td>
                </tr>
                <tr v-if="!form.items.length">
                  <td colspan="4" class="text-muted text-center">Додайте хоч одну позицію</td>
                </tr>
                </tbody>
              </table>
            </div>
          </div>

        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" type="button" data-bs-dismiss="modal">Скасувати</button>
          <button class="btn btn-primary" :disabled="saving">
            <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>Створити
          </button>
        </div>
      </form>
    </div>
  </div>

  <div class="modal fade" id="editListModal" tabindex="-1" ref="editRef">
    <div class="modal-dialog">
      <form class="modal-content" @submit.prevent="patch">
        <div class="modal-header">
          <h5 class="modal-title">Редагувати список</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
        </div>
        <div class="modal-body">
          <div class="mb-3">
            <label class="form-label">Назва</label>
            <input class="form-control" v-model.trim="edit.title" />
          </div>
          <div>
            <label class="form-label">SMS (дата/час)</label>
            <input class="form-control" type="datetime-local" v-model="edit.scheduledAt" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" type="button" data-bs-dismiss="modal">Скасувати</button>
          <button class="btn btn-primary" :disabled="saving">
            <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>Зберегти
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../api'
import { prettyLdt, inputToLdt, ldtToInput } from '../utils/datetime'
import { Modal } from 'bootstrap'

const lists = ref([])
const error = ref(null)
const saving = ref(false)

const newRef = ref(null)
const editRef = ref(null)
let newModal, editModal

const form = reactive({ title:'', scheduledAt:'', items: [ { name:'', qty:null, unit:'' } ] })
const edit = reactive({ id:null, title:'', scheduledAt:'' })

const load = async () => {
  error.value = null
  const { data } = await api.get('/api/user/shopping-lists')
  lists.value = data || []
}

const addItem = () => form.items.push({ name:'', qty:null, unit:'' })
const removeItem = (i) => form.items.splice(i,1)

const create = async () => {
  saving.value = true
  try {
    const payload = {
      title: form.title || null,
      scheduledAt: inputToLdt(form.scheduledAt),
      items: form.items.filter(i => i.name && i.name.trim().length > 0)
    }
    await api.post('/api/user/shopping-lists', payload)
    form.title = ''; form.scheduledAt = ''; form.items = [{ name:'', qty:null, unit:'' }]
    newModal.hide()
    await load()
  } catch (e) {
    error.value = e?.response?.data?.message || 'Помилка створення'
  } finally { saving.value = false }
}

const openEdit = (l) => {
  edit.id = l.id
  edit.title = l.title || ''
  edit.scheduledAt = l.scheduledAt ? ldtToInput(l.scheduledAt) : ''
  editModal.show()
}

const patch = async () => {
  saving.value = true
  try {
    await api.patch(`/api/user/shopping-lists/${edit.id}`, {
      title: edit.title,
      scheduledAt: inputToLdt(edit.scheduledAt)
    })
    editModal.hide()
    await load()
  } catch (e) {
    error.value = e?.response?.data?.message || 'Помилка оновлення'
  } finally { saving.value = false }
}

const sendNow = async (l) => {
  await api.post(`/api/user/shopping-lists/${l.id}/send-now`)
  await load()
}

const del = async (l) => {
  if (!confirm(`Видалити список "${l.title || 'Без назви'}"?`)) return
  await api.delete(`/api/user/shopping-lists/${l.id}`)
  await load()
}

onMounted(async () => {
  await load()
  newModal = new Modal(newRef.value)
  editModal = new Modal(editRef.value)
})
</script>
<style>
body.auth-theme .shopping-card{
  background-color: var(--c-card-bg);
  border: 1px solid var(--c-card-border);
}
body.auth-theme .shopping-card h3{ color: var(--bs-body-color); }

body.auth-theme .table-theme{
  --bs-table-color: var(--bs-body-color);
  --bs-table-bg: transparent;
  --bs-table-border-color: rgba(255,255,255,.08);
  --bs-table-striped-bg: rgba(255,255,255,.03);
  --bs-table-hover-bg: rgba(var(--c-accent-rgb), .08);
  --bs-table-striped-color: var(--bs-body-color);
  --bs-table-hover-color: var(--bs-body-color);
}
body.auth-theme .table-theme tbody tr:hover{ transition: background-color .15s ease; }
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
body.auth-theme .btn.btn-outline-primary{
  --bs-btn-color: var(--c-accent);
  --bs-btn-border-color: var(--c-accent);
  --bs-btn-hover-bg: rgba(var(--c-accent-rgb), .12);
  --bs-btn-hover-border-color: var(--c-accent-strong);
  --bs-btn-active-bg: rgba(var(--c-accent-rgb), .18);
  --bs-btn-active-border-color: var(--c-accent-strong);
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
  --bs-btn-color: #fca5a5;
  --bs-btn-border-color: rgba(239,68,68,.55);
  --bs-btn-hover-bg: rgba(239,68,68,.12);
  --bs-btn-hover-border-color: rgba(239,68,68,.75);
  --bs-btn-active-bg: rgba(239,68,68,.18);
  --bs-btn-active-border-color: rgba(239,68,68,.9);
}

body.auth-theme .badge-soft-success{
  background-color: rgba(16,185,129,.15) !important;
  color: #bbf7d0 !important;
  border: 1px solid rgba(16,185,129,.35);
  border-radius:.5rem;
  padding:.35rem .55rem;
}
body.auth-theme .badge-soft-secondary{
  background-color: rgba(148,163,184,.16) !important;
  color: var(--c-muted) !important;
  border: 1px solid rgba(148,163,184,.35);
  border-radius:.5rem;
  padding:.35rem .55rem;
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
body.auth-theme .btn-close{ filter: invert(1) grayscale(100%) opacity(.85); }
body.auth-theme .modal .form-control{
  background-color: var(--c-input-bg);
  border-color: var(--c-input-border);
  color: var(--bs-body-color);
}
body.auth-theme .modal .form-control:focus{
  border-color: var(--c-accent);
  box-shadow: 0 0 0 .25rem rgba(var(--c-accent-rgb), .25);
}

body.auth-theme .text-muted{ color: var(--c-muted) !important; }
</style>