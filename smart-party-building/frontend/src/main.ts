import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

const app = createApp(App)
app.use(router).use(ElementPlus)
try {
  const bc = new BroadcastChannel('spb-auth')
  bc.onmessage = (ev) => {
    const meUser = sessionStorage.getItem('username')
    const meRole = sessionStorage.getItem('role')
    const { username, role } = (ev.data || {})
    if (meUser && meRole && (username !== meUser || role !== meRole)) {
      // 会话冲突提示
      // eslint-disable-next-line
      // @ts-ignore
      app.config.globalProperties.$message?.warning('检测到其他标签页登录，当前会话保持独立。若出现异常请重新登录。')
    }
  }
} catch {}
app.mount('#app')
