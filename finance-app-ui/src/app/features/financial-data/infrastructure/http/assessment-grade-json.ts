import { AssessmentGrade } from '../../domain/assessment';
import { jsonObject, jsonText } from './financial-transaction-json';

export function assessmentGradeFromJson(value: unknown): AssessmentGrade | null {
  if (value == null) return null;
  const grade = jsonObject(value);
  return { code: jsonText(grade['code']), label: jsonText(grade['label']) };
}
