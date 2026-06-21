<template>
  <div style="max-width: 1100px; margin: 30px auto; padding: 20px; background: #fff; border-radius: 8px;">
    <h2>📦 我的订单</h2>
    <p style="color: #999; margin-bottom: 20px;">查看所有已生成的订单</p>

    <el-table :data="orders" border style="width: 100%;" v-loading="loading">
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
      <el-table-column v-if="role === 1" prop="teacherName" label="教师" width="90" />
      <el-table-column v-if="role === 1" prop="teacherPhone" label="教师电话" width="130" />
      <el-table-column v-if="role === 2" prop="parentName" label="家长" width="90" />
      <el-table-column v-if="role === 2" prop="parentPhone" label="家长电话" width="130" />
      <el-table-column prop="confirmedAt" label="确认时间" width="170">
        <template #default="{ row }">
          {{ row.confirmedAt ? formatDate(row.confirmedAt) : '未确认' }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="warning">进行中</el-tag>
          <el-tag v-else-if="row.status === 2" type="success">已完成</el-tag>
          <el-tag v-else type="info">已取消</el-tag>
        </template>
      </el-table-column>

      <!-- 操作列 -->
      <el-table-column label="操作" width="300">
        <template #default="{ row }">
          <el-button size="small" type="info" @click="openDetailDialog(row.id)">查看详情</el-button>

          <template v-if="row.status === 1">
            <el-button size="small" type="success" @click="updateOrderStatus(row.id, 2)">完成</el-button>
            <el-button size="small" type="danger" @click="updateOrderStatus(row.id, 3)">取消</el-button>
          </template>

          <template v-else-if="row.status === 2">
            <el-button
                v-if="!row.isRated"
                size="small" type="primary"
                @click="openRateDialog(row.id)"
            >评价</el-button>
            <span v-else style="color: #999;">已评价</span>
          </template>

          <span v-else style="color: #999;">已结束</span>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="orders.length === 0 && !loading" style="text-align: center; padding: 40px; color: #999;">
      暂无订单
    </div>

    <!-- 评价对话框 -->
    <el-dialog v-model="rateDialogVisible" title="评价教师" width="420px">
      <el-form>
        <el-form-item label="评分">
          <el-rate v-model="rating" :max="5" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="comment" type="textarea" :rows="3" placeholder="请填写你的评价..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRate">提交评价</el-button>
      </template>
    </el-dialog>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="📄 订单详情" width="650px">
      <div v-if="orderDetail" v-loading="detailLoading">
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 6px 20px;">
          <p><strong>订单ID：</strong>{{ orderDetail.order.id }}</p>
          <p><strong>状态：</strong>
            <el-tag v-if="orderDetail.order.status === 1" type="warning">进行中</el-tag>
            <el-tag v-else-if="orderDetail.order.status === 2" type="success">已完成</el-tag>
            <el-tag v-else type="info">已取消</el-tag>
          </p>
          <p><strong>确认时间：</strong>{{ formatDate(orderDetail.order.confirmedAt) }}</p>
          <p><strong>完成时间：</strong>{{ orderDetail.order.completedAt ? formatDate(orderDetail.order.completedAt) : '未完成' }}</p>
        </div>

        <el-divider />

        <h4>📋 需求信息</h4>
        <div v-if="orderDetail.demand" style="display: grid; grid-template-columns: 1fr 1fr; gap: 6px 20px;">
          <p><strong>科目：</strong>{{ orderDetail.demand.subject }}</p>
          <p><strong>年级：</strong>{{ orderDetail.demand.grade }}</p>
          <p><strong>授课方式：</strong>{{ ['线下', '线上', '均可'][orderDetail.demand.teachMode] }}</p>
          <p><strong>期望薪酬：</strong>{{ orderDetail.demand.expectedSalary || '面议' }}</p>
          <p><strong>授课地点：</strong>{{ orderDetail.demand.location || '未指定' }}</p>
          <p><strong>时间要求：</strong>{{ orderDetail.demand.timeRequire || '未指定' }}</p>
        </div>
        <div v-else style="color: #999;">该订单未关联具体需求（家长直接邀请）</div>
        <p v-if="orderDetail.demand && orderDetail.demand.description" style="margin-top: 8px;">
          <strong>需求描述：</strong>{{ orderDetail.demand.description }}
        </p>

        <el-divider />

        <h4>👤 双方信息</h4>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 6px 20px;">
          <div>
            <p><strong>家长：</strong>{{ orderDetail.parent ? orderDetail.parent.username : '未知' }}</p>
            <p><strong>家长电话：</strong>{{ orderDetail.parent ? orderDetail.parent.phone : '未知' }}</p>
          </div>
          <div>
            <p><strong>教师：</strong>{{ orderDetail.teacher ? orderDetail.teacher.username : '未知' }}</p>
            <p><strong>教师电话：</strong>{{ orderDetail.teacher ? orderDetail.teacher.phone : '未知' }}</p>
          </div>
        </div>

        <el-divider />

        <h4>⭐ 评价</h4>
        <div v-if="orderDetail.order.parentComment || orderDetail.order.teacherComment ||
                  orderDetail.order.parent_comment || orderDetail.order.teacher_comment">
          <div v-if="orderDetail.order.parentComment || orderDetail.order.parent_comment" style="margin-bottom: 8px;">
            <p><strong>家长对教师的评价：</strong></p>
            <div style="background: #f5f5f5; padding: 10px; border-radius: 4px;">
              <!-- ★★★ 修复：v-model 改为 :value ★★★ -->
              <el-rate :value="orderDetail.order.parentRating || orderDetail.order.parent_rating" disabled :max="5" />
              <p style="margin-top: 4px;">{{ orderDetail.order.parentComment || orderDetail.order.parent_comment }}</p>
            </div>
          </div>
          <div v-if="orderDetail.order.teacherComment || orderDetail.order.teacher_comment">
            <p><strong>教师对家长的评价：</strong></p>
            <div style="background: #f5f5f5; padding: 10px; border-radius: 4px;">
              <!-- ★★★ 修复：v-model 改为 :value ★★★ -->
              <el-rate :value="orderDetail.order.teacherRating || orderDetail.order.teacher_rating" disabled :max="5" />
              <p style="margin-top: 4px;">{{ orderDetail.order.teacherComment || orderDetail.order.teacher_comment }}</p>
            </div>
          </div>
        </div>
        <div v-else style="color: #999;">暂无评价</div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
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
      orders: [],
      role: parseInt(localStorage.getItem('role')) || 0,
      loading: false,

      rateDialogVisible: false,
      currentOrderId: null,
      rating: 5,
      comment: '',

      detailDialogVisible: false,
      orderDetail: null,
      detailLoading: false
    }
  },
  mounted() {
    this.loadOrders()
  },
  methods: {
    async loadOrders() {
      const token = localStorage.getItem('token')
      if (!token) return
      this.loading = true
      try {
        const response = await axios.get('/api/order/my', {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          this.orders = response.data.data.map(order => {
            let isRated = false
            if (this.role === 1) {
              isRated = order.parent_comment && order.parent_comment.trim() !== ''
            } else if (this.role === 2) {
              isRated = order.teacher_comment && order.teacher_comment.trim() !== ''
            }
            return { ...order, isRated }
          })
        }
      } catch (error) {
        ElMessage.error('加载失败：' + error.message)
      } finally {
        this.loading = false
      }
    },

    async updateOrderStatus(orderId, status) {
      try {
        const label = status === 2 ? '完成' : '取消'
        await ElMessageBox.confirm(`确认${label}该订单？`, '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const token = localStorage.getItem('token')
        const response = await axios.put(`/api/order/${orderId}/status?status=${status}`, {}, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          ElMessage.success('状态更新成功')
          this.loadOrders()
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('操作失败：' + error.message)
        }
      }
    },

    openRateDialog(orderId) {
      this.currentOrderId = orderId
      this.rating = 5
      this.comment = ''
      this.rateDialogVisible = true
    },

    async submitRate() {
      if (!this.comment.trim()) {
        ElMessage.warning('请填写评价内容')
        return
      }
      const token = localStorage.getItem('token')
      try {
        const response = await axios.post(
            `/api/order/${this.currentOrderId}/rate?role=${this.role}&comment=${encodeURIComponent(this.comment)}&rating=${this.rating}`,
            {},
            { headers: { Authorization: 'Bearer ' + token } }
        )
        if (response.data.code === 200) {
          ElMessage.success('评价成功')
          this.rateDialogVisible = false
          setTimeout(() => {
            this.loadOrders()
          }, 500)
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('评价失败：' + error.message)
      }
    },

    async openDetailDialog(orderId) {
      this.detailDialogVisible = true
      this.detailLoading = true
      this.orderDetail = null
      const token = localStorage.getItem('token')
      try {
        const response = await axios.get(`/api/order/${orderId}`, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          this.orderDetail = response.data.data
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('加载订单详情失败：' + error.message)
      } finally {
        this.detailLoading = false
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