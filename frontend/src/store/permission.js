import { defineStore } from 'pinia'

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    dynamicRoutes: []
  }),
  actions: {
    setDynamicRoutes(routes) {
      this.dynamicRoutes = routes
    }
  }
})