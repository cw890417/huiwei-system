/**
 * v-table-resize 指令 — 让 el-table 支持列宽拖拽调整
 *
 * 用法：<el-table v-table-resize ...>
 *
 * 关键点：Element Plus 的 header 和 body 是两张独立的 <table>，各有自己的
 * <colgroup>。拖拽时需同时更新：
 * 1. 所有 colgroup 中对应索引的 <col>
 * 2. 所有 thead 中对应索引的 <th>（含 fixed 列的独立表头）
 * 3. 所有 tbody 中对应索引的 <td>（含 fixed 列的独立表体）
 */
import type { Directive } from 'vue'

interface ResizeState {
  startX: number
  startWidth: number
  colIndex: number
  active: boolean
}

export const vTableResize: Directive<HTMLElement, void> = {
  mounted(el: HTMLElement) {
    const state: ResizeState = { startX: 0, startWidth: 0, colIndex: -1, active: false }

    /** 同时更新该列在所有 table 中的宽度 */
    const applyWidth = (widthPx: string) => {
      const idx = state.colIndex
      if (idx < 0) return

      // 更新所有 colgroup 中对应索引的 col
      el.querySelectorAll('colgroup').forEach(cg => {
        const col = cg.children[idx] as HTMLElement | undefined
        if (col) col.style.width = widthPx
      })

      // 更新所有 thead 中该列的 th（含 fixed 列的独立表头）
      el.querySelectorAll('.el-table__header-wrapper thead tr').forEach(row => {
        const th = row.children[idx] as HTMLElement | undefined
        if (th) th.style.width = widthPx
      })

      // 更新所有 tbody 中该列的 td（含 fixed 列的独立表体）
      el.querySelectorAll('.el-table__body-wrapper tbody tr').forEach(row => {
        const td = row.children[idx] as HTMLElement | undefined
        if (td) {
          td.style.width = widthPx
          td.style.maxWidth = widthPx
        }
      })
    }

    const onMouseMove = (e: MouseEvent) => {
      if (!state.active) return
      const diff = e.clientX - state.startX
      let newWidth = Math.max(50, state.startWidth + diff)

      // 计算右边界：防止右侧列被挤出可视区域
      const tableBody = el.querySelector('.el-table__body-wrapper') as HTMLElement | null
      const headerWrapper = el.querySelector('.el-table__header-wrapper')
      if (tableBody && headerWrapper) {
        const tableWidth = tableBody.clientWidth
        const allThs = headerWrapper.querySelectorAll('thead tr th')
        // 统计右侧各列的最小宽度（取其当前宽度和50px中的较小值作为底线）
        let rightMin = 0
        for (let i = state.colIndex + 1; i < allThs.length; i++) {
          const w = (allThs[i] as HTMLElement).getBoundingClientRect().width
          rightMin += Math.max(50, w)
        }
        // 当前列最大宽度 = 表格可视宽度 - 右侧列总宽度 - 20px 缓冲
        const maxWidth = tableWidth - rightMin - 20
        if (maxWidth > 50) {
          newWidth = Math.min(newWidth, maxWidth)
        }
      }

      newWidth = Math.max(50, newWidth)
      applyWidth(newWidth + 'px')
    }

    const onMouseUp = () => {
      state.active = false
      state.colIndex = -1
      document.body.style.cursor = ''
      document.body.style.userSelect = ''
    }

    const setupHandles = (headerWrapper: Element) => {
      const thRow = headerWrapper.querySelector('thead tr')
      if (!thRow) return
      const ths = thRow.querySelectorAll('th')

      ths.forEach((th: HTMLElement, index: number) => {
        if (th.querySelector('.col-resize-handle')) return

        const handle = document.createElement('div')
        handle.className = 'col-resize-handle'
        handle.style.cssText = [
          'position:absolute',
          'right:0',
          'top:0',
          'bottom:0',
          'width:10px',
          'cursor:col-resize',
          'z-index:10',
          'border-right:2px solid transparent',
          'transition:border-color .15s',
        ].join(';')

        handle.addEventListener('mouseenter', () => {
          if (!state.active) handle.style.borderRightColor = 'rgba(37,99,235,.3)'
        })
        handle.addEventListener('mouseleave', () => {
          if (!state.active) handle.style.borderRightColor = 'transparent'
        })

        handle.addEventListener('mousedown', (e: MouseEvent) => {
          e.preventDefault()
          e.stopPropagation()
          state.startX = e.clientX
          state.startWidth = th.getBoundingClientRect().width
          state.colIndex = index
          state.active = true
          document.body.style.cursor = 'col-resize'
          document.body.style.userSelect = 'none'
          handle.style.borderRightColor = 'rgba(37,99,235,.6)'
        })

        th.style.position = 'relative'
        th.appendChild(handle)
      })
    }

    const trySetup = (attempts: number) => {
      const headerWrapper =
        el.querySelector(':scope > .el-table__inner-wrapper > .el-table__header-wrapper') ||
        el.querySelector('.el-table__header-wrapper')
      if (headerWrapper) {
        setupHandles(headerWrapper)
        return
      }
      if (attempts < 10) setTimeout(() => trySetup(attempts + 1), 50)
    }

    setTimeout(() => trySetup(0), 0)

    document.addEventListener('mousemove', onMouseMove)
    document.addEventListener('mouseup', onMouseUp)
    ;(el as any).__resizeCleanup = () => {
      document.removeEventListener('mousemove', onMouseMove)
      document.removeEventListener('mouseup', onMouseUp)
    }
  },

  unmounted(el: HTMLElement) {
    ;(el as any).__resizeCleanup?.()
  },
}
