import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import FindDemands from '../views/FindDemands.vue'
import FindTeachers from '../views/FindTeachers.vue'
import PublishDemand from '../views/PublishDemand.vue'
import MyDemands from '../views/MyDemands.vue'
import ResumeDetail from '../views/ResumeDetail.vue'
import EditResume from '../views/EditResume.vue'
import MyIntentions from '../views/MyIntentions.vue'
import MyOrders from '../views/MyOrders.vue'
import Admin from '../views/Admin.vue'
import ProfileSettings from '../views/ProfileSettings.vue'

const routes = [
    { path: '/', redirect: '/find-demands' },
    { path: '/login', name: 'Login', component: Login },
    { path: '/register', name: 'Register', component: Register },
    { path: '/find-demands', name: 'FindDemands', component: FindDemands },
    { path: '/find-teachers', name: 'FindTeachers', component: FindTeachers },
    { path: '/publish', name: 'PublishDemand', component: PublishDemand, meta: { roles: [1] } },
    { path: '/my-demands', name: 'MyDemands', component: MyDemands, meta: { roles: [1] } },
    { path: '/my-resume', name: 'ResumeDetail', component: ResumeDetail, meta: { roles: [2] } },
    { path: '/edit-resume', name: 'EditResume', component: EditResume, meta: { roles: [2] } },
    { path: '/my-intentions', name: 'MyIntentions', component: MyIntentions, meta: { roles: [1, 2] } },
    { path: '/my-orders', name: 'MyOrders', component: MyOrders, meta: { roles: [1, 2] } },
    { path: '/admin', name: 'Admin', component: Admin, meta: { roles: [3] } },
    { path: '/settings', name: 'ProfileSettings', component: ProfileSettings, meta: { roles: [1, 2, 3] } }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from) => {
    const token = localStorage.getItem('token')
    const role = parseInt(localStorage.getItem('role'))

    const publicPages = ['/', '/login', '/register', '/find-demands', '/find-teachers']
    if (publicPages.includes(to.path)) {
        return true
    }

    if (!token) {
        return { path: '/login' }
    }

    if (to.meta && to.meta.roles && !to.meta.roles.includes(role)) {
        if (role === 1) return { path: '/my-demands' }
        if (role === 2) return { path: '/my-resume' }
        if (role === 3) return { path: '/admin' }
        return { path: '/login' }
    }

    return true
})

export default router