import { ElNotification } from 'element-plus'

let currentNotification = null

export function showNotification(options) {
  if (currentNotification) {
    currentNotification.close()
    currentNotification = null
  }

  currentNotification = ElNotification(options)
  return currentNotification
}

export default showNotification
