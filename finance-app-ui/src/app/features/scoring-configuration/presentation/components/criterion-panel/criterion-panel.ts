import { Component, effect, inject, input, output, untracked } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Criterion, CreateCriterionInput } from '../../../domain/models/criterion';
import { criterionText } from '../../forms/criteria.validators';

@Component({
  selector: 'app-criterion-panel',
  imports: [ReactiveFormsModule],
  templateUrl: './criterion-panel.html',
  styleUrl: './criterion-panel.scss',
})
export class CriterionPanel {
  private readonly builder = inject(FormBuilder).nonNullable;
  readonly mode = input<'create' | 'details'>('create');
  readonly criterion = input<Criterion | null>(null);
  readonly existingCodes = input<readonly string[]>([]);
  readonly busy = input(false);
  readonly error = input<string | null>(null);
  readonly save = output<CreateCriterionInput>();
  readonly close = output<void>();
  readonly edited = output<void>();

  protected readonly form = this.builder.group({
    code: ['', [criterionText(20)]],
    name: ['', [criterionText(255)]],
    description: [''],
  });

  constructor() {
    effect(() => {
      const criterion = this.criterion();
      this.mode();
      untracked(() =>
        this.form.reset({
          code: criterion?.code ?? '',
          name: criterion?.name ?? '',
          description: criterion?.description ?? '',
        }),
      );
    });
    this.form.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => this.edited.emit());
  }

  protected submit(): void {
    if (this.busy() || this.mode() !== 'create') {
      return;
    }
    this.form.markAllAsTouched();
    const value = this.form.getRawValue();
    const code = value.code.trim();
    if (this.existingCodes().some((existing) => existing.trim() === code)) {
      this.form.controls.code.setErrors({ duplicate: true });
    }
    if (this.form.invalid) {
      return;
    }
    this.save.emit({ ...value, description: value.description || null });
  }

  protected fieldError(name: 'code' | 'name'): string | null {
    const control = this.form.controls[name];
    if (!control.touched) {
      return null;
    }
    if (control.hasError('required')) {
      return name === 'code' ? 'Vui lòng nhập mã tiêu chí.' : 'Vui lòng nhập tên tiêu chí.';
    }
    if (control.hasError('codePointMax')) {
      return name === 'code' ? 'Mã tiêu chí tối đa 20 ký tự.' : 'Tên tiêu chí tối đa 255 ký tự.';
    }
    if (control.hasError('duplicate')) {
      return 'Mã tiêu chí này đã tồn tại.';
    }
    return null;
  }
}
