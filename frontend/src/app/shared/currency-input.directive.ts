import { Directive, ElementRef, HostListener, forwardRef, OnInit } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';

@Directive({
  selector: 'input[appCurrencyInput]',
  standalone: true,
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => CurrencyInputDirective),
      multi: true,
    },
  ],
})
export class CurrencyInputDirective implements ControlValueAccessor, OnInit {
  private rawValue = 0;
  private onChange: (val: number) => void = () => {};
  private onTouched: () => void = () => {};

  constructor(private el: ElementRef<HTMLInputElement>) {}

  ngOnInit() {
    this.el.nativeElement.type = 'text';
    this.el.nativeElement.inputMode = 'numeric';
    this.updateDisplay();
  }

  writeValue(value: number): void {
    this.rawValue = Math.round((value || 0) * 100);
    this.updateDisplay();
  }

  registerOnChange(fn: (val: number) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  @HostListener('input', ['$event'])
  onInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    const digits = input.value.replace(/\D/g, '');
    this.rawValue = parseInt(digits || '0', 10);
    const numericValue = this.rawValue / 100;
    this.onChange(numericValue);
    this.updateDisplay();
  }

  @HostListener('blur')
  onBlur(): void {
    this.onTouched();
  }

  private updateDisplay(): void {
    const numericValue = this.rawValue / 100;
    this.el.nativeElement.value = numericValue.toLocaleString('pt-BR', {
      style: 'currency',
      currency: 'BRL',
    });
  }
}
