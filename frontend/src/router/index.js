import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'Odometer' }
      },
      // 车辆管理
      {
        path: 'vehicle',
        name: 'Vehicle',
        component: () => import('../views/vehicle/index.vue'),
        meta: { title: '车辆管理', icon: 'Van' }
      },
      // 驾驶员管理
      {
        path: 'driver',
        name: 'Driver',
        component: () => import('../views/driver/index.vue'),
        meta: { title: '驾驶员管理', icon: 'User' }
      },
      // 用车申请
      {
        path: 'apply',
        name: 'Apply',
        component: () => import('../views/apply/index.vue'),
        meta: { title: '用车申请', icon: 'Document' }
      },
      // 用车审批
      {
        path: 'approve',
        name: 'Approve',
        component: () => import('../views/approve/index.vue'),
        meta: { title: '用车审批', icon: 'Checked' }
      },
      // 维修管理
      {
        path: 'repair',
        name: 'Repair',
        component: () => import('../views/repair/index.vue'),
        meta: { title: '维修管理', icon: 'SetUp' }
      },
      // 违章管理
      {
        path: 'violation',
        name: 'Violation',
        component: () => import('../views/violation/index.vue'),
        meta: { title: '违章管理', icon: 'Warning' }
      },
      // 保险管理
      {
        path: 'insurance',
        name: 'Insurance',
        component: () => import('../views/insurance/index.vue'),
        meta: { title: '保险管理', icon: 'Umbrella' }
      },
      // 年检管理
      {
        path: 'inspection',
        name: 'Inspection',
        component: () => import('../views/inspection/index.vue'),
        meta: { title: '年检管理', icon: 'Calendar' }
      },
      // 系统管理
      {
        path: 'sys/user',
        name: 'SysUser',
        component: () => import('../views/sys/user/index.vue'),
        meta: { title: '用户管理', icon: 'UserFilled' }
      },
      {
        path: 'sys/role',
        name: 'SysRole',
        component: () => import('../views/sys/role/index.vue'),
        meta: { title: '角色管理', icon: 'Lock' }
      },
      {
        path: 'sys/menu',
        name: 'SysMenu',
        component: () => import('../views/sys/menu/index.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      },
      {
        path: 'sys/dict',
        name: 'SysDict',
        component: () => import('../views/sys/dict/index.vue'),
        meta: { title: '字典管理', icon: 'Collection' }
      },
      {
        path: 'sys/log',
        name: 'SysLog',
        component: () => import('../views/sys/log/index.vue'),
        meta: { title: '操作日志', icon: 'Tickets' }
      },
      {
        path: 'sys/notice',
        name: 'SysNotice',
        component: () => import('../views/sys/notice/index.vue'),
        meta: { title: '系统公告', icon: 'Bell' }
      },
      // 个人中心
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'Avatar' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const whiteList = ['/dashboard', '/profile']

function extractMenuPaths(menus) {
  const paths = []
  for (const menu of menus) {
    if (menu.path) paths.push(menu.path)
    if (menu.children && menu.children.length) {
      paths.push(...extractMenuPaths(menu.children))
    }
  }
  return paths
}

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 车辆管理信息系统` : '车辆管理信息系统'
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    let menus = JSON.parse(localStorage.getItem('menus') || '[]')
    if (menus.length === 0) {
      try {
        const { useUserStore } = await import('../store/user')
        const userStore = useUserStore()
        await userStore.getUserMenus()
        menus = JSON.parse(localStorage.getItem('menus') || '[]')
      } catch (e) {
        console.error('加载菜单失败', e)
      }
    }
    const targetPath = '/' + to.path.replace(/^\//, '')
    if (whiteList.includes(targetPath)) {
      next()
    } else {
      const allowedPaths = extractMenuPaths(menus)
      const hasAccess = allowedPaths.some(p => targetPath === p || targetPath.startsWith(p + '/'))
      if (hasAccess) {
        next()
      } else {
        next('/dashboard')
      }
    }
  }
})

export default router
