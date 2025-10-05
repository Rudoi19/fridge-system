import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'

import 'bootstrap/dist/css/bootstrap.min.css'
import 'bootstrap'
import './assets/main.css'
import './assets/transitions.css'

const app = createApp(App)
app.use(createPinia())
document.body.classList.add('auth-theme', 'theme-ocean')
app.use(router)
router.isReady().then(() => {
    app.mount('#app')
})