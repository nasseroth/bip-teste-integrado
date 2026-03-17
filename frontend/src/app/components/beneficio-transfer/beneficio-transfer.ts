import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { BeneficioService } from '../../services/beneficio.service';
import { Beneficio, TransferRequest } from '../../models/beneficio';
import { BrlPipe } from '../../shared/currency.pipe';
import { CurrencyInputDirective } from '../../shared/currency-input.directive';

@Component({
  selector: 'app-beneficio-transfer',
  standalone: true,
  imports: [
    FormsModule,
    RouterLink,
    MatFormFieldModule,
    MatSelectModule,
    MatInputModule,
    MatButtonModule,
    MatCardModule,
    BrlPipe,
    CurrencyInputDirective,
  ],
  templateUrl: './beneficio-transfer.html',
  styleUrl: './beneficio-transfer.scss',
})
export class BeneficioTransferComponent implements OnInit {
  beneficios: Beneficio[] = [];
  form: TransferRequest = { fromId: 0, toId: 0, amount: 0 };
  saving = false;
  error = '';
  success = '';

  constructor(
    private service: BeneficioService,
    private router: Router,
    private cdr: ChangeDetectorRef,
  ) {}

  ngOnInit() {
    this.service.findAll().subscribe({
      next: (data) => {
        this.beneficios = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Erro ao carregar benefícios';
        this.cdr.detectChanges();
      },
    });
  }

  transfer() {
    this.saving = true;
    this.error = '';
    this.success = '';
    this.service.transfer(this.form).subscribe({
      next: (res) => {
        this.success = res.message;
        this.saving = false;
        this.service.findAll().subscribe((data) => {
          this.beneficios = data;
          this.cdr.detectChanges();
        });
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.error = err.error?.error || 'Erro na transferência';
        this.saving = false;
        this.cdr.detectChanges();
      },
    });
  }
}
