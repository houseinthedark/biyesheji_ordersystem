/** 钱包基础信息 */
export interface WalletInfo {
  balance: number;         // 当前余额 (如 120.50)
  totalRecharged: number;  // 累计充值 (用于展示尊贵感)
  currency: string;        // 'CNY'
}

/** 充值选项 */
export interface TopUpOption {
  id: string;
  amount: number;      // 实际支付金额
  bonus: number;       // 赠送金额
  tag?: string;        // 营销标签: "Most Popular", "Best Value"
  isCustom?: boolean;  // 是否为自定义输入项
}

/** 交易记录 */
export interface TransactionRecord {
  id: string;
  type: 'recharge' | 'expense' | 'refund';
  title: string;       // "余额充值", "点餐消费-太古里店"
  amount: number;      // +300 或 -58
  time: string;
  status: 'success' | 'failed';
}

