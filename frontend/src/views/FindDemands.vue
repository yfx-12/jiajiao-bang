<template>
  <div style="max-width: 1100px; margin: 30px auto; padding: 20px; background: #fff; border-radius: 8px;">
    <h2>🔍 找需求</h2>
    <p style="color: #999; margin-bottom: 20px;">浏览所有家长发布的开放需求</p>

    <!-- 筛选栏 -->
    <div style="display: flex; gap: 15px; margin-bottom: 20px; flex-wrap: wrap; align-items: center;">
      <el-select v-model="filterSubject" placeholder="全部科目" clearable style="width: 150px;">
        <el-option v-for="item in subjectOptions" :key="item.code" :label="item.name" :value="item.name" />
      </el-select>
      <el-input v-model="filterLocation" placeholder="输入授课地点" clearable style="width: 200px;" />
      <el-button type="primary" @click="loadDemands">搜索</el-button>
      <el-button @click="resetFilter">重置</el-button>
    </div>

    <el-table :data="demands" border style="width: 100%;" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="subject" label="科目" width="100" />
      <el-table-column prop="grade" label="年级" width="100" />
      <el-table-column prop="expectedSalary" label="期望薪酬" width="120" />
      <el-table-column prop="location" label="授课地点" width="140" />
      <el-table-column prop="createdAt" label="发布时间" width="170" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" type="info" @click="viewDetail(row)">查看详情</el-button>
          <el-button
              v-if="isLoggedIn && role === 2 && row.status === 1"
              size="small" type="primary"
              @click="handleApply(row.id)"
          >申请接单</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="demands.length === 0 && !loading" style="text-align: center; padding: 40px; color: #999;">
      暂无匹配的需求
    </div>

    <!-- 查看详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="📄 需求详情" width="550px">
      <div v-if="currentDemand">
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 6px 20px;">
          <p><strong>科目：</strong>{{ currentDemand.subject }}</p>
          <p><strong>年级：</strong>{{ currentDemand.grade }}</p>
          <p><strong>授课方式：</strong>{{ ['线下', '线上', '均可'][currentDemand.teachMode] }}</p>
          <p><strong>期望薪酬：</strong>{{ currentDemand.expectedSalary || '面议' }}</p>
          <p><strong>授课地点：</strong>{{ currentDemand.location || '未指定' }}</p>
          <p><strong>时间要求：</strong>{{ currentDemand.timeRequire || '未指定' }}</p>
          <p><strong>发布时间：</strong>{{ formatDate(currentDemand.createdAt) }}</p>
          <p><strong>状态：</strong>
            <el-tag v-if="currentDemand.status === 1" type="success">开放中</el-tag>
            <el-tag v-else-if="currentDemand.status === 2" type="warning">已匹配</el-tag>
            <el-tag v-else type="info">已关闭</el-tag>
          </p>
        </div>
        <el-divider />
        <p><strong>详细描述：</strong></p>
        <p style="background: #f5f5f5; padding: 12px; border-radius: 4px; white-space: pre-wrap;">{{ currentDemand.description || '暂无描述' }}</p>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button
            v-if="isLoggedIn && role === 2 && currentDemand && currentDemand.status === 1"
            type="primary"
            @click="applyFromDetail"
        >申请接单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  data() {
    return {
      demands: [],
      loading: false,
      role: parseInt(localStorage.getItem('role')) || 0,
      detailDialogVisible: false,
      currentDemand: null,
      subjectOptions: [],
      filterSubject: '',
      filterLocation: ''
    }
  },
  computed: {
    isLoggedIn() {
      return !!localStorage.getItem('token')
    }
  },
  mounted() {
    this.loadSubjects()
    this.loadDemands()
  },
  methods: {
    async loadSubjects() {
      try {
        const response = await axios.get('/api/dict/subjects')
        if (response.data.code === 200) {
          this.subjectOptions = response.data.data
        }
      } catch (e) {
        console.error('加载科目失败', e)
      }
    },

    async loadDemands() {
      this.loading = true
      try {
        const params = {}
        if (this.filterSubject) params.subject = this.filterSubject
        if (this.filterLocation) params.location = this.filterLocation
        const response = await axios.get('/api/demand/open', { params })
        if (response.data.code === 200) {
          this.demands = response.data.data
        }
      } catch (error) {
        ElMessage.error('加载失败：' + error.message)
      } finally {
        this.loading = false
      }
    },

    resetFilter() {
      this.filterSubject = ''
      this.filterLocation = ''
      this.loadDemands()
    },

    viewDetail(row) {
      this.currentDemand = row
      this.detailDialogVisible = true
    },

    applyFromDetail() {
      this.detailDialogVisible = false
      this.handleApply(this.currentDemand.id)
    },

    async handleApply(demandId) {
      const token = localStorage.getItem('token')
      try {
        await ElMessageBox.confirm('确认申请该需求？', '提示', {
          confirmButtonText: '确认申请',
          cancelButtonText: '取消',
          type: 'info'
        })
        const response = await axios.post('/api/intention', {
          demandId: demandId,
          message: '我有教学经验，希望接单'
        }, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          ElMessage.success('申请已发送，请等待家长处理')
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('申请失败：' + error.message)
        }
      }
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric', month: '2-digit', day: '2-digit',
        hour: '2-digit', minute: '2-digit'
      })
    }
  }
}
</script>