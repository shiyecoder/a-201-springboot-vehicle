import { defineStore } from 'pinia'
import request from '../utils/request'

export const useUserStore = defineStore('user', {
  state: () => {
    let userInfo = {}
    let menus = []
    try { userInfo = JSON.parse(localStorage.getItem('userInfo')) || {} } catch (e) { /* ignore */ }
    try { menus = JSON.parse(localStorage.getItem('menus')) || [] } catch (e) { /* ignore */ }
    return {
      token: localStorage.getItem('token') || '',
      userInfo,
      menus
    }
  },
  actions: {
    /** 登录 */
    async login(loginForm) {
      const res = await request.post('/auth/login', loginForm)
      const { token, ...userInfo } = res.data
      this.token = token
      this.userInfo = userInfo
      localStorage.setItem('token', token)
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
      await this.getUserMenus()
      return res
    },
    /** 获取当前用户信息 */
    async getCurrentUser() {
      const res = await request.get('/sys/user/current')
      this.userInfo = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      return res.data
    },
    /** 获取用户菜单 */
    async getUserMenus() {
      const res = await request.get('/sys/menu/userTree')
      this.menus = res.data
      localStorage.setItem('menus', JSON.stringify(res.data))
      return res.data
    },
    /** 退出登录 */
    logout() {
      this.token = ''
      this.userInfo = {}
      this.menus = []
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('menus')
    },
    /** 更新头像 */
    updateAvatar(avatar) {
      this.userInfo.avatar = avatar
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    }
  }
})
