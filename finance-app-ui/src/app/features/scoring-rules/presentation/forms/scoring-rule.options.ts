import { ScoringRuleType } from '../../domain/models/scoring-rule';

export function ruleTypeLabel(type: ScoringRuleType): string {
  switch (type) {
    case 'LINEAR_INTERPOLATION':
      return 'Nội suy tuyến tính';
    case 'WEIGHTED_MEAN':
      return 'Kết hợp điểm theo tỷ lệ';
    case 'SINGLE_INDICATOR':
      return 'Lấy điểm một đặc trưng';
  }
}
