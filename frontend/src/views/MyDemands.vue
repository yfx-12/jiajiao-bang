<template>
  <div style="max-width: 900px; margin: 30px auto; padding: 20px;">
    <h2>📋 我的需求</h2>
    <el-table :data="demands" border style="width: 100%;" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="subject" label="科目" width="100" />
      <el-table-column prop="grade" label="年级" width="100" />
      <el-table-column prop="expectedSalary" label="期望薪酬" width="120" />
      <el-table-column prop="location" label="授课地点" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success">开放中</el-tag>
          <el-tag v-else-if="row.status === 2" type="warning">已匹配</el-tag>
          <el-tag v-else type="info">已关闭</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" size="small" type="danger" @click="closeDemand(row.id)">下架</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="demands.length === 0 && !loading" style="text-align: center; padding: 40px; color: #999;">
      暂无发布的需求
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  data() {
    return {
      demands: [],
      loading: false
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const token = localStorage.getItem('token')
      if (!token) {
        ElMessage.warning('请先登录')
        return
      }
      this.loading = true
      try {
        const myRes = await axios.get('/api/demand/my', {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (myRes.data.code === 200) {
          this.demands = myRes.data.data
        }
      } catch (error) {
        ElMessage.error('加载失败：' + error.message)
      } finally {
        this.loading = false
      }
    },

    async closeDemand(id) {
      const token = localStorage.getItem('token')
      try {
        await ElMessageBox.confirm('确认下架该需求？', '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const response = await axios.put(`/api/demand/close/${id}`, {}, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          ElMessage.success('下架成功')
          this.loadData()
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('操作失败：' + error.message)
        }
      }
    }
  }
}
</script>