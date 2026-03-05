import type { RouteRecordRaw } from 'vue-router'
import DefaultLayout from '@/layouts/DefaultLayout.vue'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true },
  },
  {
    path: '/',
    component: DefaultLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'Odometer', affix: true },
      },
    ],
  },
  // 订单管理
  {
    path: '/order',
    component: DefaultLayout,
    redirect: '/order/list',
    meta: { title: '订单管理', icon: 'List' },
    children: [
      {
        path: 'list',
        name: 'OrderList',
        component: () => import('@/views/order/list.vue'),
        meta: { title: '订单列表' },
      },
      {
        path: 'review',
        name: 'ReviewList',
        component: () => import('@/views/order/review.vue'),
        meta: { title: '评价管理' },
      },
    ],
  },
  // 商品与菜单
  {
    path: '/product',
    component: DefaultLayout,
    redirect: '/product/category',
    meta: { title: '商品菜单', icon: 'Dish' },
    children: [
      {
        path: 'category',
        name: 'ProductCategory',
        component: () => import('@/views/product/category.vue'),
        meta: { title: '分类管理' },
      },
      {
        path: 'list',
        name: 'ProductList',
        component: () => import('@/views/product/list.vue'),
        meta: { title: '菜品管理' },
      },
    ],
  },
  // 会员与CRM
  {
    path: '/member',
    component: DefaultLayout,
    redirect: '/member/list',
    meta: { title: '会员管理', icon: 'User' },
    children: [
      {
        path: 'list',
        name: 'MemberList',
        component: () => import('@/views/member/list.vue'),
        meta: { title: '会员列表' },
      },
      // 等级在系统设计阶段已固定，管理端不再提供配置入口
      {
        path: 'privilege',
        name: 'MemberPrivilege',
        component: () => import('@/views/member/privilege.vue'),
        meta: { title: '权益库' },
      },
      {
        path: 'wallet',
        name: 'MemberWallet',
        component: () => import('@/views/member/wallet.vue'),
        meta: { title: '储值规则' },
      },
      {
        path: 'task',
        name: 'MemberTask',
        component: () => import('@/views/member/task.vue'),
        meta: { title: '任务管理' },
      },
    ],
  },
  // 营销中心
  {
    path: '/marketing',
    component: DefaultLayout,
    redirect: '/marketing/campaign',
    meta: { title: '营销中心', icon: 'Present' },
    children: [
      {
        path: 'campaign',
        name: 'CampaignManage',
        component: () => import('@/views/marketing/campaign.vue'),
        meta: { title: '活动管理' },
      },
      {
        path: 'coupon',
        name: 'CouponManage',
        component: () => import('@/views/marketing/coupon.vue'),
        meta: { title: '优惠券管理' },
      },
      {
        path: 'points-mall',
        name: 'PointsMall',
        component: () => import('@/views/marketing/points-mall.vue'),
        meta: { title: '积分商城' },
      },
      {
        path: 'checkin',
        name: 'CheckinConfig',
        component: () => import('@/views/marketing/checkin.vue'),
        meta: { title: '签到配置' },
      },
      {
        path: 'wheel',
        name: 'WheelConfig',
        component: () => import('@/views/marketing/wheel.vue'),
        meta: { title: '大转盘' },
      },
      {
        path: 'referral',
        name: 'ReferralConfig',
        component: () => import('@/views/marketing/referral.vue'),
        meta: { title: '邀请裂变' },
      },
    ],
  },
  // 内容与反馈
  {
    path: '/content',
    component: DefaultLayout,
    redirect: '/content/banner',
    meta: { title: '内容管理', icon: 'PictureFilled' },
    children: [
      {
        path: 'banner',
        name: 'BannerManage',
        component: () => import('@/views/content/banner.vue'),
        meta: { title: '装修管理' },
      },
      {
        path: 'feedback',
        name: 'FeedbackManage',
        component: () => import('@/views/content/feedback.vue'),
        meta: { title: '意见反馈' },
      },
      {
        path: 'agreement',
        name: 'AgreementManage',
        component: () => import('@/views/content/agreement.vue'),
        meta: { title: '协议管理' },
      },
    ],
  },
  // 系统设置
  {
    path: '/system',
    component: DefaultLayout,
    redirect: '/system/store',
    meta: { title: '系统设置', icon: 'Setting' },
    children: [
      {
        path: 'store',
        name: 'StoreSettings',
        component: () => import('@/views/system/store.vue'),
        meta: { title: '门店设置' },
      },
      {
        path: 'admin',
        name: 'AdminManage',
        component: () => import('@/views/system/admin.vue'),
        meta: { title: '管理员' },
      },
      {
        path: 'role',
        name: 'RoleManage',
        component: () => import('@/views/system/role.vue'),
        meta: { title: '角色管理' },
      },
    ],
  },
  // 404
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404', hidden: true },
  },
]

export default routes
