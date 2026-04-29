<script setup lang="ts">
import { reactive, ref } from 'vue'
import { createPatientProfile, deletePatientProfile, getErrorMessage, updatePatientProfile } from '../api'
import type { PatientProfile } from '../types'

const props = defineProps<{
  profiles: PatientProfile[]
}>()

const emit = defineEmits<{
  (event: 'changed'): void
}>()

const busy = ref(false)
const editingId = ref<number | null>(null)
const errorText = ref('')
const form = reactive({
  name: '',
  idCard: '',
  phone: '',
  relationLabel: '本人'
})

function resetForm() {
  editingId.value = null
  form.name = ''
  form.idCard = ''
  form.phone = ''
  form.relationLabel = '本人'
  errorText.value = ''
}

function edit(profile: PatientProfile) {
  editingId.value = profile.id
  form.name = profile.name
  form.idCard = profile.idCard
  form.phone = profile.phone
  form.relationLabel = profile.relationLabel
}

async function submit() {
  busy.value = true
  errorText.value = ''
  try {
    if (editingId.value) {
      await updatePatientProfile(editingId.value, form)
    } else {
      await createPatientProfile(form)
    }
    resetForm()
    emit('changed')
  } catch (error) {
    errorText.value = getErrorMessage(error)
  } finally {
    busy.value = false
  }
}

async function remove(id: number) {
  if (!window.confirm('删除后无法恢复，确认删除该就诊人吗？')) {
    return
  }
  try {
    await deletePatientProfile(id)
    emit('changed')
  } catch (error) {
    errorText.value = getErrorMessage(error)
  }
}
</script>

<template>
  <section class="panel">
    <div class="panel-head">
      <div>
        <h2>就诊人管理</h2>
        <p>一个账号可维护多个就诊人，用于不同家庭成员预约。</p>
      </div>
    </div>

    <div class="table-list" v-if="props.profiles.length">
      <table>
        <thead>
          <tr>
            <th>姓名</th>
            <th>关系</th>
            <th>手机号</th>
            <th>身份证号</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="profile in props.profiles" :key="profile.id">
            <td>{{ profile.name }}</td>
            <td>{{ profile.relationLabel }}</td>
            <td>{{ profile.phone }}</td>
            <td>{{ profile.idCard }}</td>
            <td class="actions">
              <button class="text" @click="edit(profile)">编辑</button>
              <button class="text danger" @click="remove(profile.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-else class="empty-state">还没有就诊人，请先新增一个。</div>

    <form class="form-grid form-spacer" @submit.prevent="submit">
      <label>
        <span>姓名</span>
        <input v-model.trim="form.name" placeholder="请输入姓名" />
      </label>
      <label>
        <span>关系</span>
        <select v-model="form.relationLabel">
          <option value="本人">本人</option>
          <option value="子女">子女</option>
          <option value="父母">父母</option>
          <option value="配偶">配偶</option>
        </select>
      </label>
      <label>
        <span>手机号</span>
        <input v-model.trim="form.phone" placeholder="11 位手机号" />
      </label>
      <label>
        <span>身份证号</span>
        <input v-model.trim="form.idCard" placeholder="请输入身份证号" />
      </label>
      <div class="form-actions">
        <button class="primary" :disabled="busy">{{ busy ? '提交中...' : editingId ? '保存修改' : '新增就诊人' }}</button>
        <button v-if="editingId" class="primary ghost" type="button" @click="resetForm">取消编辑</button>
      </div>
      <p v-if="errorText" class="error-text">{{ errorText }}</p>
    </form>
  </section>
</template>
