import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { BeneficioService } from '../../services/beneficio.service';
import { BeneficioRequest } from '../../models/beneficio';
import { CurrencyInputDirective } from '../../shared/currency-input.directive';

@Component({
  selector: 'app-beneficio-form',
  standalone: true,
  imports: [
    FormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatCardModule,
    CurrencyInputDirective,
  ],
  templateUrl: './beneficio-form.html',
  styleUrl: './beneficio-form.scss',
})
export class BeneficioFormComponent implements OnInit {
  form: BeneficioRequest = { nome: '', descricao: '', valor: 0, ativo: true };
  isEdit = false;
  saving = false;
  error = '';
  private id?: number;

  constructor(
    private service: BeneficioService,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef,
  ) {}

  ngOnInit() {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEdit = true;
      this.id = +idParam;
      this.service.findById(this.id).subscribe({
        next: (b) => {
          this.form = { nome: b.nome, descricao: b.descricao, valor: b.valor, ativo: b.ativo };
          this.cdr.detectChanges();
        },
        error: () => {
          this.error = 'Erro ao carregar benefício';
          this.cdr.detectChanges();
        },
      });
    }
  }

  save() {
    this.saving = true;
    this.error = '';
    const obs = this.isEdit
      ? this.service.update(this.id!, this.form)
      : this.service.create(this.form);

    obs.subscribe({
      next: () => this.router.navigate(['/']),
      error: (err) => {
        this.error = err.error?.error || 'Erro ao salvar';
        this.saving = false;
        this.cdr.detectChanges();
      },
    });
  }
}
