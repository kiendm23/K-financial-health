import { IndicatorValueType, MeasurementRole } from '../../domain/models/indicator';

export interface IndicatorHttpResponse {
  id: number;
  criterionId: number;
  code: string;
  name: string;
  unit: string;
  valueType: IndicatorValueType;
  measurementRole: MeasurementRole;
  description: string | null;
}

export interface CreateIndicatorHttpRequest {
  code: string;
  name: string;
  unit: string;
  valueType: IndicatorValueType;
  measurementRole: MeasurementRole;
  description: string | null;
}
