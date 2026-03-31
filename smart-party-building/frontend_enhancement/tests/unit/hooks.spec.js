import { describe, it, expect, vi, beforeEach } from 'vitest'
import { useDraggable } from '../src/hooks/useDraggable'
import { useGrowthChart } from '../src/hooks/useGrowthChart'
import { ref } from 'vue'

// Mock ECharts
vi.mock('echarts', () => ({
  init: vi.fn(() => ({
    setOption: vi.fn(),
    dispose: vi.fn(),
    resize: vi.fn()
  })),
  graphic: {
    LinearGradient: vi.fn()
  }
}))

describe('useDraggable', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.clearAllMocks()
  })

  it('initializes with default position', () => {
    const { position } = useDraggable({ x: 100, y: 100 })
    expect(position.value).toEqual({ x: 100, y: 100 })
  })

  it('loads position from localStorage', () => {
    localStorage.setItem('test-key', JSON.stringify({ x: 200, y: 200 }))
    const { position } = useDraggable({ x: 0, y: 0 }, 'test-key')
    expect(position.value).toEqual({ x: 200, y: 200 })
  })

  it('updates isDragging state on startDrag', () => {
    const { isDragging, startDrag } = useDraggable()
    expect(isDragging.value).toBe(false)
    startDrag({ clientX: 0, clientY: 0, touches: null })
    expect(isDragging.value).toBe(true)
  })
})

describe('useGrowthChart', () => {
  it('initializes chart with data', () => {
    const container = ref(document.createElement('div'))
    const { chartInstance, updateData } = useGrowthChart(container)
    
    // Trigger init
    updateData([{ week: 1, score: 90, label: 'W1' }])
    
    expect(chartInstance.value).toBeTruthy()
    expect(chartInstance.value.setOption).toHaveBeenCalled()
  })

  it('falls back to mock data when empty', () => {
    const container = ref(document.createElement('div'))
    const { chartInstance, updateData } = useGrowthChart(container)
    
    // Trigger with empty data
    updateData([])
    
    // Verify setOption called (meaning it generated data internally)
    expect(chartInstance.value.setOption).toHaveBeenCalled()
  })
})
