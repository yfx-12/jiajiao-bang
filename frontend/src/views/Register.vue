<template>
  <div style="max-width: 500px; margin: 50px auto; padding: 30px; border: 1px solid #ddd; border-radius: 8px;">
    <h1 style="text-align: center;">📝 注册家教帮</h1>
    <p style="text-align: center; color: #999; margin-bottom: 20px;">选择角色并填写信息，注册后需等待管理员审核</p>

    <el-form :model="form" label-width="80px">
      <!-- 角色选择 -->
      <el-form-item label="注册为">
        <el-radio-group v-model="form.role">
          <el-radio :label="1">家长</el-radio>
          <el-radio :label="2">教师</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="用户名">
        <el-input v-model="form.username" placeholder="请输入用户名" />
      </el-form-item>

      <el-form-item label="手机号">
        <el-input v-model="form.phone" placeholder="请输入手机号" />
      </el-form-item>

      <el-form-item label="密码">
        <el-input v-model="form.password" type="password" placeholder="请设置密码（至少6位）" />
      </el-form-item>

      <el-form-item label="确认密码">
        <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" />
      </el-form-item>

      <el-form-item label="邮箱（选填）">
        <el-input v-model="form.email" placeholder="请输入邮箱" />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleRegister" style="width: 100%;">注册</el-button>
      </el-form-item>
    </el-form>

    <p style="text-align: center;">
      已有账号？<router-link to="/login" style="color: #409EFF;">立即登录</router-link>
    </p>

    <div v-if="result" style="margin-top: 15px; background: #f5f5f5; padding: 10px; border-radius: 4px; text-align: center;">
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
      form: {
        role: 1,
        username: '',
        phone: '',
        password: '',
        confirmPassword: '',
        email: ''
      },
      result: ''
    }
  },
  methods: {
    async handleRegister() {
      // 基础校验
      if (!this.form.username.trim()) {
        ElMessage.warning('请输入用户名')
        return
      }
      if (!this.form.phone.trim()) {
        ElMessage.warning('请输入手机号')
        return
      }
      if (this.form.password.length < 6) {
        ElMessage.warning('密码至少6位')
        return
      }
      if (this.form.password !== this.form.confirmPassword) {
        ElMessage.warning('两次密码不一致')
        return
      }

      try {
        const response = await axios.post('/api/user/register', {
          role: this.form.role,
          username: this.form.username,
          phone: this.form.phone,
          password: this.form.password,
          email: this.form.email || ''
        })
        const data = response.data
        if (data.code === 200) {
          this.result = '✅ 注册成功！请等待管理员审核，审核通过后即可登录。'
          ElMessage.success('注册成功，请等待审核')
          // 3秒后跳转到登录页
          setTimeout(() => {
            this.$router.push('/login')
          }, 3000)
        } else {
          ElMessage.error(data.message)
        }
      } catch (error) {
        ElMessage.error('注册失败：' + error.message)
      }
    }
  }
}
</script>