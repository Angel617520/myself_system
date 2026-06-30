<template>
  <div v-if="checkingLogin" class="page">
    <div class="auth-panel">
      <h2>正在检查登录状态...</h2>
    </div>
  </div>

  <div v-else-if="!currentUser" class="page">
    <div class="auth-panel">
      <h1>个人学习任务管理系统</h1>
      <p>请先登录或注册后再使用任务管理功能</p>

      <div class="auth-switch">
        <button class="normal-btn" @click="authMode = 'login'">登录</button>
        <button class="normal-btn" @click="authMode = 'register'">注册</button>
      </div>

      <div v-if="authMode === 'login'" class="form-panel auth-form">
        <input v-model="loginForm.username" placeholder="用户名" />
        <input v-model="loginForm.password" type="password" placeholder="密码" />
        <button class="primary-btn" @click="handleLogin">登录</button>
      </div>

      <div v-else class="form-panel auth-form">
        <input v-model="registerForm.username" placeholder="用户名" />
        <input v-model="registerForm.password" type="password" placeholder="密码" />
        <input v-model="registerForm.nickname" placeholder="昵称" />
        <button class="primary-btn" @click="handleRegister">注册</button>
      </div>
    </div>
  </div>
<!--进入页面-->
  <div v-else class="page">
    <div class="header">
      <div>
        <h1>个人学习任务管理系统</h1>
        <p>管理每天的学习计划、截止时间和完成状态</p>
      </div>

      <div class="header-actions">
        <span class="welcome-text">当前用户：{{ currentUser.nickname }}</span>
        <button class="primary-btn" @click="openCreateForm">新增任务</button>
        <button class="normal-btn" @click="handleLogout">退出登录</button>
      </div>
    </div>
<!--搜索栏-->
    <div class="toolbar">
      <input
        v-model="keyword"
        class="search-input"
        type="text"
        placeholder="搜索标题或描述"
      />

      <select v-model="state" class="status-select">
        <option value="">全部状态</option>
        <option value="0">未完成</option>
        <option value="1">已完成</option>
      </select>

      <select v-model="priority" class="status-select">
        <option value="">全部优先级</option>
        <option value="0">低</option>
        <option value="1">中</option>
        <option value="2">高</option>
      </select>

      <button class="normal-btn" @click="handleSearch">搜索</button>
    </div>
<!--新增任务表单-->
    <div v-if="showCreateForm" class="form-panel">
      <input v-model="createForm.title" placeholder="任务标题" />
      <input v-model="createForm.describtion" placeholder="任务描述" />

      <select v-model.number="createForm.state">
        <option :value="0">未完成</option>
        <option :value="1">已完成</option>
      </select>

      <select v-model.number="createForm.priority">
        <option :value="0">低</option>
        <option :value="1">中</option>
        <option :value="2">高</option>
      </select>

      <input v-model="createForm.deadline" type="datetime-local" />

      <button class="primary-btn" @click="createTask">保存</button>
      <button class="normal-btn" @click="showCreateForm = false">取消</button>
    </div>
<!--修改任务表单-->
    <div v-if="showEditForm" class="form-panel">
      <input v-model="editForm.title" placeholder="任务标题" />
      <input v-model="editForm.describtion" placeholder="任务描述" />

      <select v-model.number="editForm.state">
        <option :value="0">未完成</option>
        <option :value="1">已完成</option>
      </select>

      <select v-model.number="editForm.priority">
        <option :value="0">低</option>
        <option :value="1">中</option>
        <option :value="2">高</option>
      </select>

      <input v-model="editForm.deadline" type="datetime-local" />

      <button class="primary-btn" @click="updateTask">保存修改</button>
      <button class="normal-btn" @click="showEditForm = false">取消</button>
    </div>
<!--任务详情-->
    <div v-if="showDetail && detailTask" class="detail-panel">
      <h2>任务详情</h2>

      <p><strong>标题：</strong>{{ detailTask.title }}</p>
      <p><strong>描述：</strong>{{ detailTask.describtion }}</p>
      <p><strong>状态：</strong>{{ getStateText(detailTask.state) }}</p>
      <p><strong>优先级：</strong>{{ getPriorityText(detailTask.priority) }}</p>
      <p><strong>截止时间：</strong>{{ formatTime(detailTask.deadline) }}</p>
      <p><strong>创建时间：</strong>{{ formatTime(detailTask.createTime) }}</p>
      <p><strong>更新时间：</strong>{{ formatTime(detailTask.updateTime) }}</p>

      <button class="normal-btn" @click="showDetail = false">关闭</button>
    </div>
<!--任务列表-->
    <div class="table-panel">
      <table>
        <thead>
          <tr>
            <th>标题</th>
            <th>描述</th>
            <th>状态</th>
            <th>优先级</th>
            <th>截止时间</th>
            <th>操作</th>
          </tr>
        </thead>

        <tbody>
          <tr v-if="loading">
            <td colspan="6" class="empty-text">加载中...</td>
          </tr>

          <tr v-else-if="taskList.length === 0">
            <td colspan="6" class="empty-text">暂无任务</td>
          </tr>

          <tr v-else v-for="task in taskList" :key="task.id">
            <td>{{ task.title }}</td>
            <td>{{ task.describtion }}</td>
            <td>{{ getStateText(task.state) }}</td>
            <td>{{ getPriorityText(task.priority) }}</td>
            <td>{{ formatTime(task.deadline) }}</td>
            <td class="actions">
              <button @click="openDetail(task)">详情</button>
              <button @click="openEditForm(task)">编辑</button>
              <button v-if="task.state !== 1" @click="markDone(task)">完成</button>
              <span v-else class="done-text">已完成</span>
              <button class="danger" @click="deleteTask(task)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination">
      <button class="normal-btn" @click="prevPage" :disabled="pageNum <= 1">上一页</button>
      <span>共{{ total }}条，第{{ pageNum }}页</span>
      <button class="normal-btn" @click="nextPage" :disabled="pageNum >= totalPage">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  createTaskApi,
  deleteTaskApi,
  getTaskDetail,
  getTaskPage,
  markTaskDone,
  updateTaskApi
} from './api/task'
import {
  getCurrentUserApi,
  loginApi,
  logoutApi,
  registerApi
} from './api/user'

const currentUser = ref(null)
const authMode = ref('login')
const checkingLogin = ref(true)

const loginForm = ref({
  username: '',
  password: ''
})

const registerForm = ref({
  username: '',
  password: '',
  nickname: ''
})

const keyword = ref('')
const priority = ref('')
const state = ref('')
const pageNum = ref(1)
const pageSize = ref(5)
const taskList = ref([])
const total = ref(0)
const loading = ref(false)

const showCreateForm = ref(false)
const showEditForm = ref(false)
const showDetail = ref(false)
const detailTask = ref(null)

const createForm = ref({
  title: '',
  describtion: '',
  state: 0,
  priority: 2,
  deadline: ''
})

const editForm = ref({
  id: null,
  title: '',
  describtion: '',
  state: 0,
  priority: 2,
  deadline: ''
})

const loadTasks = async () => {
  if (!currentUser.value) {
    return
  }

  loading.value = true

  try {
    const res = await getTaskPage({
      keyword: keyword.value,
      state: state.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      priority: priority.value
    })

    taskList.value = res.data.data.list
    total.value = res.data.data.total
  } finally {
    loading.value = false
  }
}

const checkLogin = async () => {
  checkingLogin.value = true

  try {
    const res = await getCurrentUserApi()
    currentUser.value = res.data.data
    await loadTasks()
  } catch (e) {
    currentUser.value = null
  } finally {
    checkingLogin.value = false
  }
}

const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    alert('请输入用户名和密码')
    return
  }

  const res = await loginApi(loginForm.value)
  currentUser.value = res.data.data
  await loadTasks()
}

const handleRegister = async () => {
  if (!registerForm.value.username || !registerForm.value.password || !registerForm.value.nickname) {
    alert('请完整填写注册信息')
    return
  }

  await registerApi(registerForm.value)
  alert('注册成功，请登录')
  authMode.value = 'login'
  registerForm.value = {
    username: '',
    password: '',
    nickname: ''
  }
}

const handleLogout = async () => {
  await logoutApi()
  currentUser.value = null
  taskList.value = []
  total.value = 0
  keyword.value = ''
  state.value = ''
  priority.value = ''
  pageNum.value = 1
  showCreateForm.value = false
  showEditForm.value = false
  showDetail.value = false
  loginForm.value = {
    username: '',
    password: ''
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadTasks()
}

const totalPage = computed(() => {
  return Math.ceil(total.value / pageSize.value) || 1
})

const prevPage = () => {
  if (pageNum.value <= 1) {
    return
  }

  pageNum.value--
  loadTasks()
}

const nextPage = () => {
  if (pageNum.value >= totalPage.value) {
    return
  }

  pageNum.value++
  loadTasks()
}

const openCreateForm = () => {
  showCreateForm.value = true
  createForm.value = {
    title: '',
    describtion: '',
    state: 0,
    priority: 2,
    deadline: ''
  }
}

const createTask = async () => {
  if (!createForm.value.title) {
    alert('请输入任务标题,不能为空')
    return
  }

  await createTaskApi(createForm.value)
  showCreateForm.value = false
  pageNum.value = 1
  loadTasks()
}

const openEditForm = (task) => {
  showEditForm.value = true
  editForm.value = {
    id: task.id,
    title: task.title,
    describtion: task.describtion,
    state: task.state,
    priority: task.priority,
    deadline: task.deadline ? task.deadline.substring(0, 16) : ''
  }
}

const updateTask = async () => {
  if (!editForm.value.title) {
    alert('请输入任务标题,不能为空')
    return
  }

  await updateTaskApi(editForm.value.id, editForm.value)
  showEditForm.value = false
  loadTasks()
}

const openDetail = async (task) => {
  try {
    const res = await getTaskDetail(task.id)
    detailTask.value = res.data.data
    showDetail.value = true
  } catch (e) {
    alert(e.response?.data?.message || '查看详情失败')
  }
}

const deleteTask = async (task) => {
  const ok = window.confirm(`确定删除任务「${task.title}」吗？`)

  if (!ok) {
    return
  }

  await deleteTaskApi(task.id)
  loadTasks()
}

const markDone = async (task) => {
  try {
    await markTaskDone(task.id)
    loadTasks()
  } catch (e) {
    alert(e.response?.data?.message || '标记完成失败')
  }
}

const getStateText = (state) => {
  return state === 1 ? '已完成' : '未完成'
}

const getPriorityText = (priority) => {
  if (priority === 0) {
    return '低'
  }

  if (priority === 1) {
    return '中'
  }

  if (priority === 2) {
    return '高'
  }

  return '-'
}

const formatTime = (time) => {
  if (!time) {
    return '-'
  }

  return time.replace('T', ' ').substring(0, 16)
}

onMounted(() => {
  checkLogin()
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 32px;
  background: #f4f6f8;
  color: #1f2937;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.welcome-text {
  color: #4b5563;
  font-size: 14px;
}

h1 {
  margin: 0;
  font-size: 28px;
}

h2 {
  margin: 0;
}

p {
  margin: 8px 0 0;
  color: #6b7280;
}

.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.search-input,
.status-select {
  height: 40px;
  padding: 0 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  background: white;
}

.search-input {
  width: 260px;
}

.primary-btn,
.normal-btn,
.actions button {
  height: 40px;
  padding: 0 14px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.primary-btn {
  background: #2563eb;
  color: white;
}

.normal-btn,
.actions button {
  background: #e5e7eb;
  color: #111827;
}

.table-panel {
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  overflow: hidden;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  padding: 14px 16px;
  border-bottom: 1px solid #e5e7eb;
  text-align: left;
}

th {
  background: #f9fafb;
  font-weight: 600;
}

.actions {
  display: flex;
  gap: 8px;
}

.actions .danger {
  background: #fee2e2;
  color: #b91c1c;
}

.pagination {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
}

.done-text {
  color: #16a34a;
  font-weight: 600;
}

.form-panel {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 16px;
  margin-bottom: 16px;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

.form-panel input,
.form-panel select {
  height: 40px;
  padding: 0 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
}

.detail-panel {
  padding: 16px;
  margin-bottom: 16px;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

.detail-panel h2 {
  margin: 0 0 12px;
  font-size: 18px;
}

.detail-panel p {
  margin: 8px 0;
}

.empty-text {
  padding: 32px;
  text-align: center;
  color: #6b7280;
}

.auth-panel {
  max-width: 520px;
  margin: 80px auto;
  padding: 24px;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

.auth-switch {
  display: flex;
  gap: 12px;
  margin: 16px 0;
}

.auth-form {
  margin-top: 16px;
}
</style>
