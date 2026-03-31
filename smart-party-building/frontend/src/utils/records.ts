export type UploadRecord = {
  id: string
  time: number
  filename: string
  size: number
  status: '成功' | '失败'
  type?: string
  url?: string
  username?: string
  userId?: string
}

const KEY = 'upload_records'

export const getRecords = (): UploadRecord[] => {
  try { return JSON.parse(localStorage.getItem(KEY) || '[]') } catch { return [] }
}

export const saveRecords = (list: UploadRecord[]) => {
  localStorage.setItem(KEY, JSON.stringify(list))
}

export const addRecord = (rec: UploadRecord) => {
  const list = getRecords()
  list.unshift(rec)
  saveRecords(list)
}

export const removeRecord = (id: string) => {
  const list = getRecords().filter(r => r.id !== id)
  saveRecords(list)
}
