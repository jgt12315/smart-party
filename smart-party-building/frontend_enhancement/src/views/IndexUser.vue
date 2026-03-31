<template>
  <div class="index-container">
    <div class="index-header">
      <h1>智慧党建系统</h1>
      <p>用户端 · 党建服务</p>
    </div>

    <div class="profile-banner" v-if="profile">
      <div class="banner-grid">
        <div class="banner-item"><span class="label">姓名</span><span class="value">{{ profile.name || '-' }}</span></div>
        <div class="banner-item"><span class="label">学号</span><span class="value">{{ profile.username || '-' }}</span></div>
        <div class="banner-item"><span class="label">支部</span><span class="value">{{ profile.branch || '-' }}</span></div>
        <div class="banner-item"><span class="label">班级</span><span class="value">{{ profile.className || '-' }}</span></div>
        <div class="banner-item"><span class="label">专业</span><span class="value">{{ profile.major || '-' }}</span></div>
        <div class="banner-item"><span class="label">政治面貌</span><span class="value">{{ profile.politic || '-' }}</span></div>
      </div>
    </div>

    <div class="menu-container">
      <div class="menu-grid">
        <div class="menu-item" @click="navigateTo('material-audit')">
          <div class="menu-icon">
            <i class="icon">📋</i>
          </div>
          <h3>党建材料提交</h3>
          <p>查看个人提交材料的审核状态和结果</p>
        </div>

        <div class="menu-item" @click="navigateTo('member-management')">
          <div class="menu-icon">
            <i class="icon">👥</i>
          </div>
          <h3>个人信息查看</h3>
          <p>维护个人入党信息和学习成长记录</p>
        </div>

        <div class="menu-item" @click="navigateTo('info-publish')">
          <div class="menu-icon">
            <i class="icon">📢</i>
          </div>
          <h3>党建信息查看</h3>
          <p>查看最新党建通知、新闻和活动信息</p>
        </div>

        <div class="menu-item" @click="navigateTo('student-analysis')">
          <div class="menu-icon">
            <i class="icon">📊</i>
          </div>
          <h3>个人画像分析</h3>
          <p>查看个人成长画像和发展建议</p>
        </div>

        <div class="menu-item" @click="navigateTo('modify-applications')">
          <div class="menu-icon">
            <i class="icon">🧾</i>
          </div>
          <h3>修改申请记录</h3>
          <p>分页查看历史申请、审核状态与驳回原因</p>
        </div>
      </div>
    </div>

    <div class="user-info">
      <span>欢迎您，{{ userName }}</span>
      <button class="edit-btn" @click="goEditInfo">修改信息</button>
      <button class="logout-btn" @click="handleLogout">退出登录</button>
    </div>

    <!-- AI 助手 -->
    <AiChat />
  </div>
</template>

<script>
import AiChat from '@/components/AiChat.vue'

export default {
  name: 'IndexUser',
  components: {
    AiChat
  },
  data() {
    return {
      userName: '学生用户',
      profile: null
    }
  },
  methods: {
    navigateTo(module) {
      // 这里可以根据不同的模块跳转到不同的页面
      switch(module) {
        case 'material-audit':
          // alert('跳转到党建材料审核页面');
          this.$router.push('/material-submit');
          break;
        case 'member-management':
          // alert('跳转到入党人员信息管理页面');
          this.$router.push('/user-member-info');
          break;
        case 'info-publish':
          // alert('跳转到党建信息发布页面');
          this.$router.push('/info-view');
          break;
        case 'student-analysis':
          this.$router.push('/user-profile');
          break;
        case 'modify-applications':
          this.$router.push('/user-modify-applications');
          break;
      }
    },
    handleLogout() {
      if(confirm('确定要退出登录吗？')) {
        this.$router.push('/login');
      }
    },
    goEditInfo() {
      this.$router.push('/user-member-info?edit=1')
    },
    async fetchProfile() {
      const t = sessionStorage.getItem('token') || ''
      const headers = t ? { Authorization: 'Bearer ' + t } : {}
      try {
        const resp = await fetch('/api/profile/me', { headers })
        if (!resp.ok) return
        const data = await resp.json()
        this.profile = data
        this.userName = data.name || data.username || this.userName
      } catch {}
    }
  },
  mounted() {
    this.fetchProfile()
  }
}
</script>

<style scoped>
.index-container {
  min-height: 85vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  font-family: 'Arial', sans-serif;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(6px);
}

.index-header {
  text-align: center;
  margin-bottom: 50px;
}

.profile-banner {
  width: 100%;
  max-width: 900px;
  background: white;
  border-radius: 12px;
  border: 1px solid #f0f0f0;
  box-shadow: 0 4px 12px rgba(0,0,0,0.06);
  padding: 16px 20px;
  margin-bottom: 24px;
}
.banner-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px }
.banner-item { display: grid; grid-template-columns: 90px 1fr; align-items: center; gap: 8px }
.label { color: #666; text-align: right }
.value { color: #333; font-weight: 600 }

.index-header h1 {
  color: #d32f2f;
  font-size: 2.5rem;
  margin-bottom: 10px;
}

.index-header p {
  color: #666;
  font-size: 1.2rem;
}

.menu-container {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 16px;
  padding: 40px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  max-width: 900px;
  width: 100%;
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 30px;
}

.menu-item {
  background: white;
  border-radius: 12px;
  padding: 30px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.menu-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(211, 47, 47, 0.15);
  border-color: #d32f2f;
}

.menu-icon {
  margin-bottom: 15px;
}

.menu-icon .icon {
  font-size: 3rem;
  display: block;
}

.menu-item h3 {
  color: #333;
  font-size: 1.3rem;
  margin-bottom: 10px;
  font-weight: 600;
}

.menu-item p {
  color: #666;
  font-size: 0.9rem;
  line-height: 1.4;
}

.user-info {
  margin-top: 30px;
  text-align: center;
  color: #666;
}

.edit-btn {
  margin-left: 15px;
  padding: 8px 16px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.edit-btn:hover {
  background: #1565c0;
}

.logout-btn {
  margin-left: 15px;
  padding: 8px 16px;
  background: #d32f2f;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.logout-btn:hover {
  background: #b71c1c;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .menu-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .menu-container {
    padding: 20px;
  }
  
  .index-header h1 {
    font-size: 2rem;
  }
}

@media (max-width: 480px) {
  .index-container {
    padding: 10px;
  }
  
  .menu-item {
    padding: 20px 15px;
  }
  
  .menu-icon .icon {
    font-size: 2.5rem;
  }
  
  .menu-item h3 {
    font-size: 1.1rem;
  }
}
</style>
