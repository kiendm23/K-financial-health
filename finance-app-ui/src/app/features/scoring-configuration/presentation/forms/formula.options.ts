import { FormulaImplementationKey } from '../../domain/models/formula';
import { FORMULA_TEMPLATES } from '../../domain/models/formula-template';

export const FORMULA_IMPLEMENTATIONS: readonly { key: FormulaImplementationKey; label: string }[] =
  FORMULA_TEMPLATES.map(({ key, label }) => ({ key, label }));

export function formulaImplementationLabel(key: string): string {
  return FORMULA_IMPLEMENTATIONS.find((item) => item.key === key)?.label ?? key;
}
