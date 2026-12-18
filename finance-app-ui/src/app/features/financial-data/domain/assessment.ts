export interface Assessment { id: string; periodStart: string; periodEnd: string; dataCutoffAt?: string; }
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
export abstract class AssessmentRepository {
  abstract list(page: number): Promise<AssessmentPage>;
  abstract inputs(id: string): Promise<AssessmentInputs>;
  abstract create(start: string, end: string): Promise<Assessment>;
  abstract saveReserve(id: string, amount: string, date: string): Promise<void>;
  abstract confirmMonth(id: string, month: AssessmentMonth): Promise<void>;
  abstract capture(id: string, revision: string): Promise<AssessmentInputs>;
}
