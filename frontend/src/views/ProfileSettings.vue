<template>
  <div style="max-width: 600px; margin: 30px auto; padding: 20px; border: 1px solid #ddd; border-radius: 8px; background: #fff;">
    <h2>👤 个人设置</h2>
    <p style="color: #999; margin-bottom: 20px;">修改你的账号信息</p>

    <el-form label-width="100px">
      <!-- 只读信息 -->
      <el-form-item label="用户ID">
        <span>{{ userInfo.id }}</span>
      </el-form-item>
      <el-form-item label="角色">
        <span>{{ ['', '家长', '教师', '管理员'][userInfo.role] }}</span>
      </el-form-item>

      <!-- 用户名 -->
      <el-form-item label="用户名">
        <el-input v-model="userInfo.username" placeholder="请输入用户名" />
      </el-form-item>

      <!-- 手机号 -->
      <el-form-item label="手机号">
        <el-input v-model="userInfo.phone" placeholder="请输入手机号" />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="updateInfo">保存信息</el-button>
      </el-form-item>

      <el-divider />

      <h4>🔒 修改密码</h4>
      <el-form-item label="旧密码">
        <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入旧密码" />
      </el-form-item>
      <el-form-item label="新密码">
        <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" />
      </el-form-item>
      <el-form-item label="确认新密码">
        <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="changePassword">修改密码</el-button>
      </el-form-item>
    </el-form>

    <div v-if="message" style="margin-top: 15px; background: #f5f5f5; padding: 10px; border-radius: 4px;">
      {{ message }}
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage } from 'element-plus'

export default {
  data() {
    return {
      userInfo: {
        id: '',
        role: 0,
        username: '',
        phone: ''
      },
      pwdForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      message: ''
    }
  },
  mounted() {
    this.fetchUserInfo()
  },
  methods: {
    async fetchUserInfo() {
      const token = localStorage.getItem('token')
      try {
        const response = await axios.get('/api/user/me', {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          this.userInfo = response.data.data
        }
      } catch (error) {
        ElMessage.error('加载用户信息失败：' + error.message)
      }
    },

    async updateInfo() {
      if (!this.userInfo.username.trim()) {
        ElMessage.warning('用户名不能为空')
        return
      }
      if (!this.userInfo.phone.trim()) {
        ElMessage.warning('手机号不能为空')
        return
      }
      const token = localStorage.getItem('token')
      try {
        const response = await axios.put('/api/user/update', {
          username: this.userInfo.username,
          phone: this.userInfo.phone
        }, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          ElMessage.success('更新成功')
          // 更新 localStorage 中的用户名
          localStorage.setItem('username', this.userInfo.username)
          // 通知 App.vue 刷新
          window.dispatchEvent(new Event('user-login'))
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('更新失败：' + error.message)
      }
    },

    async changePassword() {
      if (!this.pwdForm.oldPassword) {
        ElMessage.warning('请输入旧密码')
        return
      }
      if (this.pwdForm.newPassword.length < 6) {
        ElMessage.warning('新密码至少6位')
        return
      }
      if (this.pwdForm.newPassword !== this.pwdForm.confirmPassword) {
        ElMessage.warning('两次输入的新密码不一致')
        return
      }
      const token = localStorage.getItem('token')
      try {
        const response = await axios.put('/api/user/change-password', {
          oldPassword: this.pwdForm.oldPassword,
          newPassword: this.pwdForm.newPassword
        }, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          ElMessage.success('密码修改成功，请重新登录')
          this.pwdForm = { oldPassword: '', newPassword: '', confirmPassword: '' }
          // 退出登录
          this.$router.push('/login')
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('修改失败：' + error.message)
      }
    }
  }
}
</script>