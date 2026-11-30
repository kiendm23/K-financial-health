export type ActivationStatus = 'ACTIVE' | 'INACTIVE'

export interface Criterion {
  readonly id: number;
  readonly code: string;
  readonly status: ActivationStatus;
  readonly name: string;

  readonly description: string | null;
}

export interface CreateCriterionInput {
  readonly code: string;
  readonly name: string;
  readonly status: ActivationStatus;
  readonly description: string | null;
}
