export type JsonValue = string | number | boolean | null | JsonObject | readonly JsonValue[];
export interface JsonObject {
  readonly [key: string]: JsonValue;
}

export const FORMULA_IMPLEMENTATION_KEYS = [
  'SAVING_RATE_V1',
  'DEFICIT_MONTH_RATE_V1',
  'RESERVE_MONTHS_V1',
  'ON_TIME_PAYMENT_RATE_V1',
  'INCOME_VARIATION_COEFFICIENT_V1',
] as const;
export type FormulaImplementationKey = (typeof FORMULA_IMPLEMENTATION_KEYS)[number];
export const MAX_FORMULA_VERSION = 2_147_483_647;

export interface Formula {
  readonly id: number;
  readonly code: string;
  readonly version: number;
  readonly expression: string;
  readonly implementationKey: string;
  readonly inputSchema: JsonObject;
  readonly description: string | null;
}
export interface CreateFormulaInput {
  readonly code: string;
  readonly version: number;
  readonly expression: string;
  readonly implementationKey: FormulaImplementationKey;
  readonly inputSchema: JsonObject;
  readonly description: string | null;
}
