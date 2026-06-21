<template>
  <div style="max-width: 950px; margin: 30px auto; padding: 20px; background: #fff; border-radius: 8px;">
    <h2>📬 我的意向</h2>

    <el-tabs v-model="activeTab" @tab-change="loadData">
      <el-tab-pane label="📥 收到的意向" name="received">
        <el-table :data="receivedList" border style="width: 100%;" v-loading="loading">
          <el-table-column prop="fromName" label="来自" width="100" />
          <el-table-column prop="subject" label="科目" width="100" />
          <el-table-column prop="grade" label="年级" width="100" />
          <el-table-column prop="message" label="附言" min-width="150" />
          <el-table-column prop="sentAt" label="发送时间" width="170" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 1" type="warning">待确认</el-tag>
              <el-tag v-else-if="row.status === 2" type="success">已接受</el-tag>
              <el-tag v-else type="info">已拒绝</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <template v-if="row.status === 1">
                <el-button size="small" type="success" @click="handleAccept(row)">接受</el-button>
                <el-button size="small" type="danger" @click="handleReject(row)">拒绝</el-button>
              </template>
              <span v-else style="color: #999;">已处理</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="📤 发出的意向" name="sent">
        <el-table :data="sentList" border style="width: 100%;" v-loading="loading">
          <el-table-column prop="toName" label="发送给" width="100" />
          <el-table-column prop="subject" label="科目" width="100" />
          <el-table-column prop="grade" label="年级" width="100" />
          <el-table-column prop="message" label="附言" min-width="150" />
          <el-table-column prop="sentAt" label="发送时间" width="170" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 1" type="warning">待确认</el-tag>
              <el-tag v-else-if="row.status === 2" type="success">已接受</el-tag>
              <el-tag v-else type="info">已拒绝</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <span v-if="row.status === 1" style="color: #999;">等待对方处理</span>
              <span v-else style="color: #999;">已处理</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <div v-if="receivedList.length === 0 && sentList.length === 0 && !loading" style="text-align: center; padding: 40px; color: #999;">
      暂无任何意向记录
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  data() {
    return {
      activeTab: 'received',
      receivedList: [],
      sentList: [],
      role: parseInt(localStorage.getItem('role')) || 0,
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
        const [receivedRes, sentRes] = await Promise.all([
          axios.get('/api/intention/received', {
            headers: { Authorization: 'Bearer ' + token }
          }),
          axios.get('/api/intention/sent', {
            headers: { Authorization: 'Bearer ' + token }
          })
        ])

        if (receivedRes.data.code === 200) {
          this.receivedList = receivedRes.data.data || []
          await this.enrichList(this.receivedList, 'received')
        }
        if (sentRes.data.code === 200) {
          this.sentList = sentRes.data.data || []
          await this.enrichList(this.sentList, 'sent')
        }
      } catch (error) {
        console.error('加载失败:', error)
        ElMessage.error('加载失败：' + (error.response?.data?.message || error.message))
      } finally {
        this.loading = false
      }
    },

    async enrichList(list, type) {
      const token = localStorage.getItem('token')
      for (let item of list) {
        try {
          // ★★★ 关键：直接使用后端返回的 subject 和 grade，不做任何覆盖 ★★★
          // 如果后端返回了值，直接使用；如果为空，从 demand 表获取
          if (!item.subject || item.subject === '未指定') {
            if (item.demandId) {
              const demandRes = await axios.get(`/api/demand/${item.demandId}`, {
                headers: { Authorization: 'Bearer ' + token }
              })
              if (demandRes.data.code === 200) {
                item.subject = demandRes.data.data.subject || '未指定'
                item.grade = demandRes.data.data.grade || '未指定'
              } else {
                item.subject = '未指定'
                item.grade = '未指定'
              }
            } else {
              item.subject = '未指定'
              item.grade = '未指定'
            }
          }

          // ===== 来自/发送给 逻辑 =====
          if (type === 'received') {
            if (item.initiatorRole === 'teacher') {
              const teacherRes = await axios.get(`/api/user/${item.teacherId}`, {
                headers: { Authorization: 'Bearer ' + token }
              })
              if (teacherRes.data.code === 200) {
                item.fromName = teacherRes.data.data.username || '教师'
              } else {
                item.fromName = '教师'
              }
            } else if (item.initiatorRole === 'parent') {
              let parentId = item.parentId
              if (!parentId && item.demandId) {
                const demandRes = await axios.get(`/api/demand/${item.demandId}`, {
                  headers: { Authorization: 'Bearer ' + token }
                })
                if (demandRes.data.code === 200) {
                  parentId = demandRes.data.data.parentId
                }
              }
              if (parentId) {
                const parentRes = await axios.get(`/api/user/${parentId}`, {
                  headers: { Authorization: 'Bearer ' + token }
                })
                if (parentRes.data.code === 200) {
                  item.fromName = parentRes.data.data.username || '家长'
                } else {
                  item.fromName = '家长'
                }
              } else {
                item.fromName = '家长'
              }
            } else {
              item.fromName = '对方'
            }
          } else if (type === 'sent') {
            if (item.initiatorRole === 'teacher') {
              let parentId = item.parentId
              if (!parentId && item.demandId) {
                const demandRes = await axios.get(`/api/demand/${item.demandId}`, {
                  headers: { Authorization: 'Bearer ' + token }
                })
                if (demandRes.data.code === 200) {
                  parentId = demandRes.data.data.parentId
                }
              }
              if (parentId) {
                const parentRes = await axios.get(`/api/user/${parentId}`, {
                  headers: { Authorization: 'Bearer ' + token }
                })
                if (parentRes.data.code === 200) {
                  item.toName = parentRes.data.data.username || '家长'
                } else {
                  item.toName = '家长'
                }
              } else {
                item.toName = '家长'
              }
            } else if (item.initiatorRole === 'parent') {
              const teacherRes = await axios.get(`/api/user/${item.teacherId}`, {
                headers: { Authorization: 'Bearer ' + token }
              })
              if (teacherRes.data.code === 200) {
                item.toName = teacherRes.data.data.username || '教师'
              } else {
                item.toName = '教师'
              }
            } else {
              item.toName = '对方'
            }
          }

          if (type === 'received' && !item.fromName) item.fromName = '对方'
          if (type === 'sent' && !item.toName) item.toName = '对方'
          if (!item.subject) item.subject = '未指定'
          if (!item.grade) item.grade = '未指定'

        } catch (e) {
          console.error('补充信息失败:', e)
          if (!item.subject) item.subject = '未指定'
          if (!item.grade) item.grade = '未指定'
          if (type === 'received' && !item.fromName) item.fromName = '对方'
          if (type === 'sent' && !item.toName) item.toName = '对方'
        }
      }
    },

    async handleAccept(row) {
      try {
        await ElMessageBox.confirm('确认接受该意向？', '提示', {
          confirmButtonText: '确认接受',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const token = localStorage.getItem('token')
        const response = await axios.put(`/api/intention/${row.id}?action=accept`, {}, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          // ★★★ 使用 ElMessageBox.alert 显示详细提示 ★★★
          await ElMessageBox.alert(
              '✅ 订单已生成！\n\n' +
              '请前往「我的订单」查看对方的联系方式，\n' +
              '自行与对方沟通，确认上课时间、地点等细节，\n' +
              '最终达成正式合作。',
              '🎉 接受成功',
              {
                confirmButtonText: '好的，我知道了',
                type: 'success'
              }
          )
          this.loadData()
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('操作失败：' + error.message)
        }
      }
    },

    async handleReject(row) {
      try {
        await ElMessageBox.confirm('确认拒绝该意向？', '提示', {
          confirmButtonText: '确认拒绝',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const token = localStorage.getItem('token')
        const response = await axios.put(`/api/intention/${row.id}?action=reject`, {}, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          ElMessage.success('已拒绝')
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