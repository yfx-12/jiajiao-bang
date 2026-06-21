<template>
  <div style="max-width: 650px; margin: 30px auto; padding: 20px; border: 1px solid #ddd; border-radius: 8px; background: #fff;">
    <h2>{{ resumeId ? '✏️ 编辑简历' : '📝 创建简历' }}</h2>

    <el-form :model="form" label-width="100px">
      <el-form-item label="真实姓名">
        <el-input v-model="form.realName" placeholder="请输入真实姓名" />
      </el-form-item>

      <el-form-item label="性别">
        <el-radio-group v-model="form.gender">
          <el-radio :label="0">未知</el-radio>
          <el-radio :label="1">男</el-radio>
          <el-radio :label="2">女</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="出生年份">
        <el-input v-model="form.birthYear" type="number" placeholder="如：2000" />
      </el-form-item>

      <el-form-item label="学历">
        <el-select v-model="form.education" placeholder="请选择学历" style="width: 100%;">
          <el-option label="大专" value="大专" />
          <el-option label="本科" value="本科" />
          <el-option label="硕士" value="硕士" />
          <el-option label="博士" value="博士" />
        </el-select>
      </el-form-item>

      <el-form-item label="毕业院校">
        <el-input v-model="form.school" placeholder="请输入毕业院校" />
      </el-form-item>

      <el-form-item label="个人优势">
        <el-input v-model="form.experience" type="textarea" :rows="3" placeholder="请描述你的个人优势，如教学风格、特长等" />
      </el-form-item>

      <el-form-item label="擅长科目">
        <el-select v-model="subjectsArray" multiple placeholder="请选择擅长科目" style="width: 100%;">
          <el-option v-for="item in subjectOptions" :key="item.code" :label="item.name" :value="item.name" />
        </el-select>
      </el-form-item>

      <el-form-item label="可授课时间">
        <el-input v-model="form.availableTime" placeholder="如：周六全天、周日上午" />
      </el-form-item>

      <el-form-item label="时薪(元/小时)">
        <el-input v-model="form.hourlyRate" type="number" placeholder="请输入时薪，如 100" />
      </el-form-item>

      <el-form-item label="授课区域">
        <el-select v-model="teachAreaArray" multiple placeholder="请选择授课区域" style="width: 100%;">
          <el-option v-for="area in areaOptions" :key="area" :label="area" :value="area" />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleSubmit">保存简历</el-button>
      </el-form-item>
    </el-form>

    <!-- ===== ★ 新增：审核状态显示 ===== -->
    <div v-if="resumeId && form.auditStatus !== undefined" style="margin-top: 20px; padding: 15px; background: #f5f7fa; border-radius: 4px; border-left: 4px solid #409EFF;">
      <p style="margin: 4px 0;"><strong>审核状态：</strong>
        <el-tag v-if="form.auditStatus === 0" type="warning">⏳ 待审核</el-tag>
        <el-tag v-else-if="form.auditStatus === 1" type="success">✅ 已通过</el-tag>
        <el-tag v-else-if="form.auditStatus === -1" type="danger">❌ 已驳回</el-tag>
        <span v-else style="color: #999;">未知</span>
      </p>
      <p v-if="form.auditStatus === -1 && form.rejectReason" style="margin: 4px 0; color: #F56C6C;">
        <strong>驳回原因：</strong>{{ form.rejectReason }}
      </p>
      <p v-if="form.auditStatus === 0" style="margin: 4px 0; color: #E6A23C; font-size: 13px;">
        💡 简历已提交审核，请等待管理员审核通过后，才能在“找教师”中展示。
      </p>
      <p v-if="form.auditStatus === -1" style="margin: 4px 0; color: #F56C6C; font-size: 13px;">
        💡 简历被驳回，请修改后重新提交，系统将再次进入审核流程。
      </p>
    </div>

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
      resumeId: null,
      form: {
        realName: '',
        gender: 0,
        birthYear: '',
        education: '',
        school: '',
        experience: '',
        subjects: '',
        availableTime: '',
        hourlyRate: '',
        teachArea: '',
        certificate: '',
        auditStatus: 0,    // 新增
        rejectReason: ''   // 新增
      },
      subjectsArray: [],
      teachAreaArray: [],
      subjectOptions: [],
      result: ''
    }
  },
  computed: {
    areaOptions() {
      return ['天河区', '海珠区', '越秀区', '荔湾区', '白云区', '黄埔区', '番禺区', '花都区', '南沙区', '从化区', '增城区']
    }
  },
  mounted() {
    this.loadDict()
    this.loadResume()
  },
  watch: {
    subjectsArray(val) {
      this.form.subjects = val.join(',')
    },
    teachAreaArray(val) {
      this.form.teachArea = val.join(',')
    }
  },
  methods: {
    async loadDict() {
      try {
        const response = await axios.get('/api/dict/subjects')
        if (response.data.code === 200) {
          this.subjectOptions = response.data.data
        }
      } catch (e) {
        console.error('加载科目字典失败', e)
      }
    },

    async loadResume() {
      const token = localStorage.getItem('token')
      if (!token) return
      try {
        const response = await axios.get('/api/resume/my', {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200 && response.data.data) {
          const data = response.data.data
          this.resumeId = data.id
          this.form = { ...data }
          this.subjectsArray = data.subjects ? data.subjects.split(',').filter(s => s.trim()) : []
          this.teachAreaArray = data.teachArea ? data.teachArea.split(',').filter(s => s.trim()) : []
        }
      } catch (error) {
        console.error('加载简历失败', error)
      }
    },

    async handleSubmit() {
      const token = localStorage.getItem('token')
      if (!token) {
        ElMessage.warning('请先登录')
        return
      }
      try {
        const response = await axios.post('/api/resume', this.form, {
          headers: { Authorization: 'Bearer ' + token }
        })
        if (response.data.code === 200) {
          this.result = '✅ ' + response.data.message
          ElMessage.success(response.data.message)
          this.resumeId = response.data.data.id
          // 更新审核状态（后端返回的数据中包含审核状态）
          if (response.data.data.auditStatus !== undefined) {
            this.form.auditStatus = response.data.data.auditStatus
          }
          setTimeout(() => {
            this.$router.push('/my-resume')
          }, 1500)
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('保存失败：' + error.message)
      }
    }
  }
}
</script>