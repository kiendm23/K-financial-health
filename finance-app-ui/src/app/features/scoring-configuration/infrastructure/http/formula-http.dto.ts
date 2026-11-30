import { FormulaImplementationKey, JsonObject } from '../../domain/models/formula';

export interface FormulaHttpDto {
  id: number;
  code: string;
  version: number;
  expression: string;
  implementationKey: string;
  inputSchema: JsonObject;
  description: string | null;
}
export interface CreateFormulaHttpDto {
  code: string;
  version: number;
  expression: string;
  implementationKey: FormulaImplementationKey;
  inputSchema: JsonObject;
  description: string | null;
}
