<template>
  <div style="padding: 20px; max-width: 1200px; margin: 0 auto; background: #f0f2f5; min-height: 100vh;">
    <h2 style="color: #333;">🔧 管理员后台</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 30px;">
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div style="font-size: 28px; font-weight: bold; color: #409EFF;">{{ stats.userCount }}</div>
          <div style="color: #999;">总用户数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div style="font-size: 28px; font-weight: bold; color: #E6A23C;">{{ stats.pendingUserCount }}</div>
          <div style="color: #999;">待审核用户</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div style="font-size: 28px; font-weight: bold; color: #67C23A;">{{ stats.demandCount }}</div>
          <div style="color: #999;">总需求数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div style="font-size: 28px; font-weight: bold; color: #F56C6C;">{{ stats.orderCount }}</div>
          <div style="color: #999;">总订单数</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 标签页 -->
    <el-card shadow="hover">
      <el-tabs v-model="activeTab">
        <!-- ===== 用户管理 ===== -->
        <el-tab-pane label="👤 用户管理" name="users">
          <el-table :data="users" border v-loading="userLoading" style="width: 100%;">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="phone" label="手机号" width="130" />
            <el-table-column prop="email" label="邮箱" width="180" />
            <el-table-column label="角色" width="80">
              <template #default="{ row }">
                {{ ['', '家长', '教师', '管理员'][row.role] }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.status === 1" type="success">正常</el-tag>
                <el-tag v-else-if="row.status === -1" type="warning">待审核</el-tag>
                <el-tag v-else type="danger">已禁用</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280">
              <template #default="{ row }">
                <el-button v-if="row.status === -1" size="small" type="success" @click="approveUser(row.id)">审核通过</el-button>
                <el-button v-if="row.status === 1" size="small" type="danger" @click="banUser(row.id)">禁用</el-button>
                <el-button v-if="row.status === 0" size="small" type="primary" @click="approveUser(row.id)">启用</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- ===== 需求管理 ===== -->
        <el-tab-pane label="📋 需求管理" name="demands">
          <el-table :data="demands" border v-loading="demandLoading" style="width: 100%;">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="subject" label="科目" width="80" />
            <el-table-column prop="grade" label="年级" width="80" />
            <el-table-column prop="location" label="授课地点" width="120" />
            <el-table-column prop="parentId" label="家长ID" width="80" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.status === 1" type="success">开放中</el-tag>
                <el-tag v-else-if="row.status === 2" type="warning">已匹配</el-tag>
                <el-tag v-else type="info">已关闭</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button size="small" type="danger" @click="deleteDemand(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <!-- ===== ★ 新增：简历审核 ===== -->
        <el-tab-pane label="📝 简历审核" name="resumes">
          <el-table :data="pendingResumes" border v-loading="resumeLoading" style="width: 100%;">
            <el-table-column prop="id" label="简历ID" width="80" />
            <el-table-column prop="realName" label="姓名" width="100" />
            <el-table-column prop="education" label="学历" width="80" />
            <el-table-column prop="school" label="毕业院校" width="130" />
            <el-table-column prop="subjects" label="擅长科目" width="130" />
            <el-table-column prop="teachArea" label="授课区域" width="100" />
            <el-table-column prop="createdAt" label="创建时间" width="170" />
            <el-table-column label="操作" width="250">
              <template #default="{ row }">
                <el-button size="small" type="success" @click="auditResume(row.id, 1)">通过</el-button>
                <el-button size="small" type="danger" @click="openRejectDialog(row.id)">驳回</el-button>
                <el-button size="small" type="info" @click="viewResumeDetail(row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="pendingResumes.length === 0 && !resumeLoading" style="text-align: center; padding: 40px; color: #999;">
            暂无待审核简历
          </div>
        </el-tab-pane>
        <!-- ===== ★ 新增：订单管理 ===== -->
        <el-tab-pane label="📦 订单管理" name="orders">
          <div style="margin-bottom: 15px;">
            <el-select v-model="orderFilter" placeholder="全部状态" clearable style="width: 150px;" @change="loadOrders">
              <el-option label="全部" :value="null" />
              <el-option label="进行中" :value="1" />
              <el-option label="已完成" :value="2" />
              <el-option label="已取消" :value="3" />
            </el-select>
          </div>
          <el-table :data="orders" border v-loading="orderLoading" style="width: 100%;">
            <el-table-column prop="id" label="订单ID" width="80" />
            <el-table-column prop="subject" label="科目" width="100">
              <template #default="{ row }">
                {{ row.subject || '未指定' }}
              </template>
            </el-table-column>
            <el-table-column prop="grade" label="年级" width="100">
              <template #default="{ row }">
                {{ row.grade || '未指定' }}
              </template>
            </el-table-column>
            <el-table-column prop="parentName" label="家长" width="100" />
            <el-table-column prop="teacherName" label="教师" width="100" />
            <el-table-column prop="confirmedAt" label="确认时间" width="170" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag v-if="row.status === 1" type="warning">进行中</el-tag>
                <el-tag v-else-if="row.status === 2" type="success">已完成</el-tag>
                <el-tag v-else type="info">已取消</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button size="small" type="info" @click="viewOrderDetail(row.id)">详情</el-button>
                <el-button v-if="row.status === 1" size="small" type="danger" @click="cancelOrder(row.id)">强制取消</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>


      </el-tabs>
    </el-card>

    <!-- 驳回弹窗 -->
    <el-dialog v-model="rejectDialogVisible" title="驳回理由" width="400px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入驳回原因（选填）" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReject">确认驳回</el-button>
      </template>
    </el-dialog>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="orderDetailVisible" title="📄 订单详情" width="600px">
      <div v-if="orderDetailData" v-loading="orderDetailLoading">
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 6px 20px;">
          <p><strong>订单ID：</strong>{{ orderDetailData.id }}</p>
          <p><strong>状态：</strong>
            <el-tag v-if="orderDetailData.status === 1" type="warning">进行中</el-tag>
            <el-tag v-else-if="orderDetailData.status === 2" type="success">已完成</el-tag>
            <el-tag v-else type="info">已取消</el-tag>
          </p>
          <p><strong>确认时间：</strong>{{ orderDetailData.confirmedAt }}</p>
          <p><strong>完成时间：</strong>{{ orderDetailData.completedAt || '未完成' }}</p>
          <p><strong>家长：</strong>{{ orderDetailData.parentName || '未知' }}</p>
          <p><strong>家长电话：</strong>{{ orderDetailData.parentPhone || '未知' }}</p>
          <p><strong>教师：</strong>{{ orderDetailData.teacherName || '未知' }}</p>
          <p><strong>教师电话：</strong>{{ orderDetailData.teacherPhone || '未知' }}</p>
        </div>
        <el-divider />
        <p><strong>科目：</strong>{{ orderDetailData.subject || '未指定' }}</p>
        <p><strong>年级：</strong>{{ orderDetailData.grade || '未指定' }}</p>
      </div>
      <template #footer>
        <el-button @click="orderDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 简历详情弹窗 -->
    <el-dialog v-model="resumeDetailVisible" title="👤 简历详情" width="550px">
      <div v-if="resumeDetailData">
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 6px 20px;">
          <p><strong>姓名：</strong>{{ resumeDetailData.realName || '未填写' }}</p>
          <p><strong>性别：</strong>{{ ['未知', '男', '女'][resumeDetailData.gender] || '未填写' }}</p>
          <p><strong>学历：</strong>{{ resumeDetailData.education || '未填写' }}</p>
          <p><strong>毕业院校：</strong>{{ resumeDetailData.school || '未填写' }}</p>
          <p><strong>教学经验：</strong>{{ resumeDetailData.experience || '未填写' }}</p>
          <p><strong>擅长科目：</strong>{{ resumeDetailData.subjects || '未填写' }}</p>
          <p><strong>可授课时间：</strong>{{ resumeDetailData.availableTime || '未填写' }}</p>
          <p><strong>时薪：</strong>{{ resumeDetailData.hourlyRate ? resumeDetailData.hourlyRate + '元/小时' : '面议' }}</p>
          <p><strong>授课区域：</strong>{{ resumeDetailData.teachArea || '未填写' }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="resumeDetailVisible = false">关闭</el-button>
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
      activeTab: 'users',
      stats: { userCount: 0, pendingUserCount: 0, demandCount: 0, orderCount: 0 },

      // 用户管理
      users: [],
      userLoading: false,

      // 需求管理
      demands: [],
      demandLoading: false,

      // 订单管理
      orders: [],
      orderLoading: false,
      orderFilter: null,
      orderDetailVisible: false,
      orderDetailData: null,
      orderDetailLoading: false,

      // 简历审核
      pendingResumes: [],
      resumeLoading: false,
      rejectDialogVisible: false,
      rejectResumeId: null,
      rejectReason: '',
      resumeDetailVisible: false,
      resumeDetailData: null
    }
  },
  mounted() {
    this.loadStats()
    this.loadUsers()
    this.loadDemands()
    this.loadOrders()
    this.loadPendingResumes()
  },
  methods: {
    // ===== 统计 =====
    async loadStats() {
      const token = localStorage.getItem('token')
      try {
        const res = await axios.get('/api/admin/stats', {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) this.stats = res.data.data
      } catch (e) { console.error(e) }
    },

    // ===== 用户管理 =====
    async loadUsers() {
      const token = localStorage.getItem('token')
      this.userLoading = true
      try {
        const res = await axios.get('/api/admin/users', {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) {
          this.users = res.data.data.sort((a, b) => a.id - b.id)
        }
      } catch (e) { ElMessage.error('加载用户失败') }
      finally { this.userLoading = false }
    },

    async approveUser(id) {
      const token = localStorage.getItem('token')
      try {
        await ElMessageBox.confirm('确认审核通过该用户？', '提示', { type: 'warning' })
        const res = await axios.put(`/api/admin/user/${id}/approve`, {}, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) {
          ElMessage.success('审核通过')
          this.loadUsers()
          this.loadStats()
        }
      } catch (e) { if (e !== 'cancel') ElMessage.error('操作失败') }
    },

    async banUser(id) {
      const token = localStorage.getItem('token')
      try {
        await ElMessageBox.confirm('确认禁用该用户？', '提示', { type: 'warning' })
        const res = await axios.put(`/api/admin/user/${id}/ban`, {}, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) {
          ElMessage.success('已禁用')
          this.loadUsers()
          this.loadStats()
        }
      } catch (e) { if (e !== 'cancel') ElMessage.error('操作失败') }
    },

    // ===== 需求管理 =====
    async loadDemands() {
      const token = localStorage.getItem('token')
      this.demandLoading = true
      try {
        const res = await axios.get('/api/admin/demands', {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) this.demands = res.data.data
      } catch (e) { ElMessage.error('加载需求失败') }
      finally { this.demandLoading = false }
    },

    async deleteDemand(id) {
      const token = localStorage.getItem('token')
      try {
        await ElMessageBox.confirm('确认删除该需求？', '提示', { type: 'warning' })
        const res = await axios.delete(`/api/admin/demand/${id}`, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) {
          ElMessage.success('删除成功')
          this.loadDemands()
          this.loadStats()
        }
      } catch (e) { if (e !== 'cancel') ElMessage.error('操作失败') }
    },

    // ===== ★ 订单管理 =====
    async loadOrders() {
      const token = localStorage.getItem('token')
      this.orderLoading = true
      try {
        const params = this.orderFilter !== null ? { status: this.orderFilter } : {}
        const res = await axios.get('/api/admin/orders', {
          params,
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) this.orders = res.data.data
      } catch (e) { ElMessage.error('加载订单失败') }
      finally { this.orderLoading = false }
    },

    async viewOrderDetail(id) {
      this.orderDetailVisible = true
      this.orderDetailLoading = true
      const token = localStorage.getItem('token')
      try {
        const res = await axios.get(`/api/order/${id}`, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) {
          const data = res.data.data
          // 直接从 order 对象中读取 subject 和 grade
          this.orderDetailData = {
            id: data.order.id,
            status: data.order.status,
            confirmedAt: data.order.confirmedAt,
            completedAt: data.order.completedAt,
            parentName: data.parent?.username || '未知',
            parentPhone: data.parent?.phone || '未知',
            teacherName: data.teacher?.username || '未知',
            teacherPhone: data.teacher?.phone || '未知',
            // ★★★ 关键修复：从 order 对象读取 subject 和 grade ★★★
            subject: data.order.subject || '未指定',
            grade: data.order.grade || '未指定'
          }
        }
      } catch (e) {
        console.error('加载订单详情失败', e)
        ElMessage.error('加载订单详情失败')
      } finally {
        this.orderDetailLoading = false
      }
    },

    async cancelOrder(id) {
      const token = localStorage.getItem('token')
      try {
        await ElMessageBox.confirm('确认强制取消该订单？', '提示', { type: 'warning' })
        const res = await axios.put(`/api/admin/order/${id}/cancel`, {}, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) {
          ElMessage.success('订单已取消')
          this.loadOrders()
          this.loadStats()
        }
      } catch (e) { if (e !== 'cancel') ElMessage.error('操作失败') }
    },

    // ===== ★ 简历审核 =====
    async loadPendingResumes() {
      const token = localStorage.getItem('token')
      this.resumeLoading = true
      try {
        const res = await axios.get('/api/resume/pending', {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) this.pendingResumes = res.data.data || []
      } catch (e) { ElMessage.error('加载待审核简历失败') }
      finally { this.resumeLoading = false }
    },

    async auditResume(id, status) {
      const token = localStorage.getItem('token')
      try {
        const msg = status === 1 ? '确认通过该简历？' : '确认驳回该简历？'
        await ElMessageBox.confirm(msg, '提示', { type: 'warning' })
        const res = await axios.put(`/api/resume/audit/${id}?status=${status}`, {}, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) {
          ElMessage.success(res.data.message)
          this.loadPendingResumes()
          this.loadStats()
        }
      } catch (e) { if (e !== 'cancel') ElMessage.error('操作失败') }
    },

    openRejectDialog(id) {
      this.rejectResumeId = id
      this.rejectReason = ''
      this.rejectDialogVisible = true
    },

    async submitReject() {
      const token = localStorage.getItem('token')
      try {
        const res = await axios.put(`/api/resume/audit/${this.rejectResumeId}?status=-1&reason=${encodeURIComponent(this.rejectReason || '')}`, {}, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (res.data.code === 200) {
          ElMessage.success(res.data.message)
          this.rejectDialogVisible = false
          this.loadPendingResumes()
          this.loadStats()
        }
      } catch (e) { ElMessage.error('操作失败') }
    },

    viewResumeDetail(row) {
      this.resumeDetailData = row
      this.resumeDetailVisible = true
    }
  }
}
</script>