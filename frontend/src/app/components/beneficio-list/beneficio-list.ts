import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatCardModule } from '@angular/material/card';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BeneficioService } from '../../services/beneficio.service';
import { Beneficio } from '../../models/beneficio';
import { BrlPipe } from '../../shared/currency.pipe';

@Component({
  selector: 'app-beneficio-list',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatCardModule,
    MatTooltipModule,
    BrlPipe,
  ],
  templateUrl: './beneficio-list.html',
  styleUrl: './beneficio-list.scss',
})
export class BeneficioListComponent implements OnInit {
  beneficios: Beneficio[] = [];
  loading = false;
  error = '';

  constructor(
    private service: BeneficioService,
    private cdr: ChangeDetectorRef,
  ) {}

  ngOnInit() {
    this.load();
  }

  load() {
    this.loading = true;
    this.error = '';
    this.service.findAll().subscribe({
      next: (data) => {
        this.beneficios = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Erro ao carregar benefícios';
        this.loading = false;
        this.cdr.detectChanges();
      },
    });
  }

  remove(b: Beneficio) {
    if (!confirm(`Excluir "${b.nome}"?`)) return;
    this.service.delete(b.id).subscribe({
      next: () => this.load(),
      error: () => {
        this.error = 'Erro ao excluir';
        this.cdr.detectChanges();
      },
    });
  }
}
