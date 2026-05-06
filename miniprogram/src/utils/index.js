export function formatDate(date, format = 'YYYY-MM-DD') {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  const second = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hour)
    .replace('mm', minute)
    .replace('ss', second)
}

export function formatDuration(seconds) {
  if (seconds < 60) return `${seconds}秒`
  if (seconds < 3600) return `${Math.floor(seconds / 60)}分钟`
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  return `${hours}小时${minutes > 0 ? minutes + '分钟' : ''}`
}

export function debounce(fn, delay = 300) {
  let timer = null
  return function(...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => fn.apply(this, args), delay)
  }
}

export function shuffle(arr) {
  const result = [...arr]
  for (let i = result.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    ;[result[i], result[j]] = [result[j], result[i]]
  }
  return result
}

// 将 meanings JSON 字符串解析为纯文本，如: [{"pos":"n.","meaning":"苹果"}] → "n. 苹果；v. 吃苹果"
export function formatMeanings(meanings) {
  if (!meanings) return ''
  if (typeof meanings === 'string' && !meanings.startsWith('[') && !meanings.startsWith('{')) {
    return meanings
  }
  try {
    const arr = typeof meanings === 'string' ? JSON.parse(meanings) : meanings
    if (Array.isArray(arr)) {
      return arr.map(item => {
        if (typeof item === 'string') return item
        const pos = item.pos || ''
        const meaning = item.meaning || item.text || ''
        return pos ? `${pos} ${meaning}` : meaning
      }).join('；')
    }
    if (typeof arr === 'object' && arr.meaning) {
      return arr.pos ? `${arr.pos} ${arr.meaning}` : arr.meaning
    }
    return String(meanings)
  } catch {
    return String(meanings)
  }
}

// 将 exampleSentences JSON 解析为纯文本，如: [{"en":"I like apples.","cn":"我喜欢苹果。"}]
export function formatExamples(examples) {
  if (!examples) return ''
  if (typeof examples === 'string' && !examples.startsWith('[') && !examples.startsWith('{')) {
    return examples
  }
  try {
    const arr = typeof examples === 'string' ? JSON.parse(examples) : examples
    if (Array.isArray(arr)) {
      return arr.map(item => {
        if (typeof item === 'string') return item
        return item.en + (item.cn ? '\n' + item.cn : '')
      }).join('\n\n')
    }
    return String(examples)
  } catch {
    return String(examples)
  }
}
