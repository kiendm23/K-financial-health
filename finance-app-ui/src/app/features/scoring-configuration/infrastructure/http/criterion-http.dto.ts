import { ActivationStatus } from "../../domain/models/criterion";

export interface CriterionHttpDto {
  readonly id: number;
  readonly code: string;
  readonly name: string;
  readonly status: ActivationStatus
  readonly description: string | null;
}
