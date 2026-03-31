export const KEY = 'upload_records'

export const getRecords = () => {
  try { return JSON.parse(localStorage.getItem(KEY) || '[]') } catch { return [] }
}

export const saveRecords = (list) => {
  localStorage.setItem(KEY, JSON.stringify(list))
}

export const addRecord = (rec) => {
  const list = getRecords()
  list.unshift(rec)
  saveRecords(list)
}

export const removeRecord = (id) => {
  const list = getRecords().filter(r => r.id !== id)
  saveRecords(list)
}
