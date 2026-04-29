export type UserRole = 'ADMIN' | 'PATIENT'
export type AccountType = 'PHONE' | 'EMAIL'
export type TimePeriod = 'AM' | 'PM'
export type SlotStatus = 'AVAILABLE' | 'FULL' | 'PAUSED'
export type AppointmentStatus = 'PENDING' | 'CANCELLED' | 'COMPLETED'

export interface User {
  id: number
  account: string
  accountType: AccountType
  role: UserRole
  lastLoginAt: string | null
}

export interface AuthPayload {
  token: string
  user: User
}

export interface PatientProfile {
  id: number
  name: string
  idCard: string
  phone: string
  relationLabel: string
  createdAt: string
}

export interface Department {
  id: number
  name: string
  description: string
  sortOrder: number
  doctorCount: number
}

export interface Doctor {
  id: number
  name: string
  title: string
  specialty: string
  introduction: string
  departmentId: number
  departmentName: string
}

export interface ScheduleSlot {
  id: number
  scheduleDate: string
  timePeriod: TimePeriod
  timePeriodLabel: string
  totalCount: number
  availableCount: number
  slotStatus: SlotStatus
}

export interface DoctorScheduleBundle {
  doctor: Doctor
  schedules: ScheduleSlot[]
}

export interface Appointment {
  id: number
  appointmentNo: string
  status: AppointmentStatus
  statusLabel: string
  visitDate: string
  timePeriod: TimePeriod
  timePeriodLabel: string
  departmentName: string
  doctorName: string
  doctorTitle: string
  patientName: string
  noticeSent: boolean
  canCancel: boolean
  cancelReason?: string | null
  cancelledAt?: string | null
  createdAt: string
}

export interface DashboardMetric {
  departmentName: string
  appointmentCount: number
}

export interface DailyVolume {
  visitDay: string
  appointmentCount: number
}

export interface DashboardData {
  todayPendingAppointments: number
  totalPatients: number
  departmentCount: number
  doctorCount: number
  hotDepartments: DashboardMetric[]
  dailyVolume: DailyVolume[]
}

export interface AdminScheduleRow {
  id: number
  doctorId: number
  doctorName: string
  departmentName: string
  scheduleDate: string
  timePeriod: TimePeriod
  timePeriodLabel: string
  totalCount: number
  availableCount: number
  slotStatus: SlotStatus
}
