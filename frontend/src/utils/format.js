export function formatMoney(value) {
  const num = Number(value || 0)
  return Number.isNaN(num) ? '0.00' : num.toFixed(2)
}

export function formatDuration(seconds) {
  const value = Number(seconds || 0)
  if (!value || value <= 0) return '00:00'
  const hour = Math.floor(value / 3600)
  const minute = Math.floor((value % 3600) / 60)
  const second = Math.floor(value % 60)
  if (hour > 0) {
    return `${String(hour).padStart(2, '0')}:${String(minute).padStart(2, '0')}:${String(second).padStart(2, '0')}`
  }
  return `${String(minute).padStart(2, '0')}:${String(second).padStart(2, '0')}`
}

export function toPercent(value) {
  const num = Number(value || 0)
  if (Number.isNaN(num)) return 0
  if (num < 0) return 0
  if (num > 100) return 100
  return Number(num.toFixed(2))
}

export function parseDateValue(value) {
  if (!value) return 0
  const timestamp = new Date(value).getTime()
  return Number.isNaN(timestamp) ? 0 : timestamp
}

export function firstRecords(payload) {
  if (Array.isArray(payload)) return payload
  if (payload?.records && Array.isArray(payload.records)) return payload.records
  return []
}
