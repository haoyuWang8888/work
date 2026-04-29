<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { createAppointment, fetchDepartments, fetchDoctorSchedules, fetchDoctors, getErrorMessage } from '../api'
import type { Department, Doctor, DoctorScheduleBundle, PatientProfile, ScheduleSlot, User } from '../types'

const props = defineProps<{
  currentUser: User | null
  patientProfiles: PatientProfile[]
}>()

const emit = defineEmits<{
  (event: 'booked'): void
}>()

const loading = ref(false)
const bookingId = ref<number | null>(null)
const keyword = ref('')
const departments = ref<Department[]>([])
const doctors = ref<Doctor[]>([])
const selectedDepartmentId = ref<number | null>(null)
const selectedDoctorId = ref<number | null>(null)
const selectedPatientProfileId = ref<number | null>(null)
const scheduleBundle = ref<DoctorScheduleBundle | null>(null)
const errorText = ref('')

watch(
  () => props.patientProfiles,
  (profiles) => {
    if (!selectedPatientProfileId.value && profiles.length) {
      selectedPatientProfileId.value = profiles[0].id
    }
  },
  { immediate: true }
)

onMounted(async () => {
  await reloadDepartmentsAndDoctors()
})

async function reloadDepartmentsAndDoctors() {
  loading.value = true
  errorText.value = ''
  try {
    departments.value = await fetchDepartments(keyword.value)
    await loadDoctors()
  } catch (error) {
    errorText.value = getErrorMessage(error)
  } finally {
    loading.value = false
  }
}

async function loadDoctors() {
  doctors.value = await fetchDoctors({
    departmentId: selectedDepartmentId.value ?? undefined,
    keyword: keyword.value
  })
  if (!doctors.value.length) {
    selectedDoctorId.value = null
    scheduleBundle.value = null
    return
  }
  if (!selectedDoctorId.value || !doctors.value.some((doctor) => doctor.id === selectedDoctorId.value)) {
    selectedDoctorId.value = doctors.value[0].id
  }
  await loadSchedules()
}

async function loadSchedules() {
  if (!selectedDoctorId.value) {
    scheduleBundle.value = null
    return
  }
  scheduleBundle.value = await fetchDoctorSchedules(selectedDoctorId.value)
}

async function handleDepartmentChange(id: number | null) {
  selectedDepartmentId.value = id
  loading.value = true
  try {
    await loadDoctors()
  } catch (error) {
    errorText.value = getErrorMessage(error)
  } finally {
    loading.value = false
  }
}

async function search() {
  await reloadDepartmentsAndDoctors()
}

async function book(slot: ScheduleSlot) {
  if (!props.currentUser) {
    errorText.value = '请先登录后再提交预约'
    return
  }
  if (!selectedPatientProfileId.value) {
    errorText.value = '请先选择就诊人'
    return
  }
  bookingId.value = slot.id
  errorText.value = ''
  try {
    await createAppointment({
      patientProfileId: selectedPatientProfileId.value,
      scheduleSlotId: slot.id
    })
    await loadSchedules()
    emit('booked')
  } catch (error) {
    errorText.value = getErrorMessage(error)
  } finally {
    bookingId.value = null
  }
}
</script>

<template>
  <section class="panel panel-large">
    <div class="panel-head panel-head-split">
      <div>
        <h2>挂号服务台</h2>
        <p>按科室查看医生，选择未来 7 天内的上下午号源完成预约。</p>
      </div>
      <div class="search-bar">
        <input v-model.trim="keyword" placeholder="搜索科室或医生" @keyup.enter="search" />
        <button class="primary" @click="search">搜索</button>
      </div>
    </div>

    <div class="directory-layout">
      <aside class="directory-sidebar">
        <h3>科室</h3>
        <button
          class="sidebar-item"
          :class="{ active: selectedDepartmentId === null }"
          @click="handleDepartmentChange(null)"
        >
          全部科室
        </button>
        <button
          v-for="department in departments"
          :key="department.id"
          class="sidebar-item"
          :class="{ active: selectedDepartmentId === department.id }"
          @click="handleDepartmentChange(department.id)"
        >
          <span>{{ department.name }}</span>
          <small>{{ department.doctorCount }} 位医生</small>
        </button>
      </aside>

      <div class="directory-main">
        <div class="doctor-list">
          <div
            v-for="doctor in doctors"
            :key="doctor.id"
            class="doctor-item"
            :class="{ active: selectedDoctorId === doctor.id }"
            @click="selectedDoctorId = doctor.id; loadSchedules()"
          >
            <div class="doctor-header">
              <strong>{{ doctor.name }}</strong>
              <span>{{ doctor.title }}</span>
            </div>
            <p>{{ doctor.departmentName }}</p>
            <p>{{ doctor.specialty }}</p>
          </div>
        </div>

        <div class="schedule-box">
          <template v-if="scheduleBundle">
            <div class="doctor-summary">
              <h3>{{ scheduleBundle.doctor.name }} · {{ scheduleBundle.doctor.title }}</h3>
              <p>{{ scheduleBundle.doctor.specialty }}</p>
              <p>{{ scheduleBundle.doctor.introduction }}</p>
            </div>

            <div class="booking-toolbar" v-if="props.currentUser?.role === 'PATIENT'">
              <label>
                <span>选择就诊人</span>
                <select v-model="selectedPatientProfileId">
                  <option :value="null" disabled>请选择就诊人</option>
                  <option v-for="profile in props.patientProfiles" :key="profile.id" :value="profile.id">
                    {{ profile.name }} · {{ profile.relationLabel }}
                  </option>
                </select>
              </label>
            </div>

            <table>
              <thead>
                <tr>
                  <th>日期</th>
                  <th>时段</th>
                  <th>号源</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="slot in scheduleBundle.schedules" :key="slot.id">
                  <td>{{ slot.scheduleDate }}</td>
                  <td>{{ slot.timePeriodLabel }}</td>
                  <td>{{ slot.availableCount }} / {{ slot.totalCount }}</td>
                  <td>
                    <span class="status-tag" :class="slot.slotStatus.toLowerCase()">
                      {{ slot.slotStatus === 'AVAILABLE' ? '可预约' : slot.slotStatus === 'FULL' ? '已约满' : '停诊' }}
                    </span>
                  </td>
                  <td>
                    <button
                      class="primary"
                      :disabled="slot.slotStatus !== 'AVAILABLE' || bookingId === slot.id || props.currentUser?.role !== 'PATIENT'"
                      @click="book(slot)"
                    >
                      {{
                        props.currentUser?.role !== 'PATIENT'
                          ? '患者登录后预约'
                          : bookingId === slot.id
                            ? '提交中...'
                            : '预约'
                      }}
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </template>
          <div v-else class="empty-state">请选择医生以查看未来 7 天排班。</div>
        </div>
      </div>
    </div>

    <p v-if="loading" class="hint-text">数据加载中...</p>
    <p v-if="errorText" class="error-text">{{ errorText }}</p>
  </section>
</template>
