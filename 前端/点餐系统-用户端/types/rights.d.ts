/** 权益详情 */
export interface RightDetail {
  id: string;
  icon: string;
  title: string;       // e.g., "全场88折"
  summary: string;     // e.g., "每日一单"
  fullDescription: string; // 详细规则文本
  unlockLevel: number; // 需要达到的等级
}

/** 等级配置 */
export interface TierConfig {
  level: number;
  name: string;        // "青铜", "白银", "黄金"
  colorTheme: string;  // CSS class or hex code
  rights: RightDetail[]; // 该等级包含的所有权益
}

