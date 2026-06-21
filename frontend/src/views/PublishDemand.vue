<template>
  <div style="max-width: 600px; margin: 30px auto; padding: 20px; border: 1px solid #ddd; border-radius: 8px;">
    <h2>📝 发布家教需求</h2>
    <el-form :model="form" label-width="100px">

      <!-- 科目：下拉选择 -->
      <el-form-item label="科目">
        <el-select v-model="form.subject" placeholder="请选择科目" style="width: 100%;">
          <el-option v-for="item in subjects" :key="item.code" :label="item.name" :value="item.name" />
        </el-select>
      </el-form-item>

      <!-- 年级：下拉选择 -->
      <el-form-item label="年级">
        <el-select v-model="form.grade" placeholder="请选择年级" style="width: 100%;">
          <el-option v-for="item in grades" :key="item.code" :label="item.name" :value="item.name" />
        </el-select>
      </el-form-item>

      <el-form-item label="授课方式">
        <el-radio-group v-model="form.teachMode">
          <el-radio :label="0">线下</el-radio>
          <el-radio :label="1">线上</el-radio>
          <el-radio :label="2">均可</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="期望薪酬">
        <el-input v-model="form.expectedSalary" placeholder="如：100-200元/小时" />
      </el-form-item>

      <el-form-item label="授课地点">
        <el-input v-model="form.location" placeholder="如：天河区华景新城" />
      </el-form-item>

      <el-form-item label="时间要求">
        <el-input v-model="form.timeRequire" placeholder="如：每周六下午2-4点" />
      </el-form-item>

      <el-form-item label="详细描述">
        <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请详细描述你的需求" />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleSubmit">发布需求</el-button>
      </el-form-item>
    </el-form>

    <div v-if="result" style="margin-top: 15px; background: #f5f5f5; padding: 10px; border-radius: 4px;">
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
        subject: '',
        grade: '',
        teachMode: 0,
        expectedSalary: '',
        location: '',
        timeRequire: '',
        description: ''
      },
      subjects: [],
      grades: [],
      result: ''
    }
  },
  mounted() {
    this.loadDict()
  },
  methods: {
    async loadDict() {
      try {
        const [subjectRes, gradeRes] = await Promise.all([
          axios.get('/api/dict/subjects'),
          axios.get('/api/dict/grades')
        ])
        if (subjectRes.data.code === 200) this.subjects = subjectRes.data.data
        if (gradeRes.data.code === 200) this.grades = gradeRes.data.data
      } catch (e) {
        console.error('加载字典数据失败', e)
      }
    },

    async handleSubmit() {
      const token = localStorage.getItem('token')
      if (!token) {
        ElMessage.warning('请先登录')
        return
      }
      try {
        const response = await axios.post('/api/demand', this.form, {
          headers: { Authorization: 'Bearer ' + token }
        })
        const data = response.data
        if (data.code === 200) {
          this.result = '✅ 发布成功！需求ID: ' + data.data.id
          ElMessage.success('发布成功！')
          this.form = {
            subject: '',
            grade: '',
            teachMode: 0,
            expectedSalary: '',
            location: '',
            timeRequire: '',
            description: ''
          }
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