import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'

export function useGrowthChart(containerRef, initialData = []) {
  const chartInstance = ref(null)
  const chartData = ref(initialData)
  
  // 生成模拟数据
  const generateMockData = () => {
    const data = []
    const weeks = 18
    let score = 60
    
    for (let i = 1; i <= weeks; i++) {
      // 随机波动 (-2 到 +5), 总体向上
      score += Math.floor(Math.random() * 8) - 2
      score = Math.max(60, Math.min(100, score))
      
      data.push({
        week: i,
        score: score,
        label: `第${i}周`
      })
    }
    return data
  }

  const initChart = () => {
    if (!containerRef.value) return
    
    // 如果没有数据，使用模拟数据
    if (!chartData.value || chartData.value.length === 0) {
      console.warn('Growth chart: No data provided, falling back to mock data')
      chartData.value = generateMockData()
    }

    if (chartInstance.value) {
      chartInstance.value.dispose()
    }
    
    chartInstance.value = echarts.init(containerRef.value)
    
    const option = {
      grid: {
        left: 60,
        right: 40,
        top: 30,
        bottom: 30,
        containLabel: false
      },
      tooltip: {
        trigger: 'axis',
        formatter: (params) => {
          const p = params[0]
          return `${p.name}<br/>成长分数: <b>${p.value}</b>`
        }
      },
      xAxis: {
        type: 'category',
        data: chartData.value.map(item => item.label),
        interval: 0,
        axisLabel: {
          interval: 1 // 隔一个显示一个标签，防止拥挤
        }
      },
      yAxis: {
        type: 'value',
        name: '成长分数',
        min: 50,
        max: 100,
        interval: 10
      },
      series: [
        {
          data: chartData.value.map(item => item.score),
          type: 'line',
          smooth: true,
          symbolSize: 6,
          itemStyle: {
            color: '#d32f2f'
          },
          lineStyle: {
            width: 3
          },
          emphasis: {
            scale: 1.4,
            itemStyle: {
              borderWidth: 2,
              borderColor: '#fff',
              shadowBlur: 5,
              shadowColor: 'rgba(211, 47, 47, 0.5)'
            }
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(211, 47, 47, 0.5)' },
              { offset: 1, color: 'rgba(211, 47, 47, 0.05)' }
            ])
          }
        }
      ],
      animationDuration: 1000
    }
    
    chartInstance.value.setOption(option)
  }

  const resizeHandler = () => {
    chartInstance.value?.resize()
  }

  onMounted(() => {
    nextTick(() => {
      initChart()
      window.addEventListener('resize', resizeHandler)
    })
  })

  onUnmounted(() => {
    window.removeEventListener('resize', resizeHandler)
    chartInstance.value?.dispose()
  })

  return {
    chartInstance,
    updateData: (newData) => {
      chartData.value = newData
      initChart()
    }
  }
}
