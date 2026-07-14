import { Component, inject, OnInit } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { FormBuilder, Validators, AbstractControl, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';
import { Navbar } from "../../shared/navbar/navbar";

@Component({
  selector: 'app-reset-password',
  standalone: true,
  templateUrl: './reset-password.html',
  styleUrls: ['./reset-password.scss'],
  imports: [ReactiveFormsModule, CommonModule, Navbar]
})
export class ResetPassword implements OnInit {

  private authService = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private fb = inject(FormBuilder);

  token = '';
  exito = false;
  cargando = false;
  mensajeError = '';
  verPassword = false;
  verConfirmar = false;

  resetForm = this.fb.group({
    nuevaContraseña: ['', [Validators.required, Validators.minLength(6)]],
    confirmarContraseña: ['', [Validators.required]]
  }, {
    validators: this.passwordsIguales
  });

  ngOnInit() {
    this.token = this.route.snapshot.queryParamMap.get('token') || '';
    if (!this.token) {
      this.mensajeError = 'Enlace inválido o incompleto. Solicita uno nuevo.';
    }
  }

  passwordsIguales(form: AbstractControl) {
    const pass = form.get('nuevaContraseña')?.value;
    const confirm = form.get('confirmarContraseña')?.value;
    return pass === confirm ? null : { passwordMismatch: true };
  }

  // ===== Indicador de fortaleza de contraseña =====
  get fortalezaPorcentaje(): number {
    const pass: string = this.resetForm.get('nuevaContraseña')?.value || '';
    let puntos = 0;
    if (pass.length >= 6) puntos++;
    if (pass.length >= 10) puntos++;
    if (/[A-Z]/.test(pass)) puntos++;
    if (/[0-9]/.test(pass)) puntos++;
    if (/[^A-Za-z0-9]/.test(pass)) puntos++;
    return Math.min((puntos / 5) * 100, 100);
  }

  get fortalezaClase(): string {
    const p = this.fortalezaPorcentaje;
    if (p < 40) return 'debil';
    if (p < 80) return 'media';
    return 'fuerte';
  }

  get fortalezaTexto(): string {
    const p = this.fortalezaPorcentaje;
    if (p < 40) return 'Contraseña débil';
    if (p < 80) return 'Contraseña media';
    return 'Contraseña fuerte';
  }

  onSubmit() {
    if (this.resetForm.invalid || !this.token) {
      this.resetForm.markAllAsTouched();
      return;
    }

    this.cargando = true;
    this.mensajeError = '';

    this.authService.resetPassword({
      token: this.token,
      nuevaContraseña: this.resetForm.value.nuevaContraseña as string,
      confirmarContraseña: this.resetForm.value.confirmarContraseña as string
    }).subscribe({
      next: () => {
        this.cargando = false;
        this.exito = true;
      },
      error: (err) => {
        this.cargando = false;
        this.mensajeError = err?.error?.error || 'No se pudo restablecer la contraseña. El enlace puede haber expirado.';
      }
    });
  }

  goLogin() {
    this.router.navigate(['/admin-login']);
  }
}