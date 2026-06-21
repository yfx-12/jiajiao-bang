<template>
  <div style="max-width: 700px; margin: 30px auto; padding: 20px; border: 1px solid #ddd; border-radius: 8px;">
    <h2>👤 我的简历</h2>

    <div v-if="resume">
      <p><strong>真实姓名：</strong>{{ resume.realName || '未填写' }}</p>
      <p><strong>性别：</strong>{{ ['未知', '男', '女'][resume.gender] || '未填写' }}</p>
      <p><strong>出生年份：</strong>{{ resume.birthYear || '未填写' }}</p>
      <p><strong>学历：</strong>{{ resume.education || '未填写' }}</p>
      <p><strong>毕业院校：</strong>{{ resume.school || '未填写' }}</p>
      <p><strong>教学经验：</strong>{{ resume.experience || '未填写' }}</p>
      <p><strong>擅长科目：</strong>{{ resume.subjects || '未填写' }}</p>
      <p><strong>可授课时间：</strong>{{ resume.availableTime || '未填写' }}</p>
      <p><strong>时薪：</strong>{{ resume.hourlyRate ? resume.hourlyRate + ' 元/小时' : '面议' }}</p>
      <p><strong>授课区域：</strong>{{ resume.teachArea || '未填写' }}</p>
      <p><strong>状态：</strong>
        <el-tag v-if="resume.isPublic === 1" type="success">已公开</el-tag>
        <el-tag v-else type="info">已隐藏</el-tag>
      </p>

      <!-- ===== 评价展示 ===== -->
      <el-divider />
      <div style="display: flex; align-items: center; gap: 16px; flex-wrap: wrap;">
        <div style="font-size: 28px; font-weight: bold; color: #F56C6C;">
          {{ ratingInfo.avgRating || 0 }}
        </div>
        <div>
          <el-rate v-model="ratingInfo.displayRating" disabled show-score text-color="#ff9900" :max="5" score-template="{value}分" />
          <div style="color: #999; font-size: 14px;">
            共 {{ ratingInfo.ratingCount || 0 }} 条评价
          </div>
        </div>
      </div>

      <div v-if="ratingInfo.ratings && ratingInfo.ratings.length > 0" style="margin-top: 16px;">
        <h4>📝 历史评价</h4>
        <div v-for="(item, index) in ratingInfo.ratings" :key="index"
             style="padding: 12px 0; border-bottom: 1px solid #f0f0f0;">
          <div style="display: flex; justify-content: space-between; align-items: center;">
            <span style="font-weight: bold;">{{ item.reviewerName || '匿名家长' }}</span>
            <el-rate v-model="item.rating" disabled :max="5" />
          </div>
          <div style="color: #666; margin-top: 4px;">{{ item.comment || '暂无文字评价' }}</div>
          <div style="color: #ccc; font-size: 12px; margin-top: 4px;">
            {{ formatDate(item.completedAt) }}
          </div>
        </div>
      </div>
      <div v-else style="color: #999; margin-top: 16px; text-align: center; padding: 20px; background: #f9f9f9; border-radius: 4px;">
        暂无评价，完成订单后可获得评价
      </div>

      <el-divider />

      <el-button type="primary" @click="$router.push('/edit-resume')">编辑简历</el-button>
      <el-button type="warning" @click="toggleResume" v-if="resume">
        {{ resume.isPublic === 1 ? '下架简历' : '上架简历' }}
      </el-button>
    </div>

    <div v-else style="text-align: center; padding: 40px;">
      <p style="color: #999;">你还没有创建简历</p>
      <el-button type="primary" @click="$router.push('/edit-resume')">创建简历</el-button>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import { ElMessage } from 'element-plus'

export default {
  data() {
    return {
      resume: null,
      ratingInfo: {
        avgRating: 0,
        ratingCount: 0,
        ratings: [],
        displayRating: 0  // 用于 el-rate 显示
      }
    }
  },
  mounted() {
    this.loadResume()
    this.loadRatings()
  },
  methods: {
    async loadResume() {
      const token = localStorage.getItem('token')
      try {
        const response = await axios.get('/api/resume/my', {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          this.resume = response.data.data
        }
      } catch (error) {
        ElMessage.error('加载简历失败：' + error.message)
      }
    },

    async loadRatings() {
      const token = localStorage.getItem('token')
      // 从 localStorage 读取 userId
      const userId = localStorage.getItem('userId')
      if (!userId) {
        console.warn('未找到 userId，请重新登录')
        return
      }
      try {
        const response = await axios.get(`/api/resume/ratings/${userId}`, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          this.ratingInfo = response.data.data
          // 设置显示用的评分（用于 el-rate）
          this.ratingInfo.displayRating = this.ratingInfo.avgRating || 0
        }
      } catch (error) {
        console.error('加载评价失败：' + error.message)
      }
    },

    async toggleResume() {
      if (!this.resume) return
      const token = localStorage.getItem('token')
      try {
        const response = await axios.put(`/api/resume/toggle/${this.resume.id}`, {}, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          ElMessage.success(response.data.message)
          this.resume.isPublic = response.data.isPublic
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('操作失败：' + error.message)
      }
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
  }
}
</script>