<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import AdminPanel from './components/AdminPanel.vue'
import AppointmentPanel from './components/AppointmentPanel.vue'
import AuthCard from './components/AuthCard.vue'
import DirectoryPanel from './components/DirectoryPanel.vue'
import PatientProfilesPanel from './components/PatientProfilesPanel.vue'
import { clearSession, fetchAppointments, fetchCurrentUser, fetchPatientProfiles, getErrorMessage } from './api'
import { getAuthToken } from './api/http'
import type { Appointment, PatientProfile, User } from './types'

const currentUser = ref<User | null>(null)
const patientProfiles = ref<PatientProfile[]>([])
const appointments = ref<Appointment[]>([])
const booting = ref(true)
const bootError = ref('')

const isPatient = computed(() => currentUser.value?.role === 'PATIENT')

onMounted(async () => {
  if (!getAuthToken()) {
    booting.value = false
    return
  }
  try {
    currentUser.value = await fetchCurrentUser()
    if (isPatient.value) {
      await refreshPatientData()
    }
  } catch (error) {
    clearSession()
    currentUser.value = null
    bootError.value = getErrorMessage(error)
  } finally {
    booting.value = false
  }
})

async function refreshPatientData() {
  if (!isPatient.value) {
    patientProfiles.value = []
    appointments.value = []
    return
  }
  const [profileList, appointmentList] = await Promise.all([fetchPatientProfiles(), fetchAppointments()])
  patientProfiles.value = profileList
  appointments.value = appointmentList
}

async function handleAuthenticated(user: User) {
  currentUser.value = user
  bootError.value = ''
  if (user.role === 'PATIENT') {
    await refreshPatientData()
  } else {
    patientProfiles.value = []
    appointments.value = []
  }
}

function handleLogout() {
  clearSession()
  currentUser.value = null
  patientProfiles.value = []
  appointments.value = []
}
</script>

<template>
  <div class="app-shell">
    <header class="hero-strip">
      <div>
        <h1>简易在线挂号系统</h1>
        <p>Spring Boot + Vue 3 + TypeScript + MySQL 的完整挂号业务演示。</p>
      </div>
      <div class="status-badge">
        <span>业务规则</span>
        <strong>同科室同日单次预约 / 30 分钟内可取消 / 号源并发扣减</strong>
      </div>
    </header>

    <main class="workspace">
      <DirectoryPanel :current-user="currentUser" :patient-profiles="patientProfiles" @booked="refreshPatientData" />

      <div class="right-column">
        <AuthCard :current-user="currentUser" @authenticated="handleAuthenticated" @logout="handleLogout" />

        <section v-if="booting" class="panel">
          <div class="empty-state">登录状态校验中...</div>
        </section>

        <section v-if="bootError" class="panel">
          <div class="error-text">{{ bootError }}</div>
        </section>

        <PatientProfilesPanel v-if="isPatient" :profiles="patientProfiles" @changed="refreshPatientData" />
        <AppointmentPanel v-if="isPatient" :appointments="appointments" @changed="refreshPatientData" />
        <AdminPanel :current-user="currentUser" />
      </div>
    </main>
  </div>
</template>

<style>
:root {
  color-scheme: light;
  font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
  background: #eef3f7;
  color: #102338;
  line-height: 1.5;
  font-weight: 400;
}

* {
  box-sizing: border-box;
}

body {
  margin: 0;
  background:
    radial-gradient(circle at top left, rgba(79, 151, 214, 0.18), transparent 28%),
    linear-gradient(180deg, #f7fbff 0%, #edf3f8 40%, #eef3f7 100%);
}

button,
input,
select {
  font: inherit;
}

button {
  cursor: pointer;
  border: none;
}

input,
select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #c7d5e3;
  border-radius: 10px;
  background: #fff;
  color: #102338;
}

table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

th,
td {
  padding: 12px 10px;
  border-bottom: 1px solid #e4ebf2;
  text-align: left;
  vertical-align: top;
}

thead th {
  color: #5a6e84;
  font-weight: 600;
}

.app-shell {
  min-height: 100vh;
  padding: 24px;
}

.hero-strip {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  align-items: end;
  padding: 28px 32px;
  border-radius: 22px;
  background: linear-gradient(135deg, #123b60 0%, #2f6b96 52%, #67a5b4 100%);
  color: #f6fbff;
  box-shadow: 0 22px 44px rgba(19, 57, 92, 0.18);
}

.hero-strip h1,
.panel h2,
.panel h3 {
  margin: 0;
}

.hero-strip p,
.panel p {
  margin: 8px 0 0;
}

.status-badge {
  padding: 14px 18px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.16);
  min-width: 280px;
}

.status-badge span {
  display: block;
  font-size: 12px;
  opacity: 0.9;
}

.workspace {
  display: grid;
  grid-template-columns: minmax(0, 1.45fr) minmax(360px, 0.9fr);
  gap: 20px;
  margin-top: 20px;
}

.right-column {
  display: grid;
  gap: 20px;
  align-content: start;
}

.panel {
  padding: 22px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.96);
  border: 1px solid rgba(196, 212, 226, 0.9);
  box-shadow: 0 12px 28px rgba(40, 68, 97, 0.08);
}

.panel-large {
  min-height: 760px;
}

.panel-head {
  margin-bottom: 18px;
}

.panel-head-split {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  align-items: flex-start;
}

.search-bar {
  display: flex;
  gap: 10px;
  width: min(360px, 100%);
}

.search-bar input {
  min-width: 0;
}

.directory-layout {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  gap: 18px;
}

.directory-sidebar h3 {
  margin-bottom: 12px;
}

.sidebar-item {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 14px;
  margin-bottom: 10px;
  border-radius: 12px;
  background: #f4f8fb;
  color: #27455f;
}

.sidebar-item.active,
.doctor-item.active {
  background: #d7ebfa;
  color: #123b60;
}

.directory-main {
  display: grid;
  grid-template-columns: minmax(240px, 300px) minmax(0, 1fr);
  gap: 18px;
}

.doctor-list {
  display: grid;
  gap: 12px;
  align-content: start;
}

.doctor-item {
  padding: 14px;
  border-radius: 14px;
  background: #f7fbfe;
  border: 1px solid #d8e5f0;
  cursor: pointer;
}

.doctor-header {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.doctor-item p {
  margin-top: 6px;
  font-size: 14px;
  color: #4c6378;
}

.schedule-box {
  min-width: 0;
}

.doctor-summary {
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4ebf2;
}

.booking-toolbar {
  margin-bottom: 16px;
}

.booking-toolbar label span,
.form-grid label span {
  display: block;
  margin-bottom: 8px;
  font-size: 13px;
  color: #57708a;
}

.status-tag {
  display: inline-flex;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.status-tag.available {
  background: #daf5e6;
  color: #14733c;
}

.status-tag.full {
  background: #fde5d9;
  color: #b85718;
}

.status-tag.paused {
  background: #e7ebef;
  color: #556777;
}

.primary {
  padding: 10px 14px;
  border-radius: 10px;
  background: #1461a6;
  color: #fff;
}

.primary:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.primary.ghost {
  background: #eef5fb;
  color: #12416a;
}

.text {
  background: transparent;
  color: #1769b2;
  padding: 0;
}

.text.danger {
  color: #b54d25;
}

.form-grid {
  display: grid;
  gap: 14px;
}

.form-spacer {
  margin-top: 18px;
}

.form-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.empty-state,
.hint-text {
  padding: 16px 0;
  color: #64798f;
}

.error-text {
  margin-top: 12px;
  color: #be4b21;
  white-space: pre-wrap;
}

.tips {
  margin-top: 14px;
  color: #60748a;
  font-size: 13px;
}

.current-user {
  display: grid;
  gap: 12px;
}

.kv {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #edf2f7;
}

.switcher {
  display: inline-flex;
  padding: 4px;
  margin-bottom: 16px;
  border-radius: 12px;
  background: #eef5fb;
}

.switcher button {
  padding: 8px 16px;
  border-radius: 10px;
  background: transparent;
  color: #49657e;
}

.switcher button.active {
  background: #fff;
  color: #123b60;
  box-shadow: 0 4px 10px rgba(39, 66, 91, 0.08);
}

.actions {
  white-space: nowrap;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.metric {
  padding: 16px;
  border-radius: 14px;
  background: #f3f8fb;
}

.metric span {
  display: block;
  color: #66809a;
  font-size: 13px;
}

.metric strong {
  display: block;
  margin-top: 6px;
  font-size: 28px;
}

.admin-layout {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 18px;
}

.rank-list,
.bars {
  display: grid;
  gap: 10px;
  margin-top: 12px;
}

.rank-item,
.bar-row {
  display: grid;
  grid-template-columns: 120px minmax(0, 1fr) 48px;
  gap: 10px;
  align-items: center;
}

.bar-track {
  height: 10px;
  border-radius: 999px;
  background: #e5edf4;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #1d7eb8, #69b7be);
}

.mini-input {
  min-width: 90px;
  padding: 8px 10px;
}

@media (max-width: 1200px) {
  .workspace,
  .directory-layout,
  .directory-main,
  .admin-layout {
    grid-template-columns: 1fr;
  }

  .metric-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .app-shell {
    padding: 14px;
  }

  .hero-strip,
  .panel-head-split,
  .search-bar,
  .rank-item,
  .bar-row {
    grid-template-columns: 1fr;
    display: grid;
  }

  .metric-grid {
    grid-template-columns: 1fr;
  }

  .hero-strip {
    align-items: start;
  }

  .panel {
    padding: 18px;
  }

  table {
    display: block;
    overflow-x: auto;
  }
}
</style>
