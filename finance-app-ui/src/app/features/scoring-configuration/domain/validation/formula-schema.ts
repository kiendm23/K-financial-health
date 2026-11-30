import { FormulaError } from '../errors/formula-error';
import { JsonObject } from '../models/formula';

function isObject(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}
function requireJson(value: unknown): void {
  if (typeof value === 'number') {
    if (!Number.isFinite(value))
      throw new FormulaError('INVALID_SCHEMA', 'JSON không được chứa số vô hạn.');
  } else if (Array.isArray(value)) {
    value.forEach(requireJson);
  } else if (isObject(value)) {
    Object.values(value).forEach(requireJson);
  } else if (value !== null && typeof value !== 'string' && typeof value !== 'boolean') {
    throw new FormulaError('INVALID_SCHEMA', 'Cấu trúc đầu vào phải chỉ chứa các giá trị JSON.');
  }
}

export function validateFormulaSchema(value: unknown): JsonObject {
  if (!isObject(value) || value['type'] !== 'object') {
    throw new FormulaError('INVALID_SCHEMA', 'Cấu trúc đầu vào phải có type là "object".');
  }
  const properties = value['properties'];
  if (!isObject(properties)) {
    throw new FormulaError('INVALID_SCHEMA', 'properties phải là một JSON object.');
  }
  for (const [name, schema] of Object.entries(properties)) {
    if (!name.trim() || !isObject(schema)) {
      throw new FormulaError(
        'INVALID_SCHEMA',
        'Mỗi biến phải có tên và cấu trúc mô tả dạng object.',
      );
    }
  }
  if (Object.hasOwn(value, 'required')) {
    const required = value['required'];
    if (!Array.isArray(required)) {
      throw new FormulaError('INVALID_SCHEMA', 'required phải là một mảng tên biến.');
    }
    const names = new Set<string>();
    for (const name of required) {
      if (typeof name !== 'string' || !Object.hasOwn(properties, name) || names.has(name)) {
        throw new FormulaError(
          'INVALID_SCHEMA',
          'Tên trong required phải có trong properties và không được trùng.',
        );
      }
      names.add(name);
    }
  }
  requireJson(value);
  return value as JsonObject;
}
