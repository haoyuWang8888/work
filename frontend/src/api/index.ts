import axios from 'axios'
import { clearAuthToken, http } from './http'
import type {
  AdminScheduleRow,
  Appointment,
  AuthPayload,
  DashboardData,
  Department,
  Doctor,
  DoctorScheduleBundle,
  PatientProfile,
  User
} from '../types'

interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
}

function unwrap<T>(response: { data: ApiResponse<T> }) {
  return response.data.data
}

export function getErrorMessage(error: unknown) {
  if (axios.isAxiosError(error)) {
    return (error.response?.data as { message?: string } | undefined)?.message ?? error.message
  }
  return error instanceof Error ? error.message : '请求失败'
}

export async function register(payload: { accountType: 'PHONE' | 'EMAIL'; account: string; password: string }) {
  return unwrap<AuthPayload>(await http.post('/api/auth/register', payload))
}

export async function login(payload: { account: string; password: string }) {
  return unwrap<AuthPayload>(await http.post('/api/auth/login', payload))
}

export async function fetchCurrentUser() {
  return unwrap<User>(await http.get('/api/me'))
}

export async function fetchPatientProfiles() {
  return unwrap<PatientProfile[]>(await http.get('/api/patient-profiles'))
}

export async function createPatientProfile(payload: { name: string; idCard: string; phone: string; relationLabel: string }) {
  return unwrap<PatientProfile>(await http.post('/api/patient-profiles', payload))
}

export async function updatePatientProfile(id: number, payload: { name: string; idCard: string; phone: string; relationLabel: string }) {
  return unwrap<PatientProfile>(await http.put(`/api/patient-profiles/${id}`, payload))
}

export async function deletePatientProfile(id: number) {
  return unwrap(await http.delete(`/api/patient-profiles/${id}`))
}

export async function fetchDepartments(keyword = '') {
  return unwrap<Department[]>(await http.get('/api/departments', { params: { keyword } }))
}

export async function fetchDoctors(params: { departmentId?: number; keyword?: string }) {
  return unwrap<Doctor[]>(await http.get('/api/doctors', { params }))
}

export async function fetchDoctorSchedules(doctorId: number) {
  return unwrap<DoctorScheduleBundle>(await http.get('/api/schedules', { params: { doctorId } }))
}

export async function createAppointment(payload: { patientProfileId: number; scheduleSlotId: number }) {
  return unwrap<Appointment>(await http.post('/api/appointments', payload))
}

export async function fetchAppointments() {
  return unwrap<Appointment[]>(await http.get('/api/appointments'))
}

export async function cancelAppointment(id: number, reason?: string) {
  return unwrap<Appointment>(await http.post(`/api/appointments/${id}/cancel`, { reason }))
}

export async function fetchDashboard() {
  return unwrap<DashboardData>(await http.get('/api/admin/dashboard'))
}

export async function fetchAdminSchedules() {
  return unwrap<AdminScheduleRow[]>(await http.get('/api/admin/schedules'))
}

export async function updateAdminSchedule(id: number, payload: { totalCount: number; slotStatus: string }) {
  return unwrap<AdminScheduleRow>(await http.put(`/api/admin/schedules/${id}`, payload))
}

export function clearSession() {
  clearAuthToken()
}
