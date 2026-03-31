<template>
  <div class="ai-chat-container">
    <!-- 悬浮按钮 -->
    <div 
      class="chat-float-btn" 
      @click="toggleChat" 
      v-if="!isOpen"
      ref="floatBtn"
      @mousedown="floatStartDrag"
      @touchstart="floatStartDrag"
      :style="{ left: floatPosition.x + 'px', top: floatPosition.y + 'px', right: 'auto', bottom: 'auto' }"
    >
      <div class="pulse-ring"></div>
      <span class="icon">🤖</span>
      <span class="text">党建助手</span>
    </div>

    <!-- 聊天窗口 -->
    <div 
      class="chat-window" 
      v-if="isOpen"
      ref="chatWindow"
      :style="{ left: windowPosition.x + 'px', top: windowPosition.y + 'px', margin: 0 }"
    >
      <div class="chat-header" @mousedown="windowStartDrag" @touchstart="windowStartDrag">
        <div class="header-title">
          <span class="icon">🤖</span> 智慧党建助手
        </div>
        <button class="close-btn" @click.stop="isOpen = false">×</button>
      </div>

      <div class="chat-messages" ref="msgList">
        <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
          <div class="avatar">{{ msg.role === 'user' ? '我' : 'AI' }}</div>
          <div class="content">
            <div class="text" v-html="formatText(msg.content)"></div>
            <div class="meta" v-if="msg.role === 'assistant' && msg.source">
              <span class="source-tag">来源: {{ msg.source }}</span>
              <span class="score-tag" v-if="msg.score">置信度: {{ (msg.score * 100).toFixed(0) }}%</span>
              <div class="feedback" v-if="msg.record_id && !msg.feedbackGiven">
                <span @click="sendFeedback(msg, 1)" title="有用">👍</span>
                <span @click="sendFeedback(msg, 0)" title="无用">👎</span>
              </div>
            </div>
          </div>
        </div>
        <div class="loading" v-if="loading">
          <div class="dot"></div><div class="dot"></div><div class="dot"></div>
        </div>
      </div>

      <div class="chat-input">
        <div class="quick-actions">
           <el-tag 
            v-for="action in quickActions" 
            :key="action.text" 
            size="small" 
            effect="plain" 
            class="action-tag"
            @click="handleQuickAction(action)"
          >
            {{ action.text }}
          </el-tag>
          <el-tag size="small" type="danger" effect="plain" class="action-tag" @click="clearHistory">
            🗑️ 清空对话
          </el-tag>
        </div>
        <div class="input-area">
            <textarea 
            v-model="input" 
            @keydown.enter.prevent="sendMessage"
            placeholder="请输入您的问题，例如：如何转正？"
            ></textarea>
            <button @click="sendMessage" :disabled="loading || !input.trim()">发送</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { createPopper } from '@popperjs/core';
import { useDraggable } from '../hooks/useDraggable.ts';

export default {
  name: 'AiChat',
  setup() {
    // 初始位置：基于 2880x1620 的 (2112, 1207) -> 约 73vw, 74vh
    // 转换为 px (假设标准屏幕 1920x1080)
    // 2112/2880 = 0.733, 1207/1620 = 0.745
    const initialX = window.innerWidth * 0.733;
    const initialY = window.innerHeight * 0.745;
    
    // 悬浮球拖拽
    const { position: floatPosition, startDrag: floatStartDrag, isClick: floatIsClick } = useDraggable(
      { x: initialX, y: initialY },
      'ai-chat-pos',
      { width: 80, height: 80 }
    );

    // 聊天窗口拖拽 (默认初始位置在悬浮球上方)
    const { position: windowPosition, startDrag: windowStartDrag } = useDraggable(
      { x: Math.max(20, initialX - 300), y: Math.max(20, initialY - 500) },
      'ai-chat-window-pos',
      { width: 380, height: 550 }
    );

    return {
      floatPosition,
      floatStartDrag,
      floatIsClick,
      windowPosition,
      windowStartDrag
    }
  },
  data() {
    return {
      isOpen: false,
      input: '',
      loading: false,
      messages: [
        { role: 'assistant', content: '您好！我是您的智慧党建助手。请问有什么可以帮您？\n您可以问我关于入党流程、党史知识、政策文件等问题。' }
      ],
      quickActions: [
        { text: '✨ 学习建议', prompt: '我是入党积极分子，请根据我的阶段给我一些学习建议' },
        { text: '📅 近期活动', prompt: '最近有什么党建活动可以参加吗？' }
      ],
      // 移除旧的拖拽状态，使用 Composition API
      popperInstance: null
    }
  },
  mounted() {
    // 监听 position 变化 (这里不需要做复杂逻辑，hook已处理localstorage)
  },
  beforeUnmount() {
    // 资源清理由 hook 处理
  },
  methods: {
    toggleChat() {
      if (!this.floatIsClick) return; 
      this.isOpen = !this.isOpen;
      
      if (this.isOpen) {
        // 悬浮球与对话框联动：出现在左上角 20px
        const winW = 380;
        const winH = 550;
        const fx = this.floatPosition.x;
        const fy = this.floatPosition.y;
        
        // 目标位置：悬浮球左上角 (-20, -20) 方向
        // 即窗口右下角 = 悬浮球左上角 - (20, 20)
        let targetX = fx - winW - 20;
        let targetY = fy - winH - 20;
        
        // 简单边界处理，防止完全跑出屏幕
        if (targetX < 0) targetX = 20;
        if (targetY < 0) targetY = 20;
        
        this.windowPosition.x = targetX;
        this.windowPosition.y = targetY;

        this.scrollToBottom();
      }
    },
    // initPopper 已移除
    async sendMessage() {
      if (!this.input.trim() || this.loading) return;
      
      const question = this.input.trim();
      this.messages.push({ role: 'user', content: question });
      this.input = '';
      this.loading = true;
      this.scrollToBottom();

      try {
        const token = sessionStorage.getItem('token');
        const res = await fetch('/api/ai/ask', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': token ? `Bearer ${token}` : ''
          },
          body: JSON.stringify({ question })
        });
        
        if (!res.ok) throw new Error('网络请求失败');
        
        const data = await res.json();
        this.messages.push({
          role: 'assistant',
          content: data.answer,
          source: data.source,
          score: data.score,
          record_id: data.record_id,
          feedbackGiven: false
        });
      } catch (e) {
        this.messages.push({ role: 'assistant', content: '抱歉，系统暂时繁忙，请稍后再试。' });
      } finally {
        this.loading = false;
        this.scrollToBottom();
      }
    },
    async sendFeedback(msg, isHelpful) {
      if (!msg.record_id) return;
      try {
        const token = sessionStorage.getItem('token');
        await fetch('/api/ai/feedback', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': token ? `Bearer ${token}` : ''
          },
          body: JSON.stringify({
            qa_id: msg.record_id,
            is_helpful: isHelpful
          })
        });
        msg.feedbackGiven = true;
        alert('感谢您的反馈！');
      } catch (e) {
        // Ignored
      }
    },
    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.msgList;
        if (container) container.scrollTop = container.scrollHeight;
      });
    },
    formatText(text) {
      return text.replace(/\n/g, '<br>');
    },
    handleQuickAction(action) {
      this.input = action.prompt;
      this.sendMessage();
    },
    clearHistory() {
      this.messages = [
        { role: 'assistant', content: '对话已清空。您可以重新开始提问。' }
      ];
    }
  }
}
</script>

<style scoped>
.ai-chat-container {
  position: fixed;
  z-index: 9999;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.chat-float-btn {
  position: fixed; /* 改为 fixed 以便跟随坐标 */
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #d32f2f, #b71c1c);
  border-radius: 50%;
  box-shadow: 0 4px 15px rgba(211, 47, 47, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: grab;
  color: white;
  transition: transform 0.2s;
  user-select: none;
  z-index: 10000;
}

.chat-float-btn:active {
  cursor: grabbing;
  transform: scale(0.95);
}

/* 呼吸动画效果 */
.pulse-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 2px solid #d32f2f;
  animation: pulse 2s infinite;
  opacity: 0;
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 0.6; }
  100% { transform: scale(1.5); opacity: 0; }
}

.chat-float-btn .icon { 
  font-size: 32px; 
  margin-bottom: 2px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-3px); }
}

.chat-float-btn .text { 
  font-size: 12px; 
  font-weight: bold;
  text-align: center;
  white-space: nowrap;
}

.chat-window {
  position: fixed; /* 必须显式声明 */
  width: 380px;
  height: 550px;
  max-width: 480px;
  min-width: 360px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 5px 25px rgba(0,0,0,0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid #eee;
  z-index: 10001; /* 高于侧边栏 */
  
  /* 动画 */
  animation: chatEnter 0.15s ease-out forwards;
  /* transform-origin: bottom center; 移除这个，因为它可能影响定位 */
}

@keyframes chatEnter {
  0% { opacity: 0; transform: scale(0.95); }
  100% { opacity: 1; transform: scale(1); }
}

.chat-header {
  background: #d32f2f;
  color: white;
  padding: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  /* cursor: grab; 移除拖拽手势 */
}

.chat-header:active {
  cursor: grabbing;
}

.chat-messages {
  flex: 1;
  padding: 15px;
  overflow-y: auto;
  background: #f9f9f9;
}

.message {
  display: flex;
  margin-bottom: 15px;
}

.message.user { flex-direction: row-reverse; }

.avatar {
  width: 36px;
  height: 36px;
  background: #ddd;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  flex-shrink: 0;
}

.message.assistant .avatar { background: #e3f2fd; color: #1976d2; margin-right: 10px; }
.message.user .avatar { background: #d32f2f; color: white; margin-left: 10px; }

.content {
  max-width: 75%;
}

.text {
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  word-wrap: break-word;
}

.message.assistant .text { background: white; border: 1px solid #eee; color: #333; border-top-left-radius: 2px; }
.message.user .text { background: #d32f2f; color: white; border-top-right-radius: 2px; }

.meta {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
  display: flex;
  gap: 8px;
  align-items: center;
}

.source-tag { background: #f0f0f0; padding: 2px 4px; border-radius: 4px; }
.score-tag { color: #1976d2; }

.feedback span { cursor: pointer; margin-left: 5px; opacity: 0.6; }
.feedback span:hover { opacity: 1; transform: scale(1.2); }

.chat-input {
  padding: 15px;
  border-top: 1px solid #eee;
  display: flex;
  flex-direction: column;
  gap: 10px;
  background: white;
}

.quick-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.action-tag {
  cursor: pointer;
  user-select: none;
}

.action-tag:hover {
  opacity: 0.8;
}

.input-area {
  display: flex;
  gap: 10px;
}

textarea {
  flex: 1;
  border: 1px solid #ddd;
  border-radius: 6px;
  padding: 8px;
  resize: none;
  height: 40px;
  outline: none;
  font-family: inherit;
}

textarea:focus { border-color: #d32f2f; }

button {
  padding: 0 15px;
  background: #d32f2f;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: bold;
}

button:disabled { background: #ccc; cursor: not-allowed; }

.close-btn { background: none; font-size: 20px; padding: 0; }

.loading .dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  background: #999;
  border-radius: 50%;
  margin: 0 2px;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading .dot:nth-child(1) { animation-delay: -0.32s; }
.loading .dot:nth-child(2) { animation-delay: -0.16s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}
</style>
