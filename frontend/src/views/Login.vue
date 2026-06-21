<template>
  <div style="max-width: 400px; margin: 80px auto; padding: 20px; border: 1px solid #ddd; border-radius: 8px; background: #fff;">
    <h1 style="text-align: center;">家教帮 - 登录</h1>
    <el-input v-model="phone" placeholder="请输入手机号" style="margin-bottom: 10px;" />
    <el-input v-model="password" placeholder="请输入密码" type="password" style="margin-bottom: 10px;" />
    <el-button type="primary" @click="handleLogin" style="width: 100%;">登录</el-button>
    <div style="text-align: center; margin-top: 10px;">
      <router-link to="/register" style="color: #409EFF;">还没有账号？立即注册</router-link>
    </div>
    <div v-if="result" style="margin-top: 15px; background: #f5f5f5; padding: 10px; border-radius: 4px; white-space: pre-wrap; font-size: 13px;">
      {{ result }}
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage } from 'element-plus'

export default {
  data() {
    return {
      phone: '',
      password: '',
      result: ''
    }
  },
  methods: {
    async handleLogin() {
      try {
        const response = await axios.post('/api/user/login', {
          phone: this.phone,
          password: this.password
        })
        const data = response.data
        if (data.code === 200) {
          localStorage.setItem('token', data.data.token)
          localStorage.setItem('role', data.data.user.role)
          localStorage.setItem('username', data.data.user.username)
          localStorage.setItem('userId', data.data.user.id)

          window.dispatchEvent(new Event('user-login'))
          ElMessage.success('登录成功！')

          setTimeout(() => {
            const role = data.data.user.role
            if (role === 1) this.$router.push('/my-demands')
            else if (role === 2) this.$router.push('/my-resume')
            else if (role === 3) this.$router.push('/admin')
            else this.$router.push('/find-demands')
          }, 50)
        } else {
          ElMessage.error(data.message)
        }
      } catch (error) {
        ElMessage.error('请求失败：' + error.message)
      }
    }
  }
}
</script>