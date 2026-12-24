import { FormulaImplementationKey } from './formula';

export interface FormulaTemplateVariable {
  readonly name: string;
  readonly label: string;
  readonly description: string;
  readonly type: 'number' | 'integer';
  readonly minimum?: number;
  readonly exclusiveMinimum?: number;
}

export interface FormulaTemplate {
  readonly key: FormulaImplementationKey;
  readonly code: string;
  readonly label: string;
  readonly expression: string;
  readonly description: string;
  readonly unit: 'PERCENT' | 'MONTH';
  readonly variables: readonly FormulaTemplateVariable[];
}

export const FORMULA_TEMPLATES: readonly FormulaTemplate[] = [
  {
    key: 'SAVING_RATE_V1',
    code: 'SR',
    label: 'Tỷ lệ tiết kiệm (SR)',
    expression: '100 * (totalIncome - totalExpense) / totalIncome',
    description: 'Tỷ lệ phần thu nhập còn lại sau chi tiêu trong kỳ, tính theo phần trăm.',
    unit: 'PERCENT',
    variables: [
      {
        name: 'totalIncome',
        label: 'Tổng thu nhập',
        description: 'Tổng thu nhập được tính trong kỳ đánh giá.',
        type: 'number',
        exclusiveMinimum: 0,
      },
      {
        name: 'totalExpense',
        label: 'Tổng chi tiêu',
        description: 'Tổng chi tiêu được tính trong kỳ đánh giá.',
        type: 'number',
        minimum: 0,
      },
    ],
  },
  {
    key: 'DEFICIT_MONTH_RATE_V1',
    code: 'DR',
    label: 'Tỷ lệ tháng chi vượt thu (DR)',
    expression: '100 * deficitMonthCount / monthCount',
    description: 'Tỷ lệ số tháng có chi tiêu vượt thu nhập trên tổng số tháng của kỳ.',
    unit: 'PERCENT',
    variables: [
      {
        name: 'deficitMonthCount',
        label: 'Số tháng chi vượt thu',
        description: 'Số tháng có tổng chi lớn hơn tổng thu; không vượt số tháng trong kỳ.',
        type: 'integer',
        minimum: 0,
      },
      {
        name: 'monthCount',
        label: 'Số tháng trong kỳ',
        description: 'Số tháng có dữ liệu trong kỳ đánh giá.',
        type: 'integer',
        minimum: 1,
      },
    ],
  },
  {
    key: 'RESERVE_MONTHS_V1',
    code: 'RM',
    label: 'Số tháng dự phòng (RM)',
    expression: 'availableReserveAmount / averageEssentialExpense',
    description: 'Số tháng mà quỹ dự phòng có thể trang trải chi phí thiết yếu bình quân.',
    unit: 'MONTH',
    variables: [
      {
        name: 'availableReserveAmount',
        label: 'Số dư quỹ dự phòng',
        description: 'Số dư quỹ dự phòng đã xác nhận cho kỳ đánh giá.',
        type: 'number',
        minimum: 0,
      },
      {
        name: 'averageEssentialExpense',
        label: 'Chi thiết yếu bình quân tháng',
        description: 'Tổng chi thiết yếu trong kỳ chia cho số tháng của kỳ.',
        type: 'number',
        exclusiveMinimum: 0,
      },
    ],
  },
  {
    key: 'ON_TIME_PAYMENT_RATE_V1',
    code: 'OTR',
    label: 'Thanh toán đúng hạn (OTR)',
    expression: '100 * onTimePaidBillCount / eligibleBillCount',
    description:
      'Tỷ lệ khoản đến hạn được trả đủ đúng hạn trong kỳ, tính đến thời điểm chốt dữ liệu.',
    unit: 'PERCENT',
    variables: [
      {
        name: 'onTimePaidBillCount',
        label: 'Số khoản trả đủ đúng hạn',
        description: 'Số khoản thuộc phạm vi đánh giá có ngày trả đủ không muộn hơn ngày đến hạn.',
        type: 'integer',
        minimum: 0,
      },
      {
        name: 'eligibleBillCount',
        label: 'Số khoản đã đến hạn',
        description: 'Số khoản đến hạn trong kỳ và không muộn hơn ngày chốt dữ liệu.',
        type: 'integer',
        minimum: 1,
      },
    ],
  },
  {
    key: 'INCOME_VARIATION_COEFFICIENT_V1',
    code: 'CVI',
    label: 'Biến thiên thu nhập (CVI)',
    expression: '100 * incomeStandardDeviation / meanMonthlyIncome',
    description:
      'Hệ số biến thiên thu nhập theo tháng; độ lệch chuẩn được tính với mẫu số là số tháng trong kỳ.',
    unit: 'PERCENT',
    variables: [
      {
        name: 'incomeStandardDeviation',
        label: 'Độ lệch chuẩn thu nhập tháng',
        description: 'Độ lệch chuẩn của thu nhập các tháng trong kỳ, dùng mẫu số n.',
        type: 'number',
        minimum: 0,
      },
      {
        name: 'meanMonthlyIncome',
        label: 'Thu nhập bình quân tháng',
        description: 'Tổng thu nhập trong kỳ chia cho số tháng của kỳ.',
        type: 'number',
        exclusiveMinimum: 0,
      },
    ],
  },
];

export function getFormulaTemplate(key: string): FormulaTemplate | undefined {
  return FORMULA_TEMPLATES.find((template) => template.key === key);
}
