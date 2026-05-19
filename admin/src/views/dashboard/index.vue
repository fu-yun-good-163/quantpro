<template>
  <div class="dashboard">
    <div class="stat-grid">
      <div class="stat-card blue">
        <div class="stat-header">
          <span class="stat-label">注册用户</span>
          <span class="stat-period">日</span>
        </div>
        <div class="stat-value">{{ stats.totalUsers.toLocaleString() }}</div>
        <div class="stat-trend up">▲ 13.5% <span style="color:var(--text-muted)">较昨日</span></div>
        <div class="stat-sub">总用户数：{{ stats.totalUsers.toLocaleString() }}</div>
      </div>
      <div class="stat-card green">
        <div class="stat-header">
          <span class="stat-label">运行中策略</span>
          <span class="stat-period">实时</span>
        </div>
        <div class="stat-value">{{ stats.runningStrategies.toLocaleString() }}</div>
        <div class="stat-trend up">▲ 8.2% <span style="color:var(--text-muted)">较昨日</span></div>
        <div class="stat-sub">今日新增：126</div>
      </div>
      <div class="stat-card orange">
        <div class="stat-header">
          <span class="stat-label">今日充值</span>
          <span class="stat-period">日</span>
        </div>
        <div class="stat-value">¥{{ stats.todayRecharge.toLocaleString() }}</div>
        <div class="stat-trend up">▲ 31.0% <span style="color:var(--text-muted)">较昨日</span></div>
        <div class="stat-sub">总充值：¥{{ stats.totalRecharge.toLocaleString() }}</div>
      </div>
      <div class="stat-card red">
        <div class="stat-header">
          <span class="stat-label">待审实名</span>
          <span class="stat-period">实时</span>
        </div>
        <div class="stat-value">{{ stats.pendingKyc }}</div>
        <div class="stat-trend down">▼ 待处理</div>
        <div class="stat-sub">今日通过：28</div>
      </div>
    </div>

    <div style="display: grid; grid-template-columns: 2fr 1fr; gap: 16px; margin-bottom: 16px;">
      <div class="card">
        <div class="card-header">
          <span class="card-title">
            <el-icon><DataAnalysis /></el-icon>
            用户增长 & 充值趋势
          </span>
          <div style="display: flex; gap: 8px;">
            <el-radio-group v-model="chartRange" size="small" @change="updateChart">
              <el-radio-button value="week">近7天</el-radio-button>
              <el-radio-button value="month">近30天</el-radio-button>
            </el-radio-group>
          </div>
        </div>
        <div class="card-body" style="height: 300px; padding: 10px 20px 20px;">
          <div ref="chartRef" style="width: 100%; height: 100%;"></div>
        </div>
      </div>
      <div class="card">
        <div class="card-header">
          <span class="card-title">
            <el-icon><Lightning /></el-icon>
            快捷操作
          </span>
        </div>
        <div class="card-body" style="display: flex; flex-direction: column; gap: 10px;">
          <el-button type="primary" style="width: 100%;" @click="goToPage('/content/notice', true)">
            <el-icon><Bell /></el-icon> 发布公告
          </el-button>
          <el-button style="width: 100%;" @click="goToPage('/system/config')">
            <el-icon><Tools /></el-icon> 修改接口配置
          </el-button>
          <el-button style="width: 100%;" @click="goToPage('/user/kyc')">
            <el-icon><Postcard /></el-icon> 处理实名审核 ({{ stats.pendingKyc }})
          </el-button>
          <el-button style="width: 100%;" @click="goToPage('/finance/withdraw')">
            <el-icon><CreditCard /></el-icon> 处理提现申请
          </el-button>
          <el-button style="width: 100%;" @click="goToPage('/user/list')">
            <el-icon><UserFilled /></el-icon> 查看新注册用户
          </el-button>
        </div>
      </div>
    </div>

    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px;">
      <div class="card">
        <div class="card-header">
          <span class="card-title">
            <el-icon><UserFilled /></el-icon>
            最新注册用户
          </span>
          <el-button size="small" @click="goToPage('/user/list')">查看全部</el-button>
        </div>
        <div class="card-body" style="padding: 0;">
          <el-table :data="recentUsers" style="width: 100%;" :show-header="true">
            <el-table-column prop="user" label="用户">
              <template #default="{ row }">
                <div class="user-cell">
                  <div class="user-avatar">{{ row.name.charAt(0) }}</div>
                  <div>
                    <div class="user-name">{{ row.name }}</div>
                    <div class="user-email">{{ row.email }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="注册时间" width="140">
              <template #default="{ row }">
                <span style="color: var(--text-muted); font-size: 12px;">{{ row.time }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.statusType" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <div class="card">
        <div class="card-header">
          <span class="card-title">
            <el-icon><TrendCharts /></el-icon>
            热门策略 TOP 5
          </span>
          <el-button size="small" @click="goToPage('/trade/strategy')">管理策略</el-button>
        </div>
        <div class="card-body" style="padding: 0;">
          <el-table :data="topStrategies" style="width: 100%;">
            <el-table-column prop="name" label="策略名称" />
            <el-table-column prop="followers" label="跟随数" width="100" align="center" />
            <el-table-column prop="profit" label="月收益" width="100" align="center">
              <template #default="{ row }">
                <span style="color: var(--success);">{{ row.profit }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="row.statusType" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { DataAnalysis, Lightning, Bell, Tools, Postcard, CreditCard, UserFilled, TrendCharts } from '@element-plus/icons-vue'

const router = useRouter()
const chartRef = ref(null)
let chartInstance = null

const chartRange = ref('week')

const stats = reactive({
  totalUsers: 12480,
  runningStrategies: 3901,
  todayRecharge: 82150,
  totalRecharge: 4021800,
  pendingKyc: 5
})

const recentUsers = [
  { name: '李志远', email: 'li***@qq.com', time: '2分钟前', status: '正常', statusType: 'success' },
  { name: '王小明', email: 'wa***@163.com', time: '15分钟前', status: '待实名', statusType: 'warning' },
  { name: '张三丰', email: 'zh***@gmail.com', time: '1小时前', status: '正常', statusType: 'success' },
  { name: '赵子龙', email: 'zh***@hotmail.com', time: '3小时前', status: '已封禁', statusType: 'danger' }
]

const topStrategies = [
  { name: '黄金趋势策略', followers: '1,280', profit: '+5.6%', status: '上架', statusType: 'success' },
  { name: 'BTC信号跟随', followers: '980', profit: '+4.2%', status: '上架', statusType: 'success' },
  { name: 'ETH网格策略', followers: '756', profit: '+3.8%', status: '上架', statusType: 'success' },
  { name: '黄金网格策略', followers: '502', profit: '+2.9%', status: '审核中', statusType: 'warning' },
  { name: '低风险套利', followers: '380', profit: '+1.8%', status: '上架', statusType: 'success' }
]

const weekLabels = ['05-11', '05-12', '05-13', '05-14', '05-15', '05-16', '05-17']
const weekUsers = [320, 480, 390, 520, 610, 580, 720]
const weekRecharge = [15000, 22000, 18000, 31000, 28000, 25000, 34000]

const initChart = () => {
  if (!chartRef.value) return
  chartInstance = echarts.init(chartRef.value)
  updateChart()
}

const updateChart = () => {
  if (!chartInstance) return
  const labels = weekLabels
  const usersData = weekUsers
  const rechargeData = weekRecharge

  chartInstance.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['新增用户', '充值金额(百元)'],
      top: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: labels,
      axisLine: {
        lineStyle: {
          color: 'rgba(0,0,0,0.1)'
        }
      },
      axisLabel: {
        color: '#666'
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '用户数',
        axisLine: {
          lineStyle: {
            color: 'rgba(0,0,0,0.1)'
          }
        },
        axisLabel: {
          color: '#666'
        },
        splitLine: {
          lineStyle: {
            color: 'rgba(0,0,0,0.04)'
          }
        }
      },
      {
        type: 'value',
        name: '金额',
        position: 'right',
        axisLine: {
          lineStyle: {
            color: 'rgba(0,0,0,0.1)'
          }
        },
        axisLabel: {
          color: '#666'
        },
        splitLine: {
          show: false
        }
      }
    ],
    series: [
      {
        name: '新增用户',
        type: 'line',
        smooth: true,
        data: usersData,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(24, 144, 255, 0.3)' },
            { offset: 1, color: 'rgba(24, 144, 255, 0.05)' }
          ])
        },
        lineStyle: {
          color: '#1890ff',
          width: 2
        },
        itemStyle: {
          color: '#1890ff'
        }
      },
      {
        name: '充值金额(百元)',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        data: rechargeData.map(v => Math.round(v / 100)),
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(82, 196, 26, 0.25)' },
            { offset: 1, color: 'rgba(82, 196, 26, 0.02)' }
          ])
        },
        lineStyle: {
          color: '#52c41a',
          width: 2
        },
        itemStyle: {
          color: '#52c41a'
        }
      }
    ]
  })
}

const goToPage = (path, openNotice = false) => {
  router.push(path)
}

const handleResize = () => {
  chartInstance?.resize()
}

onMounted(() => {
  initChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped lang="scss">
.dashboard {
  width: 100%;
}
</style>
