import { ref, onMounted, onUnmounted } from 'vue'

export function useDraggable(initialPosition = { x: 0, y: 0 }, storageKey = null, options = { width: 80, height: 80 }) {
  const position = ref({ ...initialPosition })
  const isDragging = ref(false)
  const isClick = ref(true)
  
  // 拖拽起始点偏移
  const dragOffset = { x: 0, y: 0 }
  
  // 节流控制
  let lastTime = 0
  const THROTTLE_DELAY = 16 // ~60fps

  // 恢复存储位置
  if (storageKey) {
    try {
      const saved = localStorage.getItem(storageKey)
      if (saved) {
        position.value = JSON.parse(saved)
      }
    } catch (e) {
      console.warn('Failed to load draggable position:', e)
    }
  }

  const startDrag = (e) => {
    isDragging.value = true
    isClick.value = true
    
    const clientX = e.touches ? e.touches[0].clientX : e.clientX
    const clientY = e.touches ? e.touches[0].clientY : e.clientY
    
    dragOffset.x = clientX - position.value.x
    dragOffset.y = clientY - position.value.y
    
    document.addEventListener('mousemove', onDrag)
    document.addEventListener('touchmove', onDrag, { passive: false })
    document.addEventListener('mouseup', stopDrag)
    document.addEventListener('touchend', stopDrag)
  }

  const onDrag = (e) => {
    if (!isDragging.value) return
    e.preventDefault()

    const now = Date.now()
    if (now - lastTime < THROTTLE_DELAY) return
    lastTime = now

    const clientX = e.touches ? e.touches[0].clientX : e.clientX
    const clientY = e.touches ? e.touches[0].clientY : e.clientY

    let newX = clientX - dragOffset.x
    let newY = clientY - dragOffset.y

    // 判断是否移动过 (用于区分点击)
    if (Math.abs(newX - position.value.x) > 3 || Math.abs(newY - position.value.y) > 3) {
      isClick.value = false
    }

    // 边界限制 (8px padding)
    const padding = 8
    const maxX = window.innerWidth - options.width - padding
    const maxY = window.innerHeight - options.height - padding
    
    newX = Math.max(padding, Math.min(maxX, newX))
    newY = Math.max(padding, Math.min(maxY, newY))

    position.value = { x: newX, y: newY }
  }

  const stopDrag = () => {
    isDragging.value = false
    document.removeEventListener('mousemove', onDrag)
    document.removeEventListener('touchmove', onDrag)
    document.removeEventListener('mouseup', stopDrag)
    document.removeEventListener('touchend', stopDrag)

    if (storageKey) {
      localStorage.setItem(storageKey, JSON.stringify(position.value))
    }
  }

  // 响应式调整 (窗口大变小后，防止元素跑出屏幕)
  const handleResize = () => {
    const padding = 8
    const maxX = window.innerWidth - options.width - padding
    const maxY = window.innerHeight - options.height - padding
    
    position.value.x = Math.min(position.value.x, maxX)
    position.value.y = Math.min(position.value.y, maxY)
  }

  onMounted(() => {
    window.addEventListener('resize', handleResize)
  })

  onUnmounted(() => {
    window.removeEventListener('resize', handleResize)
  })

  return {
    position,
    isDragging,
    isClick,
    startDrag
  }
}
