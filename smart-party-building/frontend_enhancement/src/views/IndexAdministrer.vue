<template>
  <div class="index-container">
    <div class="index-header">
      <h1>智慧党建系统</h1>
      <p>智慧党建 · 服务师生</p>
    </div>

    <div class="menu-container">
      <div class="menu-grid">
        <div class="menu-item" @click="navigateTo('material-audit')">
          <div class="menu-icon">
            <i class="icon">📋</i>
          </div>
          <h3>党建材料审核</h3>
          <p>审核入党申请书、思想汇报等材料</p>
        </div>

        <div class="menu-item" @click="navigateTo('member-management')">
          <div class="menu-icon">
            <i class="icon">👥</i>
          </div>
          <h3>入党人员信息管理</h3>
          <p>管理入党相关人员的信息与基础资料</p>
        </div>

        <div class="menu-item" @click="navigateTo('member-application-audit')">
          <div class="menu-icon">
            <i class="icon">🧾</i>
          </div>
          <h3>信息修改审核</h3>
          <p>查看用户申请记录，筛选审核并导出 Excel</p>
        </div>

        <div class="menu-item" @click="navigateTo('info-publish')">
          <div class="menu-icon">
            <i class="icon">📢</i>
          </div>
          <h3>党建信息发布</h3>
          <p>发布党建新闻、活动通知等信息</p>
        </div>

        <div class="menu-item" @click="navigateTo('student-analysis')">
          <div class="menu-icon">
            <i class="icon">📊</i>
          </div>
          <h3>学生画像分析</h3>
          <p>分析学生党员发展情况和特点</p>
        </div>

        <div class="menu-item" @click="navigateTo('user-management')">
          <div class="menu-icon">
            <i class="icon">👤</i>
          </div>
          <h3>用户信息管理</h3>
          <p>查看并管理所有注册用户，一键删除用户信息</p>
        </div>

        <div class="menu-item" @click="navigateTo('ai-management')">
          <div class="menu-icon">
            <i class="icon">🤖</i>
          </div>
          <h3>AI 智能助手管理</h3>
          <p>管理知识库、查看提问统计、安全审计与拦截日志</p>
        </div>
      </div>
    </div>

    <div class="user-info">
      <span>欢迎您，{{ userName }}</span>
      <button class="logout-btn" @click="handleLogout">退出登录</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Index',
  data() {
    return {
      userName: '管理员'
    }
  },
  methods: {
    navigateTo(module) {
      // 这里可以根据不同的模块跳转到不同的页面
      switch(module) {
        case 'material-audit':
          // alert('跳转到党建材料审核页面');
          this.$router.push('/material-audit'); 
          break;
        case 'member-management':
          this.$router.push('/member-management');
          break;
        case 'member-application-audit':
          this.$router.push('/member-application-audit');
          break;
        case 'info-publish':
          // alert('跳转到党建信息发布页面');
          this.$router.push('/info-publish');
          break;
        case 'student-analysis':
          // alert('跳转到学生画像分析页面');
          this.$router.push('/student-profile');
          break;
        case 'user-management':
          this.$router.push('/admin-users');
          break;
        case 'ai-management':
          this.$router.push('/ai-management');
          break;
      }
    },
    handleLogout() {
      if(confirm('确定要退出登录吗？')) {
        this.$router.push('/login');
      }
    }
  },
  mounted() {
    // 从 localStorage 获取用户信息
    const role = localStorage.getItem('role')
    const user = localStorage.getItem('user')
    if (user) {
      try {
        const u = JSON.parse(user)
        if (role === 'BRANCH_ADMIN' || u.role === 'BRANCH_ADMIN') {
          this.userName = `${u.branch || '支部'}负责人`
        } else {
          this.userName = u.name || u.username || '管理员'
        }
      } catch (e) {
        this.userName = '管理员'
      }
    }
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
  background: rgba(255, 255, 255, 0.850);
}

.index-header {
  text-align: center;
  margin-bottom: 50px;
}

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
  background: rgba(255, 255, 255, 0.5);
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
