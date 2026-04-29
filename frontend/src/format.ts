export function formatDateTime(value?: string | null) {
  if (!value) {
    return '-'
  }
  return value.replace('T', ' ')
}

export function formatDate(value?: string | null) {
  return value ?? '-'
}
