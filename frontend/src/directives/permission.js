import { useUserStore } from '@/store/user'

export const permissionDirective = {
  mounted(el, binding) {
    const userStore = useUserStore()
    const requiredRoles = binding.value
    if (requiredRoles && !requiredRoles.some((role) => userStore.roles.includes(role))) {
      el.parentNode && el.parentNode.removeChild(el)
    }
  }
}

export default permissionDirective