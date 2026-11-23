export interface Criterion {
  readonly id: number;
  readonly code: string;
  readonly name: string;
  readonly description: string | null;
}

export interface CreateCriterionInput {
  readonly code: string;
  readonly name: string;
  readonly description: string | null;
}
