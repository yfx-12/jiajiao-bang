<template>
  <div style="max-width: 1100px; margin: 30px auto; padding: 20px; background: #fff; border-radius: 8px;">
    <h2>🧑‍🏫 找教师</h2>
    <p style="color: #999; margin-bottom: 20px;">浏览所有教师的公开简历</p>

    <!-- 筛选栏 -->
    <div style="display: flex; gap: 15px; margin-bottom: 20px; flex-wrap: wrap; align-items: center;">
      <el-select v-model="filterSubject" placeholder="全部科目" clearable style="width: 150px;">
        <el-option v-for="item in subjectOptions" :key="item.code" :label="item.name" :value="item.name" />
      </el-select>
      <el-input v-model="filterTeachArea" placeholder="输入授课区域" clearable style="width: 200px;" />
      <el-button type="primary" @click="loadTeachers">搜索</el-button>
      <el-button @click="resetFilter">重置</el-button>
    </div>

    <el-table :data="teachers" border style="width: 100%;" v-loading="loading">
      <el-table-column prop="realName" label="姓名" width="90" />
      <el-table-column prop="subjects" label="擅长科目" width="140" />
      <el-table-column prop="teachArea" label="授课区域" width="120" />
      <el-table-column prop="hourlyRate" label="时薪(元)" width="100">
        <template #default="{ row }">
          {{ row.hourlyRate ? row.hourlyRate + '元/小时' : '面议' }}
        </template>
      </el-table-column>

      <el-table-column label="评分" width="100">
        <template #default="{ row }">
          <span v-if="row.avgRating && row.avgRating > 0" style="color: #F56C6C; font-weight: bold;">
            {{ row.avgRating }}分
          </span>
          <span v-else style="color: #ccc; font-size: 13px;">暂无</span>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" type="info" @click="openResumeDialog(row)">查看简历</el-button>
          <el-button
              v-if="isLoggedIn && role === 1"
              size="small" type="primary"
              @click="openInviteDialog(row.userId)"
          >邀请</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="teachers.length === 0 && !loading" style="text-align: center; padding: 40px; color: #999;">
      暂无匹配的教师
    </div>

    <!-- 查看简历弹窗 -->
    <el-dialog v-model="resumeDialogVisible" title="👤 教师简历" width="600px">
      <div v-if="selectedTeacher" v-loading="dialogLoading">
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 8px 20px;">
          <p><strong>姓名：</strong>{{ selectedTeacher.realName || '未填写' }}</p>
          <p><strong>性别：</strong>{{ ['未知', '男', '女'][selectedTeacher.gender] || '未填写' }}</p>
          <p><strong>学历：</strong>{{ selectedTeacher.education || '未填写' }}</p>
          <p><strong>毕业院校：</strong>{{ selectedTeacher.school || '未填写' }}</p>
          <p><strong>个人优势：</strong>{{ selectedTeacher.experience || '未填写' }}</p>
          <p><strong>擅长科目：</strong>{{ selectedTeacher.subjects || '未填写' }}</p>
          <p><strong>可授课时间：</strong>{{ selectedTeacher.availableTime || '未填写' }}</p>
          <p><strong>时薪：</strong>{{ selectedTeacher.hourlyRate ? selectedTeacher.hourlyRate + '元/小时' : '面议' }}</p>
          <p><strong>授课区域：</strong>{{ selectedTeacher.teachArea || '未填写' }}</p>
        </div>

        <el-divider />
        <div style="display: flex; align-items: center; gap: 16px; flex-wrap: wrap;">
          <div style="font-size: 24px; font-weight: bold; color: #F56C6C;">
            {{ selectedTeacher.avgRating || 0 }}分
          </div>
          <div style="color: #999; font-size: 14px;">
            共 {{ selectedTeacher.ratingCount || 0 }} 条评价
          </div>
        </div>

        <!-- ★★★ 评价列表 ★★★ -->
        <div v-if="selectedTeacher.ratings && selectedTeacher.ratings.length > 0" style="margin-top: 16px;">
          <h4>📝 评价列表</h4>
          <div v-for="(item, index) in selectedTeacher.ratings" :key="index"
               style="padding: 10px 0; border-bottom: 1px solid #f0f0f0;">
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span style="font-weight: bold;">{{ item.reviewerName || '匿名家长' }}</span>
              <el-rate v-model="item.rating" disabled :max="5" />
            </div>
            <!-- ★★★ 显示评价文字 ★★★ -->
            <div style="color: #666; margin-top: 4px;">{{ item.comment || '暂无文字评价' }}</div>
            <div style="color: #ccc; font-size: 12px; margin-top: 4px;">{{ formatDate(item.completed_at) }}</div>
          </div>
        </div>
        <div v-else style="color: #999; text-align: center; padding: 20px;">
          <span v-if="selectedTeacher.ratingCount > 0 && dialogLoading">评价内容加载中...</span>
          <span v-else-if="selectedTeacher.ratingCount > 0 && !dialogLoading">暂无文字评价</span>
          <span v-else>暂无评价</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="resumeDialogVisible = false">关闭</el-button>
        <el-button v-if="isLoggedIn && role === 1" type="primary" @click="inviteFromDialog">
          邀请沟通
        </el-button>
      </template>
    </el-dialog>

    <!-- 邀请教师对话框 -->
    <el-dialog v-model="inviteDialogVisible" title="💌 邀请教师" width="420px">
      <el-form label-width="80px">
        <el-form-item label="科目">
          <el-select v-model="inviteForm.subject" placeholder="请选择科目" style="width: 100%;">
            <el-option v-for="item in subjectOptions" :key="item.code" :label="item.name" :value="item.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="年级">
          <el-select v-model="inviteForm.grade" placeholder="请选择年级" style="width: 100%;">
            <el-option v-for="item in gradeOptions" :key="item.code" :label="item.name" :value="item.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="附言">
          <el-input v-model="inviteForm.message" type="textarea" :rows="3" placeholder="可以简单说明你的需求" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="inviteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitInvite">发送邀请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage } from 'element-plus'

export default {
  data() {
    return {
      teachers: [],
      loading: false,
      dialogLoading: false,
      role: parseInt(localStorage.getItem('role')) || 0,
      resumeDialogVisible: false,
      selectedTeacher: null,
      inviteDialogVisible: false,
      currentTeacherId: null,
      inviteForm: {
        subject: '',
        grade: '',
        message: ''
      },
      subjectOptions: [],
      gradeOptions: [],
      filterSubject: '',
      filterTeachArea: ''
    }
  },
  computed: {
    isLoggedIn() {
      return !!localStorage.getItem('token')
    }
  },
  mounted() {
    this.loadDict()
    this.loadTeachers()
  },
  methods: {
    async loadDict() {
      try {
        const [subjectRes, gradeRes] = await Promise.all([
          axios.get('/api/dict/subjects'),
          axios.get('/api/dict/grades')
        ])
        if (subjectRes.data.code === 200) this.subjectOptions = subjectRes.data.data
        if (gradeRes.data.code === 200) this.gradeOptions = gradeRes.data.data
      } catch (e) {
        console.error('加载字典失败', e)
      }
    },

    async loadTeachers() {
      this.loading = true
      try {
        const params = {}
        if (this.filterSubject) params.subject = this.filterSubject
        if (this.filterTeachArea) params.teachArea = this.filterTeachArea
        const response = await axios.get('/api/resume/all', { params })
        if (response.data.code === 200) {
          this.teachers = response.data.data
        }
      } catch (error) {
        ElMessage.error('加载失败：' + error.message)
      } finally {
        this.loading = false
      }
    },

    resetFilter() {
      this.filterSubject = ''
      this.filterTeachArea = ''
      this.loadTeachers()
    },

    async openResumeDialog(row) {
      // 先检查是否登录
      const token = localStorage.getItem('token')
      if (!token) {
        ElMessage.warning('请先登录查看评价')
        // 显示基本信息，不加载评价
        this.selectedTeacher = { ...row, ratings: [], avgRating: 0, ratingCount: 0 }
        this.resumeDialogVisible = true
        return
      }

      this.dialogLoading = true
      this.selectedTeacher = row
      this.resumeDialogVisible = true

      try {
        const response = await axios.get(`/api/resume/ratings/${row.userId}`, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          const data = response.data.data
          const updatedRow = {
            ...row,
            ratings: data.ratings || [],
            avgRating: data.avgRating || 0,
            ratingCount: data.ratingCount || 0
          }
          // 更新 teachers 数组
          const index = this.teachers.findIndex(t => t.userId === row.userId)
          if (index !== -1) {
            this.teachers.splice(index, 1, updatedRow)
          }
          this.selectedTeacher = updatedRow
        }
      } catch (error) {
        if (error.response && error.response.status === 401) {
          ElMessage.warning('登录已过期，请重新登录')
        } else {
          ElMessage.error('加载评价失败')
        }
        // 即使加载失败，也显示基本信息
        this.selectedTeacher = { ...row, ratings: [], avgRating: 0, ratingCount: 0 }
      } finally {
        this.dialogLoading = false
      }
    },

    openInviteDialog(teacherId) {
      this.currentTeacherId = teacherId
      this.inviteForm.subject = ''
      this.inviteForm.grade = ''
      this.inviteForm.message = ''
      this.inviteDialogVisible = true
    },

    inviteFromDialog() {
      this.resumeDialogVisible = false
      setTimeout(() => {
        this.openInviteDialog(this.selectedTeacher.userId)
      }, 300)
    },

    async submitInvite() {
      if (!this.inviteForm.subject) {
        ElMessage.warning('请选择科目')
        return
      }
      if (!this.inviteForm.grade) {
        ElMessage.warning('请选择年级')
        return
      }

      const token = localStorage.getItem('token')
      try {
        const response = await axios.post('/api/intention', {
          teacherId: this.currentTeacherId,
          subject: this.inviteForm.subject,
          grade: this.inviteForm.grade,
          message: this.inviteForm.message || '想邀请您进行家教辅导',
          demandId: null
        }, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          ElMessage.success('邀请已发送，请等待教师回复')
          this.inviteDialogVisible = false
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('发送失败：' + error.message)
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