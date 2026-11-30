import { Formula } from '../../../scoring-configuration/domain/models/formula';
import { Indicator } from '../../../scoring-configuration/domain/models/indicator';

// Compatibility follows the backend's implemented handlers, never Formula.code or an ID.
const contracts: Readonly<Record<string, { key: string; units: readonly string[] }>> = {
  SR: { key: 'SAVING_RATE_V1', units: ['PERCENT', '%'] },
  DR: { key: 'DEFICIT_MONTH_RATE_V1', units: ['PERCENT', '%'] },
  RM: { key: 'RESERVE_MONTHS_V1', units: ['MONTH'] },
  OTR: { key: 'ON_TIME_PAYMENT_RATE_V1', units: ['PERCENT', '%'] },
  CVI: { key: 'INCOME_VARIATION_COEFFICIENT_V1', units: ['PERCENT', '%'] },
};

export function isFormulaCompatible(
  indicator: Pick<Indicator, 'code' | 'unit' | 'valueType'>,
  formula: Formula,
): boolean {
  const contract = contracts[indicator.code.trim().toUpperCase()];
  return (
    !!contract &&
    indicator.valueType === 'NUMERIC' &&
    contract.units.includes(indicator.unit.trim().toUpperCase()) &&
    formula.implementationKey === contract.key
  );
}
