/**
 * @fileoverview 计数器状态管理 Store（Pinia 示例）
 *
 * 职责：
 * 这是一个 Pinia 的示例/模板 Store，展示了：
 * 1. Setup Store 语法（组合式 API 风格）的基本写法
 * 2. ref 定义的响应式状态和 computed 计算属性
 * 3. 同步 action 的定义方式
 *
 * 这是一个 vue + pinia 脚手架自带的示例文件，
 * 在实际项目中可作为新 Store 文件的参照模板。
 */

import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

/**
 * 计数器 Store
 *
 * 使用 Setup Store 语法：
 * - defineStore 第一个参数 'counter' 是 store 的唯一标识名
 * - 第二个参数是 Setup 函数，内部使用 Composition API
 * - 必须 return 需要暴露的状态和方法
 */
export const useCounterStore = defineStore('counter', () => {
  /**
   * 计数器当前值（响应式状态）
   * ref 包裹的原始类型，修改时通过 .value 访问
   */
  const count = ref(0)

  /**
   * 计算属性：返回 count 的两倍值
   *
   * computed 定义的计算属性是只读的（默认），
   * 当 count 变化时，doubleCount 会自动重新计算。
   * 这与 Vue 组件的 computed 行为完全一致。
   */
  const doubleCount = computed(() => count.value * 2)

  /**
   * 计数器加 1
   *
   * 这是一个同步 action，直接修改 count 的值。
   * 在 Pinia Setup Store 中，action 就是普通的函数，
   * 不需要使用特殊的 action() 包装器。
   */
  function increment() {
    count.value++
  }

  // Setup Store 必须 return 所有需要暴露的属性和方法
  return { count, doubleCount, increment }
})
