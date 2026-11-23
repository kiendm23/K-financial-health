/** Current GET/POST /api/criteria response: no status, weight or model-version fields. */
export interface CriterionHttpDto {
  readonly id: number;
  readonly code: string;
  readonly name: string;
  readonly description: string | null;
}
