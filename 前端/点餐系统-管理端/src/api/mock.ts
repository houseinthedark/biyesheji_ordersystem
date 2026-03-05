// Mock 数据 - 用于前端展示，不连接后端时使用

// 是否启用 Mock 模式（对接真实后端时设为 false）
export const MOCK_MODE = false

// 模拟延迟
const delay = (ms = 500) => new Promise(resolve => setTimeout(resolve, ms))

// ========== 仪表盘 Mock ==========
export const mockDashboardOverview = {
  todayRevenue: 12850.50,
  yesterdayRevenue: 11200.00,
  revenueChangeRate: 14.7,
  todayOrders: 156,
  deliveryOrders: 89,
  dineInOrders: 67,
  newMembers: 23,
  activeMembers: 1245,
  pendingRefunds: 3,
  lowStockAlerts: 5,
  newComplaints: 2,
}

export const mockRevenueChart = {
  dates: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
  revenues: [2800, 3200, 2900, 3800, 4200, 5100, 4600],
  orders: [45, 52, 48, 63, 71, 86, 78],
}

// ========== 订单 Mock ==========
export const mockOrders = [
  {
    id: '1',
    orderNo: 'ORD20250218001',
    userId: 'u1',
    userName: '张三',
    userPhone: '138****8888',
    type: 'dine_in',
    status: 'completed',
    items: [
      { productId: 'p1', productName: '干煸芸豆', productImage: '', spec: '', quantity: 1, price: 16 },
      { productId: 'p2', productName: '米饭', productImage: '', spec: '', quantity: 2, price: 2.5 },
    ],
    totalAmount: 21,
    discountAmount: 0,
    payAmount: 21,
    address: '私房菜（万达广场店）',
    tableNo: 'A12',
    remark: '不要辣',
    createdAt: '2025-02-18 12:30:00',
    paidAt: '2025-02-18 12:31:00',
    completedAt: '2025-02-18 12:45:00',
  },
  {
    id: '2',
    orderNo: 'ORD20250218002',
    userId: 'u2',
    userName: '李四',
    userPhone: '139****9999',
    type: 'delivery',
    status: 'preparing',
    items: [
      { productId: 'p3', productName: '糖醋里脊', productImage: '', spec: '中辣', quantity: 1, price: 28 },
      { productId: 'p4', productName: '西红柿炒鸡蛋', productImage: '', spec: '', quantity: 1, price: 14 },
    ],
    totalAmount: 42,
    discountAmount: 5,
    payAmount: 37,
    couponName: '满30减5',
    address: '北京市朝阳区万豪公馆7号楼1单元1201',
    remark: '',
    createdAt: '2025-02-18 13:15:00',
    paidAt: '2025-02-18 13:16:00',
  },
  {
    id: '3',
    orderNo: 'ORD20250218003',
    userId: 'u3',
    userName: '王五',
    userPhone: '137****7777',
    type: 'takeaway',
    status: 'paid',
    items: [
      { productId: 'p5', productName: '宫保鸡丁', productImage: '', spec: '微辣', quantity: 2, price: 32 },
    ],
    totalAmount: 64,
    discountAmount: 0,
    payAmount: 64,
    remark: '打包',
    createdAt: '2025-02-18 14:20:00',
    paidAt: '2025-02-18 14:21:00',
  },
]

export const mockReviews = [
  {
    id: 'r1',
    orderId: '1',
    orderNo: 'ORD20250218001',
    userId: 'u1',
    userName: '张三',
    userAvatar: '',
    rating: 5,
    tags: ['味道赞', '送餐快'],
    content: '菜品很好吃，服务也很周到！',
    images: [],
    reply: '感谢您的支持，我们会继续努力！',
    isFeatured: true,
    createdAt: '2025-02-18 13:00:00',
  },
  {
    id: 'r2',
    orderId: '2',
    orderNo: 'ORD20250218002',
    userId: 'u2',
    userName: '李四',
    userAvatar: '',
    rating: 4,
    tags: ['味道赞'],
    content: '还不错，就是配送稍微慢了点',
    images: [],
    isFeatured: false,
    createdAt: '2025-02-18 14:00:00',
  },
]

// ========== 商品分类 Mock ==========
export const mockCategories = [
  { id: 'c1', name: '热销', icon: '', sort: 1, isActive: true, productCount: 12 },
  { id: 'c2', name: '折扣', icon: '', sort: 2, isActive: true, productCount: 8 },
  { id: 'c3', name: '主食', icon: '', sort: 3, isActive: true, productCount: 5 },
  { id: 'c4', name: '饮品', icon: '', sort: 4, isActive: true, productCount: 6 },
]

// ========== 商品 Mock ==========
export const mockProducts = [
  {
    id: 'p1',
    categoryId: 'c1',
    categoryName: '热销',
    name: '干煸芸豆',
    image: '',
    images: [],
    description: '芸豆+麻椒+老干妈+芝麻+辣椒',
    originalPrice: 18,
    currentPrice: 16,
    memberPrices: [
      { level: 1, levelName: '青铜 Lv1', discount: 1 },
      { level: 2, levelName: '黄金 Lv2', discount: 0.9 },
      { level: 3, levelName: '黑金 Lv3', discount: 0.88 },
    ],
    specs: [{ name: '辣度', options: ['微辣', '中辣', '重辣'] }],
    extras: [],
    stock: 999,
    sales: 256,
    isActive: true,
    sort: 1,
    createdAt: '2025-01-01 00:00:00',
  },
  {
    id: 'p2',
    categoryId: 'c3',
    categoryName: '主食',
    name: '米饭',
    image: '',
    images: [],
    description: '五常大米+水',
    originalPrice: 2.5,
    currentPrice: 2.5,
    memberPrices: [
      { level: 1, levelName: '青铜 Lv1', discount: 1 },
      { level: 2, levelName: '黄金 Lv2', discount: 1 },
      { level: 3, levelName: '黑金 Lv3', discount: 1 },
    ],
    specs: [],
    extras: [],
    stock: 999,
    sales: 1024,
    isActive: true,
    sort: 1,
    createdAt: '2025-01-01 00:00:00',
  },
]

// ========== 会员 Mock ==========
export const mockMembers = [
  {
    id: 'm1',
    avatarUrl: '',
    nickname: '张三',
    phone: '138****8888',
    level: 2,
    levelName: '黄金',
    currentExp: 777,
    nextLevelExp: 1000,
    points: 888,
    balance: 128.50,
    totalRecharge: 500,
    totalSpent: 371.50,
    isBanned: false,
    birthday: '1990-05-15',
    createdAt: '2024-01-15 10:00:00',
  },
  {
    id: 'm2',
    avatarUrl: '',
    nickname: '李四',
    phone: '139****9999',
    level: 1,
    levelName: '青铜',
    currentExp: 150,
    nextLevelExp: 500,
    points: 200,
    balance: 50.00,
    totalRecharge: 200,
    totalSpent: 150,
    isBanned: false,
    createdAt: '2025-01-20 14:30:00',
  },
]

export const mockLevelConfigs = [
  {
    id: 'l1',
    level: 1,
    name: '青铜',
    requiredExp: 0,
    cardBgImage: '',
    privileges: ['基础折扣'],
  },
  {
    id: 'l2',
    level: 2,
    name: '黄金',
    requiredExp: 500,
    cardBgImage: '',
    privileges: ['9折优惠', '免配送费'],
  },
  {
    id: 'l3',
    level: 3,
    name: '黑金',
    requiredExp: 1000,
    cardBgImage: '',
    privileges: ['88折优惠', '免配送费', '生日礼包'],
  },
]

export const mockPrivileges = [
  {
    id: 'pr1',
    name: '免配送费',
    icon: '',
    type: 'service',
    description: '所有订单免配送费',
    detailText: '会员等级达到黄金及以上即可享受免配送费权益',
    isActive: true,
  },
  {
    id: 'pr2',
    name: '9折优惠',
    icon: '',
    type: 'discount',
    description: '黄金会员专享9折',
    detailText: '黄金会员下单享受9折优惠，部分商品除外',
    relatedDiscount: 0.9,
    isActive: true,
  },
]

export const mockRechargePackages = [
  {
    id: 'rp1',
    payAmount: 100,
    actualAmount: 110,
    giftAmount: 10,
    tag: '热销',
    isActive: true,
    sort: 1,
  },
  {
    id: 'rp2',
    payAmount: 300,
    actualAmount: 350,
    giftAmount: 50,
    tag: '店长推荐',
    isActive: true,
    sort: 2,
  },
  {
    id: 'rp3',
    payAmount: 500,
    actualAmount: 600,
    giftAmount: 100,
    tag: '',
    isActive: true,
    sort: 3,
  },
]

export const mockTasks = [
  {
    id: 't1',
    name: '完善个人资料',
    type: 'profile',
    rewardPoints: 20,
    description: '完善生日、性别等信息',
    jumpUrl: '/pages/my/profile',
    isActive: true,
    dailyLimit: 1,
  },
  {
    id: 't2',
    name: '邀请好友',
    type: 'invite',
    rewardPoints: 50,
    description: '邀请好友注册并下单',
    jumpUrl: '/pages/activity/index',
    isActive: true,
    dailyLimit: 10,
  },
]

// ========== 优惠券 Mock ==========
export const mockCoupons = [
  {
    id: 'cp1',
    name: '全场通用立减券',
    type: 'cash',
    value: 10,
    minSpend: 30,
    validType: 'days',
    validDays: 7,
    totalCount: 1000,
    claimedCount: 850,
    usedCount: 320,
    channels: ['coupon_center', 'new_user'],
    isActive: true,
    createdAt: '2025-02-01 00:00:00',
  },
  {
    id: 'cp2',
    name: '周末堂食折扣券',
    type: 'discount',
    value: 0.85,
    minSpend: 100,
    validType: 'range',
    startDate: '2025-02-20',
    endDate: '2025-02-23',
    totalCount: 500,
    claimedCount: 300,
    usedCount: 150,
    channels: ['coupon_center'],
    isActive: true,
    createdAt: '2025-02-15 00:00:00',
  },
]

// ========== 积分商城 Mock ==========
export const mockPointsProducts = [
  {
    id: 'pp1',
    name: '10元优惠券',
    image: '',
    type: 'coupon',
    relatedCouponId: 'cp1',
    pointsPrice: 100,
    cashPrice: 0,
    originalPrice: 10,
    stock: 999,
    limitPerUser: 1,
    isActive: true,
    createdAt: '2025-01-01 00:00:00',
  },
]

// ========== Banner Mock ==========
export const mockBanners = [
  {
    id: 'b1',
    title: '春季新品上市',
    image: '',
    position: 'home',
    jumpUrl: '/pages/menu/menu',
    sort: 1,
    isActive: true,
    createdAt: '2025-02-01 00:00:00',
  },
]

// ========== 反馈 Mock ==========
export const mockFeedbacks = [
  {
    id: 'fb1',
    userId: 'u1',
    userName: '张三',
    userPhone: '138****8888',
    type: 'food',
    content: '菜品味道很好，就是希望可以增加一些新菜品',
    images: [],
    status: 'pending',
    createdAt: '2025-02-18 10:00:00',
  },
]

// ========== 管理员 Mock ==========
export const mockAdmins = [
  {
    id: 'a1',
    username: 'admin',
    nickname: '管理员',
    avatar: '',
    phone: '138****0000',
    roleId: 'r1',
    roleName: '超级管理员',
    isActive: true,
    lastLoginAt: '2025-02-18 09:00:00',
    createdAt: '2024-01-01 00:00:00',
  },
]

export const mockRoles = [
  {
    id: 'r1',
    name: '超级管理员',
    code: 'admin',
    description: '拥有所有权限',
    permissions: ['*'],
    createdAt: '2024-01-01 00:00:00',
  },
  {
    id: 'r2',
    name: '店长',
    code: 'owner',
    description: '门店管理权限',
    permissions: ['order:*', 'product:*', 'member:*'],
    createdAt: '2024-01-01 00:00:00',
  },
]

// ========== 活动 Mock ==========
export const mockCampaigns = [
  {
    id: 'c1',
    title: '【新品尝鲜】点评送可乐',
    subtitle: '任点一款新品并完成评价，即送冰爽可乐一杯',
    coverImage: '/static/activity/campaign-1.jpg',
    type: 'new_product' as const,
    startTime: '2025-02-10 00:00:00',
    endTime: '2025-03-10 23:59:59',
    status: 'ongoing' as const,
    rules: [
      { description: '点任意一款标记「新品」的菜品', minSpend: 0, timeRange: '', applicableDays: [] },
      { description: '完成一条图文评价（≥10字+1张图）', minSpend: 0, timeRange: '', applicableDays: [] },
    ],
    reward: {
      type: 'gift_product' as const,
      giftProductId: 'p10',
      giftProductName: '可口可乐 330ml',
      description: '赠送可口可乐一杯',
    },
    targetScope: 'category' as const,
    targetIds: ['c1'],
    tag: '火热',
    sort: 1,
    isActive: true,
    participantCount: 328,
    pageViews: 1560,
    createdAt: '2025-02-09 10:00:00',
    updatedAt: '2025-02-18 08:00:00',
  },
  {
    id: 'c2',
    title: '【夜宵档】22:00 后下单 8.8 折',
    subtitle: '夜宵时间到，叫上朋友一起吃宵夜',
    coverImage: '/static/activity/campaign-2.jpg',
    type: 'discount' as const,
    startTime: '2025-02-01 00:00:00',
    endTime: '2025-03-31 23:59:59',
    status: 'ongoing' as const,
    rules: [
      { description: '每日 22:00 ~ 次日 06:00 下单即享', minSpend: 0, timeRange: '22:00-06:00', applicableDays: [] },
    ],
    reward: {
      type: 'discount_rate' as const,
      discountRate: 0.88,
      description: '全场 8.8 折',
    },
    targetScope: 'all' as const,
    targetIds: [],
    tag: '夜宵',
    sort: 2,
    isActive: true,
    participantCount: 1024,
    pageViews: 4580,
    createdAt: '2025-01-30 14:00:00',
    updatedAt: '2025-02-18 08:00:00',
  },
  {
    id: 'c3',
    title: '【周末家庭餐】3-4 人套餐立减 30 元',
    subtitle: '周末聚餐不犯愁，家庭套餐更实惠',
    coverImage: '/static/activity/campaign-3.jpg',
    type: 'package' as const,
    startTime: '2025-03-01 00:00:00',
    endTime: '2025-04-30 23:59:59',
    status: 'upcoming' as const,
    rules: [
      { description: '每周六、日点 3-4 人套餐可用', minSpend: 100, timeRange: '', applicableDays: [6, 7] },
    ],
    reward: {
      type: 'coupon' as const,
      couponId: 'cp1',
      description: '立减 30 元',
    },
    targetScope: 'product' as const,
    targetIds: ['p1', 'p2'],
    tag: '限时',
    sort: 3,
    isActive: true,
    participantCount: 0,
    pageViews: 220,
    createdAt: '2025-02-15 09:00:00',
    updatedAt: '2025-02-18 08:00:00',
  },
  {
    id: 'c4',
    title: '【开学季】学生证享 7 折',
    subtitle: '出示学生证，堂食 7 折优惠',
    coverImage: '/static/activity/campaign-4.jpg',
    type: 'discount' as const,
    startTime: '2025-01-01 00:00:00',
    endTime: '2025-02-01 23:59:59',
    status: 'ended' as const,
    rules: [
      { description: '堂食出示有效学生证即可', minSpend: 0, timeRange: '', applicableDays: [] },
    ],
    reward: {
      type: 'discount_rate' as const,
      discountRate: 0.7,
      description: '堂食 7 折',
    },
    targetScope: 'all' as const,
    targetIds: [],
    tag: '学生',
    sort: 10,
    isActive: false,
    participantCount: 560,
    pageViews: 3200,
    createdAt: '2024-12-25 10:00:00',
    updatedAt: '2025-02-01 23:59:59',
  },
]

// ========== Mock 工具函数 ==========
export async function mockRequest<T>(data: T, ms = 500): Promise<T> {
  await delay(ms)
  return Promise.resolve(data)
}

export function mockPageResult<T>(list: T[], total = list.length, page = 1, pageSize = 10) {
  return {
    list: list.slice((page - 1) * pageSize, page * pageSize),
    total,
    page,
    pageSize,
  }
}
