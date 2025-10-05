<template>
  <nav-bar v-if="!hideNavbar" />

  <div class="container py-4">
    <RouterView v-slot="{ Component, route: r }">
      <Transition :name="ui.transitionName" mode="out-in" appear>
        <div :key="r.fullPath" class="route-wrapper">
          <component :is="Component" />
        </div>
      </Transition>
    </RouterView>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUiStore } from '@/stores/ui'
import NavBar from "@/views/NavBar.vue";

const ui = useUiStore()
const route = useRoute()

const hideNavbar = computed(() =>
    route.meta?.hideNavbar === true ||
    route.name === 'sign-in' || route.name === 'sign-up'
)
</script>

<style>
html, body, #app { height: 100%; }
body.auth-theme {
  margin: 0;
  min-height: 100%;
  background: linear-gradient(180deg, var(--c-bg1), var(--c-bg2)) fixed;
  color: var(--bs-body-color);
}

/* Компоненти під тему */
body.auth-theme .card { background-color: var(--c-card-bg); border-color: var(--c-card-border); }
body.auth-theme .form-label { color: var(--bs-body-color); opacity: .9; }
body.auth-theme .form-control {
  background-color: var(--c-input-bg);
  border-color: var(--c-input-border);
  color: var(--bs-body-color);
}
body.auth-theme .form-control::placeholder { color: var(--c-muted); opacity: .8; }
body.auth-theme .form-control:focus {
  border-color: var(--c-accent);
  box-shadow: 0 0 0 .25rem rgba(var(--c-accent-rgb), .25);
}
body.auth-theme .btn.btn-primary {
  background-image: linear-gradient(to bottom, var(--c-accent), var(--c-accent-strong));
  border-color: var(--c-accent);
}
body.auth-theme .btn.btn-primary:hover {
  background-color: var(--c-accent-strong);
  border-color: var(--c-accent-strong);
}

body.theme-ocean {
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
  --bs-link-color: #7dd3fc;
  --bs-link-hover-color: #bae6fd;
}

body.theme-plum {
  --bs-body-color: #ECE9F7;
  --c-bg1: #151226; --c-bg2: #0b0a13;
  --c-card-bg: #1d1733; --c-card-border: #2a2247;
  --c-input-bg: #18122b; --c-input-border: #3b2c66;
  --c-muted: #C7C0DD;
  --c-accent: #a78bfa; --c-accent-strong: #8b5cf6; --c-accent-rgb: 167,139,250;
  --bs-link-color: #c4b5fd; --bs-link-hover-color: #ddd6fe;
}
body.theme-sunset {
  --bs-body-color: #FFF7E6;
  --c-bg1: #1b0f06; --c-bg2: #0e0804;
  --c-card-bg: #201107; --c-card-border: #3a1f0d;
  --c-input-bg: #170c06; --c-input-border: #563015;
  --c-muted: #F1D1A2;
  --c-accent: #f59e0b; --c-accent-strong: #d97706; --c-accent-rgb: 245,158,11;
  --bs-link-color: #fbbf24; --bs-link-hover-color: #fde68a;
}
</style>