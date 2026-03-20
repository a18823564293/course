import axios from 'axios'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 10000,
  headers: {
    Accept: 'application/json;charset=UTF-8'
  }
})

const utf8Decoder = new TextDecoder('utf-8')
const mojiPattern = /[\u00C0-\u00FF]/
const cjkPattern = /[\u3400-\u9FFF]/

function latin1ToUtf8(text) {
  if (typeof text !== 'string' || !text) return text
  const bytes = new Uint8Array([...text].map((char) => char.charCodeAt(0) & 0xff))
  try {
    return utf8Decoder.decode(bytes)
  } catch {
    return text
  }
}

function scoreText(text) {
  if (typeof text !== 'string' || !text) return 0
  const cjk = (text.match(cjkPattern) || []).length
  const replaceChar = (text.match(/�/g) || []).length
  const moji = (text.match(mojiPattern) || []).length
  return cjk * 3 - replaceChar * 4 - moji
}

function decodeMojibake(text) {
  if (typeof text !== 'string' || !text) return text

  const candidates = [text]

  if (mojiPattern.test(text)) {
    const once = latin1ToUtf8(text)
    candidates.push(once)
    if (once !== text && mojiPattern.test(once)) {
      candidates.push(latin1ToUtf8(once))
    }
  }

  if (/%[0-9A-Fa-f]{2}/.test(text)) {
    try {
      candidates.push(decodeURIComponent(text))
    } catch {
      // ignore malformed encoded URI
    }
  }

  let best = text
  let bestScore = scoreText(text)
  for (const item of candidates) {
    if (!item || typeof item !== 'string') continue
    const currentScore = scoreText(item)
    if (currentScore > bestScore) {
      best = item
      bestScore = currentScore
    }
  }
  return best
}

function normalizePayload(value) {
  if (typeof value === 'string') return decodeMojibake(value)
  if (Array.isArray(value)) return value.map((item) => normalizePayload(item))
  if (value && typeof value === 'object') {
    return Object.keys(value).reduce((acc, key) => {
      acc[key] = normalizePayload(value[key])
      return acc
    }, {})
  }
  return value
}

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('course_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  if (!(config.data instanceof FormData) && !config.headers['Content-Type']) {
    config.headers['Content-Type'] = 'application/json;charset=UTF-8'
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const payload = normalizePayload(response.data)
    if (payload.code !== 0) {
      return Promise.reject(new Error(payload.msg || '请求失败'))
    }
    return payload.data
  },
  (error) => {
    const raw = error.response?.data?.msg || error.message || '网络异常'
    const msg = decodeMojibake(String(raw))
    return Promise.reject(new Error(msg))
  }
)

export default http
