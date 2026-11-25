<template>
  <div class="dashboard">
    <!-- 统计卡片区 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :span="6" v-for="(item, index) in statCards" :key="index">
        <el-card shadow="hover" class="stat-card" :body-style="{ padding: '12px 16px' }">
          <div class="stat-box" :style="{ borderLeft: '4px solid ' + item.color }">
            <div class="stat-info">
              <div class="stat-value">{{ item.prefix ? item.prefix : '' }}{{ item.value }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
            <el-icon :size="32" :style="{ color: item.color }">
              <component :is="item.icon" />
            </el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区第一行：两个折线/柱状图 -->
    <el-row :gutter="12">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>费用趋势（近12个月）</span></template>
          <div ref="costTrendRef" class="chart-body"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>月度用车趋势</span></template>
          <div ref="monthlyRef" class="chart-body"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区第二行：四个饼图/柱状图 -->
    <el-row :gutter="12">
      <el-col :span="6">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>车辆状态分布</span></template>
          <div ref="vehicleStatusRef" class="chart-body"></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>费用类型占比</span></template>
          <div ref="costDistRef" class="chart-body"></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>部门用车排行</span></template>
          <div ref="deptUsageRef" class="chart-body"></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>违章类型统计</span></template>
          <div ref="violationRef" class="chart-body"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import {
  getStatistics, getCostTrend, getVehicleStatus,
  getCostDistribution, getDeptUsageRank, getViolationTypeStats,
  getMonthlyUsageTrend
} from '../../api/dashboard'

// 统计卡片数据
const statCards = reactive([
  { label: '车辆总数', value: 0, icon: 'Van', color: '#409EFF' },
  { label: '本月用车', value: 0, icon: 'Document', color: '#67C23A' },
  { label: '本月维修费用', value: 0, icon: 'SetUp', color: '#E6A23C', prefix: '¥' },
  { label: '本月违章罚款', value: 0, icon: 'Warning', color: '#F56C6C', prefix: '¥' }
])

// 图表DOM引用
const costTrendRef = ref(null)
const vehicleStatusRef = ref(null)
const costDistRef = ref(null)
const deptUsageRef = ref(null)
const violationRef = ref(null)
const monthlyRef = ref(null)

// 图表实例
let charts = []

onMounted(async () => {
  await loadStatistics()
  await nextTick()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
})

function handleResize() {
  charts.forEach(c => c.resize())
}

async function loadStatistics() {
  try {
    const res = await getStatistics()
    const d = res.data
    statCards[0].value = d.vehicleTotal || 0
    statCards[1].value = d.monthUsageCount || 0
    statCards[2].value = d.monthRepairCost || 0
    statCards[3].value = d.monthFineCost || 0
  } catch (e) {
    console.error(e)
  }
}

async function initCharts() {
  // 费用趋势
  try {
    const res = await getCostTrend()
    const list = res.data || []
    const months = list.map(item => item.month)
    const repairCostArr = list.map(item => item.repairCost)
    const insuranceCostArr = list.map(item => item.insuranceCost)
    const fineCostArr = list.map(item => item.fineCost)
    const chart1 = echarts.init(costTrendRef.value)
    charts.push(chart1)
    chart1.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['维修费用', '保险费用', '违章罚款'], top: 0, textStyle: { fontSize: 11 } },
      grid: { left: '3%', right: '3%', top: 30, bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: months, axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', name: '元', nameTextStyle: { fontSize: 10 }, axisLabel: { fontSize: 10 } },
      series: [
        { name: '维修费用', type: 'line', data: repairCostArr, smooth: true, symbol: 'none', itemStyle: { color: '#409EFF' } },
        { name: '保险费用', type: 'line', data: insuranceCostArr, smooth: true, symbol: 'none', itemStyle: { color: '#67C23A' } },
        { name: '违章罚款', type: 'line', data: fineCostArr, smooth: true, symbol: 'none', itemStyle: { color: '#F56C6C' } }
      ]
    })
  } catch (e) { console.error(e) }

  // 车辆状态分布
  try {
    const res = await getVehicleStatus()
    const chart2 = echarts.init(vehicleStatusRef.value)
    charts.push(chart2)
    chart2.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, textStyle: { fontSize: 10 } },
      series: [{
        type: 'pie',
        radius: ['30%', '60%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: false,
        label: { show: true, formatter: '{b}{c}辆', fontSize: 10 },
        data: res.data || [],
        color: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']
      }]
    })
  } catch (e) { console.error(e) }

  // 费用类型占比
  try {
    const res = await getCostDistribution()
    const chart3 = echarts.init(costDistRef.value)
    charts.push(chart3)
    chart3.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}元 ({d}%)' },
      legend: { bottom: 0, textStyle: { fontSize: 10 } },
      series: [{
        type: 'pie',
        radius: '55%',
        center: ['50%', '45%'],
        label: { fontSize: 10 },
        data: res.data || [],
        color: ['#409EFF', '#67C23A', '#F56C6C']
      }]
    })
  } catch (e) { console.error(e) }

  // 部门用车排行
  try {
    const res = await getDeptUsageRank()
    const list = res.data || []
    const depts = list.map(item => item.dept)
    const counts = list.map(item => item.count)
    const chart4 = echarts.init(deptUsageRef.value)
    charts.push(chart4)
    chart4.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', top: 10, bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: depts, axisLabel: { rotate: 30, fontSize: 10 } },
      yAxis: { type: 'value', name: '次', nameTextStyle: { fontSize: 10 }, axisLabel: { fontSize: 10 } },
      series: [{
        type: 'bar',
        data: counts,
        barMaxWidth: 24,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409EFF' },
            { offset: 1, color: '#79bbff' }
          ])
        }
      }]
    })
  } catch (e) { console.error(e) }

  // 违章类型统计
  try {
    const res = await getViolationTypeStats()
    const chart5 = echarts.init(violationRef.value)
    charts.push(chart5)
    chart5.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}次 ({d}%)' },
      legend: { bottom: 0, textStyle: { fontSize: 10 } },
      series: [{
        type: 'pie',
        radius: '55%',
        center: ['50%', '45%'],
        label: { fontSize: 10 },
        data: res.data || [],
        color: ['#F56C6C', '#E6A23C', '#409EFF', '#67C23A', '#909399']
      }]
    })
  } catch (e) { console.error(e) }

  // 月度用车趋势
  try {
    const res = await getMonthlyUsageTrend()
    const list = res.data || []
    const trendMonths = list.map(item => item.month)
    const trendCounts = list.map(item => item.count)
    const chart6 = echarts.init(monthlyRef.value)
    charts.push(chart6)
    chart6.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '3%', top: 10, bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: trendMonths, axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', name: '次', nameTextStyle: { fontSize: 10 }, axisLabel: { fontSize: 10 } },
      series: [{
        name: '用车次数',
        type: 'bar',
        data: trendCounts,
        barMaxWidth: 24,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#67C23A' },
            { offset: 1, color: '#95d475' }
          ])
        }
      }]
    })
  } catch (e) { console.error(e) }
}
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 92px);
  gap: 12px;
}
.stat-card {
  cursor: default;
}
.stat-box {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-left: 12px;
}
.stat-value {
  font-size: 22px;
  font-weight: bold;
  color: #303133;
}
.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
.chart-card {
  height: 100%;
}
.chart-card :deep(.el-card__header) {
  padding: 8px 16px;
  font-size: 13px;
}
.chart-card :deep(.el-card__body) {
  padding: 8px;
  height: calc(100% - 38px);
}
.chart-body {
  width: 100%;
  height: 100%;
}
.stat-row {
  flex-shrink: 0;
}
.el-row:not(.stat-row) {
  flex: 1;
  min-height: 0;
}
.el-row:not(.stat-row) > .el-col {
  height: 100%;
}
.el-row:not(.stat-row) > .el-col > .el-card {
  height: 100%;
}
</style>
