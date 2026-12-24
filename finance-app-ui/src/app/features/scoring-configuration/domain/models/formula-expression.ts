import { FormulaError } from '../errors/formula-error';
import { JsonObject } from './formula';
import { FORMULA_TEMPLATES, FormulaTemplateVariable } from './formula-template';

export const EXPRESSION_LANGUAGE = 'ARITHMETIC_V1';
export const VARIABLE_GROUPS = [
  {
    label: 'Thu nhập và chi tiêu',
    names: [
      'totalIncome',
      'totalExpense',
      'totalEssentialExpense',
      'monthCount',
      'deficitMonthCount',
    ],
  },
  { label: 'Quỹ dự phòng', names: ['availableReserveAmount', 'averageEssentialExpense'] },
  { label: 'Thanh toán', names: ['onTimePaidBillCount', 'eligibleBillCount'] },
  { label: 'Ổn định thu nhập', names: ['meanMonthlyIncome', 'incomeStandardDeviation'] },
] as const;

const templateVariables = FORMULA_TEMPLATES.flatMap((template) => template.variables);
export const FORMULA_VARIABLES: readonly FormulaTemplateVariable[] = [
  ...new Map(
    templateVariables.map((variable) => [
      variable.name,
      { ...variable, minimum: variable.name === 'monthCount' ? 1 : 0, exclusiveMinimum: undefined },
    ]),
  ).values(),
  {
    name: 'totalEssentialExpense',
    label: 'Tổng chi thiết yếu',
    description: 'Tổng chi tiêu được phân loại thiết yếu trong kỳ đánh giá.',
    type: 'number',
    minimum: 0,
  },
  {
    ...templateVariables.find((variable) => variable.name === 'onTimePaidBillCount')!,
    name: 'onTimeFullyPaidBillCount',
  },
  {
    ...templateVariables.find((variable) => variable.name === 'eligibleBillCount')!,
    name: 'dueBillCount',
  },
];

export interface ExpressionToken {
  readonly kind: 'variable' | 'number' | 'symbol';
  readonly value: string;
}
export function variableDefinition(name: string): FormulaTemplateVariable | undefined {
  return FORMULA_VARIABLES.find((variable) => variable.name === name);
}
export function tokenLabel(token: ExpressionToken): string {
  return token.kind === 'variable'
    ? (variableDefinition(token.value)?.label ?? token.value)
    : token.value === '*'
      ? '×'
      : token.value === '/'
        ? '÷'
        : token.value === '-'
          ? '−'
          : token.value;
}
export function tokenizeExpression(text: string): readonly ExpressionToken[] {
  if (text.length > 4096)
    throw new FormulaError('INVALID_EXPRESSION', 'Công thức chỉ được có tối đa 4096 ký tự.');
  const tokens: ExpressionToken[] = [];
  let position = 0;
  while (position < text.length) {
    if (/\s/.test(text[position])) {
      position++;
      continue;
    }
    const rest = text.slice(position);
    const name = /^[A-Za-z_][A-Za-z0-9_]*/.exec(rest);
    const number = /^(?:\d+(?:\.\d*)?|\.\d+)/.exec(rest);
    if (name) tokens.push({ kind: 'variable', value: name[0] });
    else if (number) {
      if (number[0].length > 32)
        throw new FormulaError('INVALID_EXPRESSION', 'Một số chỉ được có tối đa 32 ký tự.');
      tokens.push({ kind: 'number', value: number[0] });
    } else if ('+-*/()'.includes(text[position]))
      tokens.push({ kind: 'symbol', value: text[position] });
    else
      throw new FormulaError(
        'INVALID_EXPRESSION',
        'Công thức chứa ký tự không được hỗ trợ ở vị trí ' + (position + 1) + '.',
      );
    position += name?.[0].length ?? number?.[0].length ?? 1;
    if (tokens.length > 256)
      throw new FormulaError('INVALID_EXPRESSION', 'Công thức chỉ được có tối đa 256 thành phần.');
  }
  return tokens;
}
type Node = (values: Readonly<Record<string, number>>) => number;
export function parseExpression(text: string): {
  readonly tokens: readonly ExpressionToken[];
  readonly variables: readonly string[];
  evaluate(values: Readonly<Record<string, number>>): number;
} {
  const tokens = tokenizeExpression(text);
  let position = 0,
    depth = 0;
  const used = new Set<string>();
  const error = (message: string): never => {
    throw new FormulaError('INVALID_EXPRESSION', message + ' (thành phần ' + (position + 1) + ').');
  };
  const at = (value: string) => tokens[position]?.value === value;
  const atom = (): Node => {
    if (++depth > 32) error('Công thức lồng quá nhiều lớp');
    try {
      const token = tokens[position++];
      if (!token) return error('Cần dữ liệu đầu vào, số hoặc dấu mở ngoặc');
      if (token.value === '+' || token.value === '-') {
        const operand = atom();
        return (values) => (token.value === '-' ? -operand(values) : operand(values));
      }
      if (token.value === '(') {
        const node = sum();
        if (!at(')')) error('Thiếu dấu đóng ngoặc');
        position++;
        return node;
      }
      if (token.kind === 'number') return () => Number(token.value);
      if (token.kind !== 'variable') return error('Cần dữ liệu đầu vào, số hoặc dấu mở ngoặc');
      if (!variableDefinition(token.value)) return error('Đầu vào không được hỗ trợ');
      used.add(token.value);
      return (values) => {
        const value = values[token.value];
        if (typeof value !== 'number' || !Number.isFinite(value))
          throw new FormulaError(
            'INVALID_INPUT',
            'Cần nhập số cho ' + variableDefinition(token.value)!.label + '.',
          );
        return value;
      };
    } finally {
      depth--;
    }
  };
  const product = (): Node => {
    let node = atom();
    while (at('*') || at('/')) {
      const operator = tokens[position++].value,
        left = node,
        right = atom();
      node = (values) => {
        const a = left(values),
          b = right(values);
        if (operator === '/' && b === 0)
          throw new FormulaError(
            'DIVISION_BY_ZERO',
            'Không thể tính vì mẫu số bằng 0. Hãy kiểm tra công thức và số liệu minh họa.',
          );
        return operator === '*' ? a * b : a / b;
      };
    }
    return node;
  };
  const sum = (): Node => {
    let node = product();
    while (at('+') || at('-')) {
      const operator = tokens[position++].value,
        left = node,
        right = product();
      node = (values) =>
        operator === '+' ? left(values) + right(values) : left(values) - right(values);
    }
    return node;
  };
  const node = sum();
  if (position !== tokens.length)
    error('Thiếu phép toán giữa các thành phần hoặc dấu ngoặc chưa đúng');
  return {
    tokens,
    variables: [...used],
    evaluate: (values) => {
      const result = node(values);
      if (!Number.isFinite(result))
        throw new FormulaError('INVALID_RESULT', 'Kết quả nằm ngoài phạm vi tính thử.');
      return result;
    },
  };
}
export function expressionSchema(tokens: readonly ExpressionToken[]): JsonObject {
  const names = [
    ...new Set(tokens.filter((token) => token.kind === 'variable').map((token) => token.value)),
  ];
  const properties: Record<string, JsonObject> = {};
  for (const name of names) {
    const variable = variableDefinition(name);
    if (!variable)
      throw new FormulaError('INVALID_EXPRESSION', 'Đầu vào không được hỗ trợ: ' + name);
    properties[name] = {
      type: variable.type,
      ...(variable.minimum === undefined ? {} : { minimum: variable.minimum }),
    };
  }
  return {
    type: 'object',
    properties,
    required: names,
    'x-expressionLanguage': EXPRESSION_LANGUAGE,
  };
}

export function validateExpressionContract(expression: string, schema: JsonObject): void {
  if (!Object.hasOwn(schema, 'x-expressionLanguage')) return;
  if (schema['x-expressionLanguage'] !== EXPRESSION_LANGUAGE)
    throw new FormulaError('INVALID_EXPRESSION', 'Ngôn ngữ công thức không được hỗ trợ.');
  const parsed = parseExpression(expression);
  const properties = schema['properties'] as JsonObject;
  const names = Object.keys(properties);
  if (
    names.length !== parsed.variables.length ||
    names.some((name) => !parsed.variables.includes(name))
  ) {
    throw new FormulaError(
      'INVALID_SCHEMA',
      'Đầu vào cần khớp các dữ liệu được dùng trong công thức.',
    );
  }
  const required = schema['required'];
  if (
    !Array.isArray(required) ||
    required.length !== names.length ||
    names.some((name) => !required.includes(name))
  ) {
    throw new FormulaError(
      'INVALID_SCHEMA',
      'Các dữ liệu trong công thức cần được khai báo đầy đủ.',
    );
  }
  for (const name of names) {
    if ((properties[name] as JsonObject)['type'] !== variableDefinition(name)!.type)
      throw new FormulaError('INVALID_SCHEMA', 'Kiểu dữ liệu đầu vào chưa phù hợp.');
  }
}
