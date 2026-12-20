import { afterNextRender, Component, computed, effect, ElementRef, forwardRef, HostListener, inject, Injector, input, signal } from '@angular/core';
import { AbstractControl, ControlValueAccessor, NG_VALIDATORS, NG_VALUE_ACCESSOR, ValidationErrors, Validator } from '@angular/forms';
import { FinanceIcon } from './finance-icon';

function validMonth(value: unknown): value is string {
  return typeof value === 'string' && /^[1-9]\d{3}-(0[1-9]|1[0-2])$/.test(value);
}

@Component({
  selector: 'app-finance-month-picker',
  imports: [FinanceIcon],
  providers: [
    { provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => FinanceMonthPicker), multi: true },
    { provide: NG_VALIDATORS, useExisting: forwardRef(() => FinanceMonthPicker), multi: true },
  ],
  templateUrl: './finance-month-picker.html',
  styleUrl: './finance-month-picker.scss',
})
export class FinanceMonthPicker implements ControlValueAccessor, Validator {
  readonly inputId = input.required<string>();
  readonly label = input('Chọn tháng');
  readonly allowClear = input(true);
  readonly min = input('');
  readonly max = input('');
  readonly value = signal('');
  readonly disabled = signal(false);
  readonly open = signal(false);
  readonly above = signal(false);
  readonly year = signal(new Date().getFullYear());
  readonly focusMonth = signal(new Date().getMonth());
  readonly months = Array.from({ length: 12 }, (_, index) => index + 1);
  readonly display = computed(() => {
    const value = this.value();
    return value ? value.slice(5) + '/' + value.slice(0, 4) : '';
  });
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly injector = inject(Injector);
  private change: (value: string) => void = () => {};
  private touched: () => void = () => {};
  private validatorChange: () => void = () => {};

  constructor() {
    effect(() => { this.min(); this.max(); this.validatorChange(); });
  }
  writeValue(value: unknown) {
    this.value.set(validMonth(value) ? value : '');
    if (validMonth(value)) this.year.set(Number(value.slice(0, 4)));
  }
  registerOnChange(fn: (value: string) => void) { this.change = fn; }
  registerOnTouched(fn: () => void) { this.touched = fn; }
  registerOnValidatorChange(fn: () => void) { this.validatorChange = fn; }
  setDisabledState(disabled: boolean) {
    this.disabled.set(disabled);
    if (disabled) this.open.set(false);
  }
  validate(control: AbstractControl): ValidationErrors | null {
    const value: unknown = control.value;
    if (value === '' || value === null || value === undefined) return null;
    if (!validMonth(value)) return { month: true };
    if (validMonth(this.min()) && value < this.min()) return { minMonth: true };
    if (validMonth(this.max()) && value > this.max()) return { maxMonth: true };
    return null;
  }
  monthValue(month: number) { return `${this.year()}-${String(month).padStart(2, '0')}`; }
  allowed(value: string) {
    return validMonth(value) && (!validMonth(this.min()) || value >= this.min()) &&
      (!validMonth(this.max()) || value <= this.max());
  }
  selected(month: number) { return this.value() === this.monthValue(month); }
  toggle() {
    if (this.disabled()) return;
    if (this.open()) { this.close(); return; }
    let pivot = this.value() || this.currentMonth();
    if (validMonth(this.min()) && pivot < this.min()) pivot = this.min();
    if (validMonth(this.max()) && pivot > this.max()) pivot = this.max();
    this.year.set(Number(pivot.slice(0, 4)));
    this.focusMonth.set(Number(pivot.slice(5)) - 1);
    const rect = this.host.nativeElement.getBoundingClientRect();
    this.above.set(window.innerHeight - rect.bottom < 310 && rect.top > 310);
    this.open.set(true);
    this.focusGrid();
  }
  choose(month: number) {
    const value = this.monthValue(month);
    if (this.disabled() || !this.allowed(value)) return;
    this.commit(value);
  }
  clear() { if (!this.disabled() && this.allowClear()) this.commit(''); }
  currentMonth() {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
  }
  chooseCurrent() { if (!this.disabled() && this.allowed(this.currentMonth())) this.commit(this.currentMonth()); }
  private commit(value: string) {
    this.value.set(value);
    this.change(value);
    this.close(true);
  }
  canYear(year: number) {
    return Number.isInteger(year) && year >= 1000 && year <= 9999 &&
      (!validMonth(this.min()) || `${year}-12` >= this.min()) &&
      (!validMonth(this.max()) || `${year}-01` <= this.max());
  }
  moveYear(step: number) {
    const year = this.year() + step;
    if (!this.disabled() && this.canYear(year)) { this.year.set(year); this.normalizeFocus(); }
  }
  changeYear(input: HTMLInputElement) {
    const year = Number(input.value);
    if (!this.disabled() && this.canYear(year)) { this.year.set(year); this.normalizeFocus(); }
    input.value = String(this.year());
  }
  private normalizeFocus() {
    if (!this.allowed(this.monthValue(this.focusMonth() + 1)))
      this.focusMonth.set(this.months.find(month => this.allowed(this.monthValue(month)))! - 1);
  }
  close(restoreFocus = false) {
    this.open.set(false);
    this.touched();
    if (restoreFocus) afterNextRender(() => {
      this.host.nativeElement.querySelector<HTMLButtonElement>('.trigger')?.focus();
    }, { injector: this.injector });
  }
  private focusGrid() {
    afterNextRender(() => {
      if (!this.open()) return;
      const host = this.host.nativeElement;
      const preferred = host.querySelector<HTMLButtonElement>(`[data-month="${this.focusMonth() + 1}"]:not(:disabled)`);
      const target = preferred ?? host.querySelector<HTMLButtonElement>('.months button:not(:disabled)');
      if (target) { this.focusMonth.set(Number(target.dataset['month']) - 1); target.focus(); }
    }, { injector: this.injector });
  }
  gridKey(event: KeyboardEvent) {
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault(); event.stopPropagation(); this.choose(this.focusMonth() + 1); return;
    }
    const steps: Record<string, number> = { ArrowLeft: -1, ArrowRight: 1, ArrowUp: -3, ArrowDown: 3 };
    if (event.key === 'PageUp' || event.key === 'PageDown') {
      event.preventDefault(); this.moveYear(event.key === 'PageUp' ? -1 : 1); this.focusGrid(); return;
    }
    if (!(event.key in steps) && event.key !== 'Home' && event.key !== 'End') return;
    event.preventDefault();
    let next = event.key === 'Home' ? 0 : event.key === 'End' ? 11 : this.focusMonth() + steps[event.key];
    const direction = event.key === 'End' || (steps[event.key] ?? 1) < 0 ? -1 : 1;
    while (next >= 0 && next < 12 && !this.allowed(this.monthValue(next + 1))) next += direction;
    if (next >= 0 && next < 12) { this.focusMonth.set(next); this.focusGrid(); }
  }
  @HostListener('document:pointerdown', ['$event'])
  outside(event: PointerEvent) {
    if (this.open() && event.target instanceof Node && !this.host.nativeElement.contains(event.target)) this.close();
  }
  @HostListener('focusout', ['$event'])
  blur(event: FocusEvent) {
    if (!(event.relatedTarget instanceof Node) || !this.host.nativeElement.contains(event.relatedTarget)) this.close();
  }
  @HostListener('keydown.escape', ['$event'])
  escape(event: Event) {
    if (this.open()) { event.preventDefault(); event.stopPropagation(); this.close(true); }
  }
}
