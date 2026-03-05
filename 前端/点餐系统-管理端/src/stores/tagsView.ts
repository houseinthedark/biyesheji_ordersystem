import { defineStore } from 'pinia'
import type { RouteLocationNormalized } from 'vue-router'

export interface TagView {
  name: string
  path: string
  fullPath: string
  title: string
  affix?: boolean
}

export const useTagsViewStore = defineStore('tagsView', {
  state: () => ({
    visitedViews: [] as TagView[],
  }),

  actions: {
    addView(route: RouteLocationNormalized) {
      if (!route.name || route.meta?.hideInTags) return
      const exists = this.visitedViews.some((v) => v.path === route.path)
      if (!exists) {
        this.visitedViews.push({
          name: route.name as string,
          path: route.path,
          fullPath: route.fullPath,
          title: (route.meta?.title as string) || '未命名',
          affix: route.meta?.affix as boolean,
        })
      }
    },

    removeView(path: string) {
      const index = this.visitedViews.findIndex((v) => v.path === path)
      if (index > -1 && !this.visitedViews[index].affix) {
        this.visitedViews.splice(index, 1)
      }
    },

    removeOthers(path: string) {
      this.visitedViews = this.visitedViews.filter((v) => v.affix || v.path === path)
    },

    removeAll() {
      this.visitedViews = this.visitedViews.filter((v) => v.affix)
    },
  },
})
