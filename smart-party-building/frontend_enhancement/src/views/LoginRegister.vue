<template>
  <div class="login-container">
    <div class="login-header">
      <h1>智慧党建系统</h1>
    </div>

    <div class="login-card">
      <div class="login-type-selector">
        <button 
          :class="['type-btn', { active: loginType === 'user' }]" 
          @click="loginType = 'user'"
        >
          用户登录
        </button>
        <button 
          :class="['type-btn', { active: loginType === 'admin' }]" 
          @click="loginType = 'admin'"
        >
          管理员登录
        </button>
      </div>

      <div class="login-form">
        <div class="form-group">
          <template v-if="loginType === 'admin'">
            <label for="username">账号</label>
            <input 
              type="text"
              id="username"
              v-model="username"
              placeholder="请输入管理员账号"
              inputmode="text"
              maxlength="64"
              autocomplete="username"
              @keyup.enter="handleLogin"
            >
          </template>
          <template v-else>
            <label for="username">学号（11位）</label>
            <input 
              type="tel"
              id="username"
              v-model="username"
              placeholder="请输入11位学号"
              inputmode="numeric"
              maxlength="11"
              autocomplete="username"
              @input="onUserIdInput"
              @keyup.enter="handleLogin"
            >
          </template>
        </div>

        <div class="form-group">
          <label for="password">密码</label>
          <input 
            type="password" 
            id="password" 
            v-model="password" 
            placeholder="请输入密码"
            @keyup.enter="handleLogin"
          >
        </div>

        <button class="login-btn" @click="handleLogin">登录</button>

        <div class="form-links">
          <a href="#" @click.prevent="showRegister = true">注册</a>
          <a href="#" @click.prevent="showReset = true">忘记密码</a>
        </div>
      </div>
    </div>

    <div class="login-footer">
      <p>智慧党建系统 © 2025</p>
      
    </div>

    <!-- 注册模态框 -->
    <div v-if="showRegister" class="modal-overlay" @click="showRegister = false">
        <div class="modal-content" @click.stop>
          <h3>用户注册</h3>
          <div class="form-group">
            <label>学号（11位）</label>
            <input type="text" v-model="registerData.studentId" placeholder="请输入11位学号" @input="onStudentIdInput">
          </div>
          <div class="form-group">
            <label>姓名（中文）</label>
            <input type="text" v-model="registerData.name" placeholder="请输入姓名">
          </div>
          <div class="form-group">
            <label>专业</label>
            <select v-model="registerData.major">
              <option value="">请选择</option>
              <option value="计算机">计算机</option>
              <option value="计算机科学与技术">计算机科学与技术</option>
              <option value="软件工程">软件工程</option>
              <option value="网络空间安全">网络空间安全</option>
            </select>
          </div>
          <div class="form-group">
            <label>班级（如2201）</label>
            <input type="text" v-model="registerData.className" placeholder="例如 2201">
          </div>
          <div class="form-group">
            <label>密码</label>
            <input type="password" v-model="registerData.password" placeholder="请输入密码">
          </div>
          <div class="form-group">
            <label>确认密码</label>
            <input type="password" v-model="registerData.confirmPassword" placeholder="请再次输入密码">
          </div>
        <div class="modal-actions">
          <button class="btn-cancel" @click="showRegister = false">取消</button>
          <button class="btn-confirm" @click="handleRegister">注册</button>
        </div>
      </div>
    </div>

    <!-- 重置密码模态框 -->
    <div v-if="showReset" class="modal-overlay" @click="showReset = false">
      <div class="modal-content" @click.stop>
        <h3>重置密码</h3>
        <div class="form-group">
          <label>邮箱</label>
          <input type="email" v-model="resetEmail" placeholder="请输入注册邮箱">
        </div>
        <div class="modal-actions">
          <button class="btn-cancel" @click="showReset = false">取消</button>
          <button class="btn-confirm" @click="handleReset">发送重置邮件</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ElMessageBox } from 'element-plus'

export default {
  name: 'LoginPage',
  data() {
    return {
      loginType: 'user', // 'user' 或 'admin'
      username: '',
      password: '',
      showRegister: false,
      showReset: false,
      resetEmail: '',
      registerData: {
        studentId: '',
        name: '',
        major: '',
        className: '',
        password: '',
        confirmPassword: ''
      }
    }
  },
  methods: {
    showError(msg) {
      const msgBox = ElMessageBox.alert(msg, '提示', {
        confirmButtonText: '知道了',
        customClass: 'login-error-modal',
        center: true,
        closeOnClickModal: true,
        closeOnPressEscape: true,
        callback: () => {}
      })
      
      // 2.5秒后自动关闭
      setTimeout(() => {
        ElMessageBox.close()
      }, 2500)
    },
    onUserIdInput(e) {
      const v = (e && e.target && e.target.value) ? e.target.value : this.username || ''
      this.username = this.loginType === 'admin' ? v.slice(0, 32) : v.replace(/\D/g, '').slice(0, 11)
    },
    async handleLogin() {
      // 简单的表单验证
      if (!this.username.trim()) {
        this.showError(this.loginType === 'admin' ? '请输入账号' : '请输入学号');
        return;
      }
      
      if (!this.password) {
        this.showError('请输入密码');
        return;
      }
      try {
        const resp = await fetch('/api/auth/login', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ username: this.username, password: this.password })
        })
        if (!resp.ok) {
          // const msg = await resp.text()
          // 统一文案
          this.showError('账号或密码错误，请重新输入')
          return
        }
        const data = await resp.json()
        // ... (rest of logic)
        sessionStorage.setItem('token', data.token || '')
        sessionStorage.setItem('username', data.username || '')
        sessionStorage.setItem('role', data.role || '')
        sessionStorage.setItem('userId', String(data.userId || ''))
        try {
          localStorage.setItem('token', data.token || '')
          localStorage.setItem('username', data.username || '')
          localStorage.setItem('role', data.role || '')
          localStorage.setItem('userId', String(data.userId || ''))
        } catch (_) {}
        try {
          if (data.name || data.major || data.className) {
            sessionStorage.setItem('registered_studentId', data.username || '')
            sessionStorage.setItem('registered_name', data.name || '')
            sessionStorage.setItem('registered_major', data.major || '')
            sessionStorage.setItem('registered_className', data.className || '')
          }
        } catch (_) {}
        try {
          const t = data.token || ''
          if (t) {
            const meResp = await fetch('/api/profile/me', { headers: { Authorization: 'Bearer ' + t } })
            if (meResp.ok) {
              const me = await meResp.json()
              sessionStorage.setItem('registered_studentId', (me.username || ''))
              sessionStorage.setItem('registered_name', (me.name || ''))
              sessionStorage.setItem('registered_major', (me.major || ''))
              sessionStorage.setItem('registered_className', (me.className || ''))
              try {
                localStorage.setItem('registered_studentId', (me.username || ''))
                localStorage.setItem('registered_name', (me.name || ''))
                localStorage.setItem('registered_major', (me.major || ''))
                localStorage.setItem('registered_className', (me.className || ''))
              } catch (_) {}
            }
          }
        } catch(_) {}
        const isAdmin = (data.role || '') === 'ADMIN' || (data.role || '') === 'BRANCH_ADMIN'
        if (isAdmin) {
          try { localStorage.setItem('user', JSON.stringify(data)) } catch(e){}
          this.$router.push('/indexAdministrer')
          return
        }
        const completed = !!data.profileCompleted
        this.$router.push(completed ? '/indexUser' : '/user-member-info')
      } catch (e) {
        this.showError('登录异常，请稍后再试')
      }
    },
    onStudentIdInput() {
      this.registerData.studentId = this.registerData.studentId.replace(/\D/g, '').slice(0, 11)
    },
    async handleRegister() {
      if (!this.registerData.studentId || this.registerData.studentId.length !== 11) {
        alert('请输入11位学号');
        return
      }
      if (!this.registerData.name || !/^[\u4e00-\u9fa5]{2,4}$/.test(this.registerData.name)) {
        alert('请输入中文姓名');
        return
      }
      if (!this.registerData.major) { alert('请选择专业'); return }
      if (!/^\d{11}$/.test(this.registerData.studentId)) { alert('学号为11位数字'); return }
      if (!/^\d{4}$/.test(this.registerData.className)) { alert('班级格式为4位数字'); return }
      if (!/(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}/.test(this.registerData.password)) { alert('密码至少8位且包含大小写字母与数字'); return }
      if (!this.registerData.password) {
        alert('请输入密码');
        return
      }
      if (this.registerData.password !== this.registerData.confirmPassword) {
        alert('两次输入的密码不一致');
        return
      }
      try {
        let exists = false
        try {
          const existsResp = await fetch('/api/auth/exists?studentId=' + encodeURIComponent(this.registerData.studentId))
          if (existsResp.ok) {
            const existsData = await existsResp.json()
            exists = !!existsData.exists
          }
        } catch (_) {}
        if (exists) { alert('该账号已经注册'); return }
        const resp = await fetch('/api/auth/register', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ studentId: this.registerData.studentId, name: this.registerData.name, major: this.registerData.major, className: this.registerData.className, password: this.registerData.password, confirm: this.registerData.confirmPassword })
        })
        if (!resp.ok) {
          const msg = await resp.text()
          alert(msg.includes('该账号已经注册') ? '该账号已经注册' : '注册信息不合法或已存在')
          return
        }
        try {
          sessionStorage.setItem('registered_studentId', this.registerData.studentId || '')
          sessionStorage.setItem('registered_name', this.registerData.name || '')
          sessionStorage.setItem('registered_major', this.registerData.major || '')
          sessionStorage.setItem('registered_className', this.registerData.className || '')
        } catch (_) {}
        alert('注册成功，请登录')
        this.showRegister = false
      } catch (e) {
        alert('注册异常，请稍后再试')
      }
    },
    
    handleReset() {
      if (!this.resetEmail.trim()) {
        alert('请输入邮箱');
        return;
      }
      
      // 这里应该发送重置密码请求到后端
      console.log('重置密码邮箱:', this.resetEmail);
      
      alert('重置密码邮件已发送，请查收');
      this.showReset = false;
      this.resetEmail = '';
    }
  }
}
</script>

<style>
/* 全局弹窗样式 */
.login-error-modal {
  /* 垂直偏移20% (approx) */
  margin-top: 20vh !important; 
  border-radius: 8px !important;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15) !important;
}
.login-error-modal .el-message-box__header {
  padding-bottom: 10px;
}
.login-error-modal .el-message-box__content {
  font-size: 16px;
  color: #333;
}
.login-error-modal .el-button--primary {
  background-color: #d32f2f;
  border-color: #d32f2f;
}
.login-error-modal .el-button--primary:hover {
  background-color: #b71c1c;
  border-color: #b71c1c;
}
</style>

<style scoped>
.login-container {
  min-height: 70vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: rgba(245, 245, 245, 0.8);
  font-family: 'Arial', sans-serif;
  padding: 20px;
  max-height: 600px;
  min-width: 60vh;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h1 {
  color: #d32f2f;
  font-size: 2.5rem;
  margin-bottom: 10px;
}

.login-header p {
  color: #666;
  font-size: 1.2rem;
}

.login-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 30px;
  width: 100%;
  max-width: 400px;
}

.login-type-selector {
  display: flex;
  margin-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.type-btn {
  flex: 1;
  padding: 10px;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.3s;
}

.type-btn.active {
  color: #d32f2f;
  border-bottom: 2px solid #d32f2f;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  color: #333;
  font-weight: bold;
}

.form-group input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
  font-size: 1rem;
}

.form-group select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
  font-size: 1rem;
  background: #fff;
}

.form-group input:focus {
  border-color: #d32f2f;
  outline: none;
}

.form-group select:focus {
  border-color: #d32f2f;
  outline: none;
}

.login-btn {
  width: 100%;
  padding: 12px;
  background-color: #d32f2f;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
  transition: background-color 0.3s;
}

.login-btn:hover {
  background-color: #b71c1c;
}

.form-links {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

.form-links a {
  color: #d32f2f;
  text-decoration: none;
  font-size: 0.9rem;
}

.form-links a:hover {
  text-decoration: underline;
}

.login-footer {
  margin-top: 30px;
  text-align: center;
  color: #666;
}

.footer-links {
  margin-top: 10px;
}

.footer-links a {
  color: #666;
  text-decoration: none;
}

.footer-links a:hover {
  text-decoration: underline;
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  padding: 30px;
  border-radius: 8px;
  width: 90%;
  max-width: 400px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.modal-content h3 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #d32f2f;
  text-align: center;
}

.modal-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

.btn-cancel, .btn-confirm {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
}

.btn-cancel {
  background-color: #f5f5f5;
  color: #333;
}

.btn-confirm {
  background-color: #d32f2f;
  color: white;
}

.btn-confirm:hover {
  background-color: #b71c1c;
}

@media (max-width: 480px) {
  .login-card {
    padding: 20px;
  }
  
  .form-links {
    flex-direction: column;
    gap: 10px;
  }
  
  .footer-links {
    font-size: 0.9rem;
  }
}
</style>
