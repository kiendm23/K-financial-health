import { Component, effect, input, output } from '@angular/core';
import {
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { ModelVersion, ModelVersionInput } from '../../domain/models/scoring-model';

function codePointLength(max: number): ValidatorFn {
  return (control) =>
    Array.from(String(control.value ?? '').trim()).length > max ? { maxlength: true } : null;
}
const requiredText: ValidatorFn = (control) =>
  String(control.value ?? '').trim() ? null : { required: true };

@Component({
  selector: 'app-model-version-form',
  imports: [ReactiveFormsModule],
  templateUrl: './model-version-form.html',
  styleUrl: '../styles/model-forms.scss',
})
export class ModelVersionForm {
  readonly version = input<ModelVersion | null>(null);
  readonly busy = input(false);
  readonly save = output<ModelVersionInput>();
  readonly cancel = output<void>();
  protected readonly form = new FormGroup({
    versionCode: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, requiredText, codePointLength(30)],
    }),
    name: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, requiredText, codePointLength(255)],
    }),
    description: new FormControl('', { nonNullable: true }),
  });
  constructor() {
    effect(() => {
      const item = this.version();
      this.form.reset({
        versionCode: item?.versionCode ?? '',
        name: item?.name ?? '',
        description: item?.description ?? '',
      });
    });
  }
  protected invalid(name: 'versionCode' | 'name'): boolean {
    const control = this.form.controls[name];
    return control.touched && control.invalid;
  }
  protected submit(): void {
    if (this.busy()) return;
    this.form.markAllAsTouched();
    if (this.form.valid) this.save.emit(this.form.getRawValue());
  }
}
