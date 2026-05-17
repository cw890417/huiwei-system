<!--
  DashboardView.vue - 工作台仪表盘
  Soybean Admin 风格：统计卡片网格 + 快捷操作入口
-->
<template>
  <div class="page-content">
    <!-- 统计卡片网格 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-card__icon" :style="{ background: stat.bg, color: stat.color }">
          <el-icon :size="24"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-card__info">
          <span class="stat-card__label">{{ stat.label }}</span>
          <span class="stat-card__value">{{ stat.loading ? '...' : stat.value }}</span>
        </div>
      </div>
    </div>

    <!-- 快捷操作入口 -->
    <div class="card">
      <h2 class="quick-title">快捷操作</h2>
      <div class="quick-grid">
        <router-link v-for="q in quicks" :key="q.path" :to="q.path" class="quick-item">
          <el-icon :size="20"><component :is="q.icon" /></el-icon>
          <span>{{ q.label }}</span>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, onMounted } from 'vue'
import { UserFilled, GoodsFilled, OfficeBuilding, Collection, ShoppingCart, Box, Van, Money } from '@element-plus/icons-vue'
import { leaderApi } from '@/api/leader'
import { productApi } from '@/api/product'
import { tenantApi } from '@/api/tenant'
import { dictApi } from '@/api/dict'

/** 统计数据项 */
interface StatItem {
  label: string
  value: number
  icon: any
  bg: string
  color: string
  loading: boolean
}

/** 统计卡片配置 */
const stats = reactive<StatItem[]>([
  { label: '团长总数', value: 0, icon: UserFilled, bg: '#f0f0ff', color: '#646cff', loading: true },
  { label: '商品总数', value: 0, icon: GoodsFilled, bg: '#f0fdf4', color: '#16a34a', loading: true },
  { label: '公司总数', value: 0, icon: OfficeBuilding, bg: '#eff6ff', color: '#3b82f6', loading: true },
  { label: '码值总数', value: 0, icon: Collection, bg: '#fffbeb', color: '#f59e0b', loading: true }
])

/** 快捷操作入口 */
const quicks = [
  { label: '团长管理', path: '/leaders', icon: UserFilled },
  { label: '商品管理', path: '/products', icon: GoodsFilled },
  { label: '订单处理', path: '/orders', icon: ShoppingCart },
  { label: '库存管理', path: '/inventory', icon: Box },
  { label: '打包清单', path: '/packing', icon: Collection },
  { label: '物流配送', path: '/shipping', icon: Van },
  { label: '财务中心', path: '/finance', icon: Money },
  { label: '码值管理', path: '/system/dict', icon: Collection }
]

onMounted(async () => {
  try {
    const [leaderRes, productRes, tenantRes, dictRes] = await Promise.all([
      leaderApi.list({ page: 1, size: 1 }),
      productApi.list({ page: 1, size: 1 }),
      tenantApi.list({ page: 1, size: 1 }),
      dictApi.listAll()
    ])
    stats[0]!.value = (leaderRes as any).total ?? 0
    stats[1]!.value = (productRes as any).total ?? 0
    stats[2]!.value = (tenantRes as any).total ?? 0
    stats[3]!.value = Array.isArray(dictRes) ? dictRes.length : 0
  } catch {
    // 接口报错保持显示 0
  } finally {
    stats.forEach(s => { s.loading = false })
  }
})
</script>

<style scoped>
/* ===== 统计卡片网格 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: #ffffff;
  border-radius: 8px;
  padding: 20px;
  border: 1px solid #e8eaed;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  display: flex;
  align-items: center;
  gap: 16px;
  transition: box-shadow 0.2s ease;
}

.stat-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.stat-card__icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-card__info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-card__label {
  font-size: 13px;
  color: #6b7280;
}

.stat-card__value {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
  line-height: 1.2;
}

/* ===== 快捷操作 ===== */
.quick-title {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
  margin-bottom: 16px;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.quick-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid #e8eaed;
  color: #374151;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.15s ease;
}

.quick-item:hover {
  border-color: #646cff;
  color: #646cff;
  background: #f0f0ff;
}
</style>
