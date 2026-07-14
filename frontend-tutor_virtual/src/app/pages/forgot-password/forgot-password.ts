import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';
import { Navbar } from "../../shared/navbar/navbar";

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  templateUrl: './forgot-password.html',
  styleUrls: ['./forgot-password.scss'],
  imports: [ReactiveFormsModule, CommonModule, Navbar]
})
export class ForgotPassword {

  private authService = inject(AuthService);
  private router = inject(Router);
  private fb = inject(FormBuilder);

  enviado = false;
  cargando = false;
  mensajeError = '';

  forgotForm = this.fb.group({
    email: ['', [Validators.required, Validators.email]]
  });

  onSubmit() {
    if (this.forgotForm.invalid) {
      this.forgotForm.markAllAsTouched();
      return;
    }

    this.cargando = true;
    this.mensajeError = '';

    const email = this.forgotForm.value.email as string;

    this.authService.forgotPassword(email).subscribe({
      next: () => {
        this.cargando = false;
        this.enviado = true;
      },
      error: (err) => {
        this.cargando = false;
        this.mensajeError = err?.error?.error || 'Ocurrió un error. Intenta nuevamente.';
      }
    });
  }

  goLogin() {
    this.router.navigate(['/admin-login']);
  }
}
