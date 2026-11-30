import { Component, effect, inject, input, output, untracked } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  CreateIndicatorInput,
  Indicator,
  IndicatorValueType,
  MeasurementRole,
} from '../../../domain/models/indicator';
import { indicatorText } from '../../forms/indicator.validators';

@Component({
  selector: 'app-indicator-panel',
  imports: [ReactiveFormsModule],
  templateUrl: './indicator-panel.html',
  styleUrl: './indicator-panel.scss',
})
export class IndicatorPanel {
  private readonly builder = inject(FormBuilder).nonNullable;
  readonly mode = input<'create' | 'details'>('create');
  readonly indicator = input<Indicator | null>(null);
  readonly criterionId = input.required<number>();
  readonly existingCodes = input<readonly string[]>([]);
  readonly busy = input(false);
  readonly error = input<string | null>(null);
  readonly save = output<CreateIndicatorInput>();
  readonly close = output<void>();
  readonly edited = output<void>();

  protected readonly valueTypes: readonly { value: IndicatorValueType; label: string }[] = [
    { value: 'NUMERIC', label: 'Số' },
    { value: 'CATEGORICAL', label: 'Phân loại' },
  ];
  protected readonly roles: readonly { value: MeasurementRole; label: string }[] = [
    { value: 'PRIMARY', label: 'Chính' },
    { value: 'INTERMEDIATE', label: 'Trung gian' },
    { value: 'SUPPLEMENTARY', label: 'Bổ sung' },
  ];
  protected readonly form = this.builder.group({
    code: ['', [indicatorText(50)]],
    unit: ['', [indicatorText(30)]],
    name: ['', [indicatorText(255)]],
    valueType: this.builder.control<IndicatorValueType | ''>('', Validators.required),
    measurementRole: this.builder.control<MeasurementRole | ''>('', Validators.required),
    description: [''],
  });

  constructor() {
    effect(() => {
      this.criterionId();
      this.mode();
      const item = this.indicator();
      untracked(() =>
        this.form.reset({
          code: item?.code ?? '',
          name: item?.name ?? '',
          unit: item?.unit ?? '',
          valueType: item?.valueType ?? '',
          measurementRole: item?.measurementRole ?? '',
          description: item?.description ?? '',
        }),
      );
    });
    this.form.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => this.edited.emit());
  }

  protected submit(): void {
    if (this.busy() || this.mode() !== 'create') return;
    this.form.markAllAsTouched();
    const value = this.form.getRawValue();
    if (this.existingCodes().some((code) => code === value.code.trim())) {
      this.form.controls.code.setErrors({ duplicate: true });
    }
    if (this.form.invalid || !value.valueType || !value.measurementRole) return;
    this.save.emit({
      ...value,
      valueType: value.valueType,
      measurementRole: value.measurementRole,
      description: value.description || null,
    });
  }

  protected fieldError(
    name: 'code' | 'name' | 'unit' | 'valueType' | 'measurementRole',
  ): string | null {
    const control = this.form.controls[name];
    if (!control.touched) return null;
    if (control.hasError('required')) {
      const labels = {
        code: 'mã đặc trưng',
        name: 'tên đặc trưng',
        unit: 'đơn vị',
        valueType: 'kiểu giá trị',
        measurementRole: 'vai trò đo lường',
      };
      return (
        'Vui lòng ' +
        (name === 'valueType' || name === 'measurementRole' ? 'chọn ' : 'nhập ') +
        labels[name] +
        '.'
      );
    }
    if (control.hasError('codePointMax')) {
      const messages = {
        code: 'Mã đặc trưng tối đa 50 ký tự.',
        name: 'Tên đặc trưng tối đa 255 ký tự.',
        unit: 'Đơn vị tối đa 30 ký tự.',
        valueType: '',
        measurementRole: '',
      };
      return messages[name];
    }
    return control.hasError('duplicate') ? 'Mã đặc trưng này đã tồn tại.' : null;
  }

  protected valueTypeLabel(): string {
    return (
      this.valueTypes.find((option) => option.value === this.indicator()?.valueType)?.label ?? ''
    );
  }
  protected roleLabel(): string {
    return (
      this.roles.find((option) => option.value === this.indicator()?.measurementRole)?.label ?? ''
    );
  }
}
