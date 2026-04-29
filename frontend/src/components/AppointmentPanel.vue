<script setup lang="ts">
import { ref } from 'vue'
import { cancelAppointment, getErrorMessage } from '../api'
import { formatDateTime } from '../format'
import type { Appointment } from '../types'

const props = defineProps<{
  appointments: Appointment[]
}>()

const emit = defineEmits<{
  (event: 'changed'): void
}>()

const errorText = ref('')
const cancelingId = ref<number | null>(null)

async function cancel(id: number) {
  const reason = window.prompt('请输入取消原因（可选）') ?? undefined
  cancelingId.value = id
  errorText.value = ''
  try {
    await cancelAppointment(id, reason)
    emit('changed')
  } catch (error) {
    errorText.value = getErrorMessage(error)
  } finally {
    cancelingId.value = null
  }
}
</script>

<template>
  <section class="panel">
    <div class="panel-head">
      <div>
        <h2>我的预约</h2>
        <p>可查看待就诊、已取消和已完成的挂号记录。</p>
      </div>
    </div>

    <div v-if="props.appointments.length" class="table-list">
      <table>
        <thead>
          <tr>
            <th>预约号</th>
            <th>科室/医生</th>
            <th>就诊人</th>
            <th>就诊时间</th>
            <th>状态</th>
            <th>通知</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="appointment in props.appointments" :key="appointment.id">
            <td>{{ appointment.appointmentNo }}</td>
            <td>{{ appointment.departmentName }} / {{ appointment.doctorName }}</td>
            <td>{{ appointment.patientName }}</td>
            <td>{{ appointment.visitDate }} {{ appointment.timePeriodLabel }}</td>
            <td>{{ appointment.statusLabel }}</td>
            <td>{{ appointment.noticeSent ? '已发送' : '未发送' }}</td>
            <td class="actions">
              <button
                v-if="appointment.canCancel"
                class="text danger"
                :disabled="cancelingId === appointment.id"
                @click="cancel(appointment.id)"
              >
                {{ cancelingId === appointment.id ? '取消中...' : '取消预约' }}
              </button>
              <span v-else>{{ formatDateTime(appointment.cancelledAt) }}</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-else class="empty-state">当前还没有预约记录。</div>

    <p v-if="errorText" class="error-text">{{ errorText }}</p>
  </section>
</template>
