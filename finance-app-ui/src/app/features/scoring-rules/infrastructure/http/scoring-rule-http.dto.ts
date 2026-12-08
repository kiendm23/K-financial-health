// The text decoder preserves JSON numeric tokens as strings before mapping DTOs.
export interface ScoringRuleHttpDto {
  id: string;
  code: string;
  version: string;
  ruleType: string;
  implementationKey: string;
  parameters: Record<string, unknown> | null;
  description: string | null;
  points: { id: string; inputValue: string; scoreValue: string }[];
}
