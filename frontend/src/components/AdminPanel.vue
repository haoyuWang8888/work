<script setup lang="ts">
import { ref, watch } from 'vue'
import { fetchAdminSchedules, fetchDashboard, getErrorMessage, updateAdminSchedule } from '../api'
import type { AdminScheduleRow, DashboardData, User } from '../types'

const props = defineProps<{
  currentUser: User | null
}>()

const dashboard = ref<DashboardData | null>(null)
const schedules = ref<AdminScheduleRow[]>([])
const loading = ref(false)
const errorText = ref('')
const savingId = ref<number | null>(null)

watch(
  () => props.currentUser?.id,
  async (id) => {
    if (!id || props.currentUser?.role !== 'ADMIN') {
      dashboard.value = null
      schedules.value = []
      return
    }
    await refresh()
  },
  { immediate: true }
)

async function refresh() {
  loading.value = true
  errorText.value = ''
  try {
    const [dashboardData, scheduleRows] = await Promise.all([fetchDashboard(), fetchAdminSchedules()])
    dashboard.value = dashboardData
    schedules.value = scheduleRows.map((row) => ({ ...row }))
  } catch (error) {
    errorText.value = getErrorMessage(error)
  } finally {
    loading.value = false
  }
}

async function save(row: AdminScheduleRow) {
  savingId.value = row.id
  errorText.value = ''
  try {
    const updated = await updateAdminSchedule(row.id, {
      totalCount: row.totalCount,
      slotStatus: row.slotStatus
    })
    const index = schedules.value.findIndex((item) => item.id === row.id)
    if (index >= 0) {
      schedules.value[index] = { ...updated }
    }
    await refresh()
  } catch (error) {
    errorText.value = getErrorMessage(error)
  } finally {
    savingId.value = null
  }
}
</script>

<template>
  <section v-if="props.currentUser?.role === 'ADMIN'" class="panel">
    <div class="panel-head panel-head-split">
      <div>
        <h2>管理后台</h2>
        <p>查看预约统计，并调整医生未来排班的号源和状态。</p>
      </div>
      <button class="primary ghost" @click="refresh">刷新数据</button>
    </div>

    <div v-if="dashboard" class="metric-grid">
      <div class="metric">
        <span>今日待就诊</span>
        <strong>{{ dashboard.todayPendingAppointments }}</strong>
      </div>
      <div class="metric">
        <span>系统账号数</span>
        <strong>{{ dashboard.totalPatients }}</strong>
      </div>
      <div class="metric">
        <span>科室数量</span>
        <strong>{{ dashboard.departmentCount }}</strong>
      </div>
      <div class="metric">
        <span>医生数量</span>
        <strong>{{ dashboard.doctorCount }}</strong>
      </div>
    </div>

    <div v-if="dashboard" class="admin-layout">
      <div>
        <h3>热门科室</h3>
        <div class="rank-list">
          <div v-for="item in dashboard.hotDepartments" :key="item.departmentName" class="rank-item">
            <span>{{ item.departmentName }}</span>
            <strong>{{ item.appointmentCount }}</strong>
          </div>
        </div>
      </div>
      <div>
        <h3>近 7 日预约量</h3>
        <div class="bars">
          <div v-for="item in dashboard.dailyVolume" :key="item.visitDay" class="bar-row">
            <span>{{ item.visitDay }}</span>
            <div class="bar-track">
              <div class="bar-fill" :style="{ width: `${Math.max(item.appointmentCount * 12, 12)}px` }"></div>
            </div>
            <strong>{{ item.appointmentCount }}</strong>
          </div>
        </div>
      </div>
    </div>

    <div class="table-list">
      <table>
        <thead>
          <tr>
            <th>日期</th>
            <th>时段</th>
            <th>科室</th>
            <th>医生</th>
            <th>总号源</th>
            <th>剩余号源</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in schedules" :key="row.id">
            <td>{{ row.scheduleDate }}</td>
            <td>{{ row.timePeriodLabel }}</td>
            <td>{{ row.departmentName }}</td>
            <td>{{ row.doctorName }}</td>
            <td><input v-model.number="row.totalCount" type="number" min="1" class="mini-input" /></td>
            <td>{{ row.availableCount }}</td>
            <td>
              <select v-model="row.slotStatus" class="mini-input">
                <option value="AVAILABLE">AVAILABLE</option>
                <option value="FULL">FULL</option>
                <option value="PAUSED">PAUSED</option>
              </select>
            </td>
            <td>
              <button class="primary" :disabled="savingId === row.id" @click="save(row)">
                {{ savingId === row.id ? '保存中...' : '保存' }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <p v-if="loading" class="hint-text">管理数据加载中...</p>
    <p v-if="errorText" class="error-text">{{ errorText }}</p>
  </section>
</template>
