export type IndicatorValueType = 'NUMERIC' | 'CATEGORICAL';
export type MeasurementRole = 'PRIMARY' | 'INTERMEDIATE' | 'SUPPLEMENTARY';

export interface Indicator {
  readonly id: number;
  readonly criterionId: number;
  readonly code: string;
  readonly name: string;
  readonly unit: string;
  readonly valueType: IndicatorValueType;
  readonly measurementRole: MeasurementRole;
  readonly description: string | null;
}

export interface CreateIndicatorInput {
  readonly code: string;
  readonly name: string;
  readonly unit: string;
  readonly valueType: IndicatorValueType;
  readonly measurementRole: MeasurementRole;
  readonly description: string | null;
}
