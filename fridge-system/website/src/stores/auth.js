import { defineStore } from 'pinia'
import api from '../api'

export const useAuthStore = defineStore('auth', {
    state: () => ({
        token: localStorage.getItem('token') || null,
        username: localStorage.getItem('username') || null,
    }),
    getters: {
        isAuthenticated: (s) => !!s.token,
    },
    actions: {
        async signIn(username, password) {
            const { data } = await api.post('/auth/sign-in', { username, password })
            if (!data?.token) throw new Error('No token in response')
            this.token = data.token
            this.username = username
            localStorage.setItem('token', data.token)
            localStorage.setItem('username', username)
        },
        async signUp(username, password, phoneNumber) {
            const { data } = await api.post('/auth/sign-up', { username, password, phoneNumber })
            if (data?.token) {
                this.token = data.token
                this.username = username
                localStorage.setItem('token', data.token)
                localStorage.setItem('username', username)
            } else {
                await this.signIn(username, password)
            }
        },
        logout() {
            this.token = null
            this.username = null
            localStorage.removeItem('token')
            localStorage.removeItem('username')
        },
    },
})