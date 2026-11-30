import { FormulaImplementationKey } from '../../domain/models/formula';

export const FORMULA_IMPLEMENTATIONS: readonly { key: FormulaImplementationKey; label: string }[] =
  [
    { key: 'SAVING_RATE_V1', label: 'Tỷ lệ tiết kiệm (SR)' },
    { key: 'DEFICIT_MONTH_RATE_V1', label: 'Tỷ lệ tháng chi vượt thu (DR)' },
    { key: 'RESERVE_MONTHS_V1', label: 'Số tháng dự phòng (RM)' },
    { key: 'ON_TIME_PAYMENT_RATE_V1', label: 'Thanh toán đúng hạn (OTR)' },
    { key: 'INCOME_VARIATION_COEFFICIENT_V1', label: 'Biến thiên thu nhập (CVI)' },
  ];
export function formulaImplementationLabel(key: string): string {
  return FORMULA_IMPLEMENTATIONS.find((item) => item.key === key)?.label ?? key;
}
