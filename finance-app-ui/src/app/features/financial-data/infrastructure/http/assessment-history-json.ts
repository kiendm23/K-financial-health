import { AssessmentHistoryPage } from '../../domain/assessment-history';
import { isCalendarDate } from '../../domain/financial-entry';
import { jsonCount, jsonLong, jsonObject, jsonText } from './financial-transaction-json';
import { assessmentGradeFromJson } from './assessment-grade-json';

export function assessmentHistoryFromJson(value: unknown): AssessmentHistoryPage {
  try {
    const root = jsonObject(value), rows = root['content'];
    if (!Array.isArray(rows)) throw Error('Invalid history');
    const content = rows.map(value => {
      const row = jsonObject(value), start = jsonText(row['periodStart']), end = jsonText(row['periodEnd']);
      if (!isCalendarDate(start) || !isCalendarDate(end) || start > end) throw Error('Invalid period');
      const completedAt = row['completedAt'] === null ? null : jsonText(row['completedAt']);
      if (completedAt !== null && (!isCalendarDate(completedAt.slice(0, 10)) ||
        !/^\d{4}-\d{2}-\d{2}T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\d(?:\.\d{1,9})?$/.test(completedAt))) throw Error('Invalid completion');
      const totalScore = row['totalScore'] === null ? null : jsonText(row['totalScore']);
      if (totalScore !== null && (!/^\d+(?:\.\d+)?$/.test(totalScore) || Number(totalScore) > 100)) throw Error('Invalid score');
      if (row['status'] !== 'COMPLETED') throw Error('Unexpected status');
      return { id: jsonLong(row['id']), periodStart: start, periodEnd: end, status: 'COMPLETED', completedAt, totalScore,
        grade: assessmentGradeFromJson(row['grade']) };
    });
    if (new Set(content.map(row => row.id)).size !== content.length) throw Error('Duplicate assessment');
    return { content, page: jsonCount(root['page']), size: jsonCount(root['size']),
      totalElements: jsonCount(root['totalElements']), totalPages: jsonCount(root['totalPages']) };
  } catch { throw Error('Dữ liệu lịch sử trả về không hợp lệ. Vui lòng tải lại.'); }
}
