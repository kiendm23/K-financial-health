import { AssessmentHistoryPage } from './assessment-history';

export interface Assessment { id: string; periodStart: string; periodEnd: string; dataCutoffAt?: string; status?: string; }
export interface AssessmentMonth {
  monthStart: string; incomeAmount: string; expenseAmount: string;
  essentialExpenseAmount: string | null; confirmed: boolean;
}
export interface AssessmentBill {
  sourceBillId: string; billName: string; dueDate: string;
  fullyPaidAt: string | null; paymentStatus: string;
}
export interface AssessmentInputs {
  assessment: Assessment; monthlyInputs: AssessmentMonth[]; bills: AssessmentBill[];
  reserve: { availableReserveAmount: string | null; balanceAsOfDate: string | null };
  validation?: { valid: boolean; errors: { message: string }[] };
  inputRevision?: string;
}
export interface AssessmentPage { content: Assessment[]; totalPages: string; }
export interface AssessmentGrade {
  code: string;
  label: string;
}
export interface AssessmentScoringResult {
  assessmentId: string;
  completedAt: string;
  totalScore: string;
  grade: AssessmentGrade | null;
  criteria: CriterionScoringResult[];
}
export interface AssessmentRecommendation {
  id: string;
  assessmentId: string;
  completedAt: string;
  explanation: string;
  recommendations: { title: string; reason: string; action: string }[];
}
export interface CriterionScoringResult {
  modelCriterionId: string;
  code: string;
  name: string;
  score: string;
  weightUsed: string;
  weightedScore: string;
  indicators: IndicatorScoringResult[];
}
export interface IndicatorScoringResult {
  modelIndicatorId: string;
  code: string;
  name: string;
  unit: string;
  numericValue: string;
  normalizedScore: string;
}
export abstract class AssessmentRepository {
  abstract history(page: number, size?: number): Promise<AssessmentHistoryPage>;
  abstract list(page: number, status?: string): Promise<AssessmentPage>;
  abstract detail(id: string): Promise<Assessment>;
  abstract inputs(id: string): Promise<AssessmentInputs>;
  abstract create(start: string, end: string): Promise<Assessment>;
  abstract saveReserve(id: string, amount: string, date: string): Promise<void>;
  abstract confirmMonth(id: string, month: AssessmentMonth): Promise<void>;
  abstract capture(id: string, revision: string): Promise<AssessmentInputs>;
  abstract score(id: string): Promise<AssessmentScoringResult>;
  abstract scoreResult(id: string): Promise<AssessmentScoringResult>;
  abstract getRecommendation(id: string): Promise<AssessmentRecommendation>;
  abstract generateRecommendation(id: string, regenerate?: boolean): Promise<AssessmentRecommendation>;
}
