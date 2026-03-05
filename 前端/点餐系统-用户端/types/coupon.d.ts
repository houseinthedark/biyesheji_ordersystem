export type CouponStatus = 'can_claim' | 'claimed' | 'fully_claimed' | 'expired';
export type CouponType = 'cash' | 'discount' | 'item'; // 满减 | 折扣 | 兑换

/** 优惠券对象 */
export interface Coupon {
  id: string;
  type: CouponType;
  title: string;          // 显示标题，如 "全场通用券"
  subTitle: string;       // 门槛描述，如 "满100元可用"
  value: number;          // 面额 (如 10) 或 折扣率 (如 0.85)
  description?: string;   // 详细规则
  startTime: string;      // 有效期开始
  endTime: string;        // 有效期结束
  status: CouponStatus;
  percentageClaimed?: number; // 已抢进度 (0-100)，用于制造紧迫感
  limitPerUser: number;   // 每人限领张数
}

/** 分类 Tab */
export interface CouponCategory {
  id: string;
  name: string; // "外卖", "堂食", "夜宵"
  key: string;  // Filtering key
}

