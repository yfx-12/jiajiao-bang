<template>
  <div id="app">
    <div style="padding: 16px 30px; background: linear-gradient(135deg, #409EFF, #2d7dd2); color: white; display: flex; gap: 25px; align-items: center; flex-wrap: wrap; box-shadow: 0 2px 8px rgba(0,0,0,0.1);">
      <span style="font-weight: bold; font-size: 20px; letter-spacing: 1px;">🏠 家教帮</span>

      <router-link to="/find-demands" style="color: rgba(255,255,255,0.8); text-decoration: none; padding: 4px 8px; border-radius: 4px; transition: all 0.3s; position: relative;" active-class="nav-active">找需求</router-link>
      <router-link to="/find-teachers" style="color: rgba(255,255,255,0.8); text-decoration: none; padding: 4px 8px; border-radius: 4px; transition: all 0.3s; position: relative;" active-class="nav-active">找教师</router-link>

      <template v-if="isLoggedIn">
        <router-link to="/publish" style="color: rgba(255,255,255,0.8); text-decoration: none; padding: 4px 8px; border-radius: 4px; transition: all 0.3s; position: relative;" active-class="nav-active" v-if="role === 1">发布需求</router-link>
        <router-link to="/my-demands" style="color: rgba(255,255,255,0.8); text-decoration: none; padding: 4px 8px; border-radius: 4px; transition: all 0.3s; position: relative;" active-class="nav-active" v-if="role === 1">我的需求</router-link>
        <router-link to="/my-intentions" style="color: rgba(255,255,255,0.8); text-decoration: none; padding: 4px 8px; border-radius: 4px; transition: all 0.3s; position: relative;" active-class="nav-active" v-if="role === 1 || role === 2">
          我的意向
          <span v-if="unreadCount > 0" style="position: absolute; top: -4px; right: -8px; background: #FF4444; color: white; font-size: 11px; border-radius: 50%; padding: 0 5px; min-width: 18px; height: 18px; line-height: 18px; text-align: center; font-weight: bold; box-shadow: 0 2px 4px rgba(255,68,68,0.4);">
            {{ unreadCount > 99 ? '99+' : unreadCount }}
          </span>
        </router-link>
        <router-link to="/my-resume" style="color: rgba(255,255,255,0.8); text-decoration: none; padding: 4px 8px; border-radius: 4px; transition: all 0.3s; position: relative;" active-class="nav-active" v-if="role === 2">我的简历</router-link>
        <router-link to="/my-orders" style="color: rgba(255,255,255,0.8); text-decoration: none; padding: 4px 8px; border-radius: 4px; transition: all 0.3s; position: relative;" active-class="nav-active" v-if="role === 1 || role === 2">我的订单</router-link>
        <router-link to="/admin" style="color: rgba(255,255,255,0.8); text-decoration: none; padding: 4px 8px; border-radius: 4px; transition: all 0.3s; position: relative;" active-class="nav-active" v-if="role === 3">后台管理</router-link>
      </template>

      <template v-if="!isLoggedIn">
        <router-link to="/login" style="color: rgba(255,255,255,0.8); text-decoration: none; padding: 4px 8px; border-radius: 4px; transition: all 0.3s; position: relative;" active-class="nav-active">登录</router-link>
        <router-link to="/register" style="background: rgba(255,255,255,0.2); color: white; text-decoration: none; padding: 4px 12px; border-radius: 4px; transition: all 0.3s; position: relative;" active-class="nav-active">注册</router-link>
      </template>

      <span style="margin-left: auto; color: rgba(255,255,255,0.9); font-size: 14px; display: flex; align-items: center; gap: 12px;" v-if="isLoggedIn">
        <span>欢迎，{{ username }}</span>
        <router-link to="/settings" style="color: rgba(255,255,255,0.8); text-decoration: none; padding: 4px 8px; border-radius: 4px; transition: all 0.3s; font-size: 13px;" active-class="nav-active">个人设置</router-link>
        <el-button size="small" @click="handleLogout" style="background: rgba(255,255,255,0.2); color: white; border: none; padding: 4px 14px; border-radius: 4px; cursor: pointer; transition: 0.3s;">退出</el-button>
      </span>
    </div>
    <router-view />
  </div>
</template>

<style>
body {
  font-family: 'Microsoft YaHei', sans-serif;
  background: #f0f2f5;
  margin: 0;
}

.nav-active {
  color: #fff !important;
  background: rgba(255, 255, 255, 0.2);
  font-weight: bold;
}

.el-button--small {
  font-size: 13px;
}
</style>

<script>
import axios from 'axios'

export default {
  name: 'App',
  data() {
    return {
      role: null,
      username: '',
      unreadCount: 0,
      pollingTimer: null
    }
  },
  computed: {
    isLoggedIn() {
      return this.role !== null && this.role !== undefined
    }
  },
  mounted() {
    this.loadUserInfo()
    this.startPolling()
    window.addEventListener('user-login', this.handleUserLogin)
    window.addEventListener('storage', this.handleStorageChange)
  },
  beforeUnmount() {
    this.stopPolling()
    window.removeEventListener('user-login', this.handleUserLogin)
    window.removeEventListener('storage', this.handleStorageChange)
  },
  watch: {
    '$route'() {
      this.loadUserInfo()
      this.fetchUnreadCount()
    }
  },
  methods: {
    loadUserInfo() {
      const token = localStorage.getItem('token')
      if (token) {
        this.role = parseInt(localStorage.getItem('role'))
        this.username = localStorage.getItem('username') || ''
      } else {
        this.role = null
        this.username = ''
      }
      this.$forceUpdate()
    },

    startPolling() {
      this.fetchUnreadCount()
      this.pollingTimer = setInterval(() => {
        this.fetchUnreadCount()
      }, 15000)
    },

    stopPolling() {
      if (this.pollingTimer) {
        clearInterval(this.pollingTimer)
        this.pollingTimer = null
      }
    },

    async fetchUnreadCount() {
      const token = localStorage.getItem('token')
      if (!token) {
        this.unreadCount = 0
        return
      }
      try {
        const response = await axios.get('/api/intention/unread/count', {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          this.unreadCount = response.data.data || 0
        }
      } catch (error) {
        console.error('获取未读消息失败', error)
      }
    },

    handleUserLogin() {
      this.loadUserInfo()
      this.fetchUnreadCount()
    },

    handleStorageChange(event) {
      if (event.key === 'token' || event.key === 'role' || event.key === 'username') {
        this.loadUserInfo()
        this.fetchUnreadCount()
      }
    },

    handleLogout() {
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('username')
      localStorage.removeItem('userId')
      this.role = null
      this.username = ''
      this.unreadCount = 0
      this.$router.push('/find-demands')
    }
  }
}
</script>