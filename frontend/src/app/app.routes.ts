import { Routes } from '@angular/router';
import { BeneficioListComponent } from './components/beneficio-list/beneficio-list';
import { BeneficioFormComponent } from './components/beneficio-form/beneficio-form';
import { BeneficioTransferComponent } from './components/beneficio-transfer/beneficio-transfer';

export const routes: Routes = [
  { path: '', component: BeneficioListComponent },
  { path: 'new', component: BeneficioFormComponent },
  { path: 'edit/:id', component: BeneficioFormComponent },
  { path: 'transfer', component: BeneficioTransferComponent },
];
