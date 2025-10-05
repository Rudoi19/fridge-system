import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'

const routes = [
    { path: '/', redirect: { name: 'profiles' } },
    { path: '/sign-in',  name: 'sign-in',  component: () => import('@/views/SignInView.vue'),  meta: { public: true, hideNavbar: true } },
    { path: '/sign-up',  name: 'sign-up',  component: () => import('@/views/SignUpView.vue'),  meta: { public: true, hideNavbar: true } },
    { path: '/profiles', name: 'profiles', component: () => import('@/views/ProfileView.vue') },
    { path: '/inventory', name: 'inventory', component: () => import('@/views/InventoryView.vue') },
    { path: '/shopping',  name: 'shopping',  component: () => import('@/views/ShoppingListsView.vue') },
    { path: '/recipes',   name: 'recipes',   component: () => import('@/views/RecipesSuggestView.vue') },
    { path: '/:pathMatch(.*)*', redirect: { name: 'profiles' } },
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes,
})

router.beforeEach((to, from) => {
    const auth = useAuthStore()
    const ui = useUiStore()

    ui.transitionName =
        (from.name === 'sign-in' && to.name === 'sign-up') ? 'slide-left' :
            (from.name === 'sign-up' && to.name === 'sign-in') ? 'slide-right' : 'fade'

    if (!to.meta.public && !auth.isAuthenticated) return { name: 'sign-in' }
    if (to.meta.public && auth.isAuthenticated && (to.name === 'sign-in' || to.name === 'sign-up')) {
        return { name: 'profiles' }
    }
})

export default router