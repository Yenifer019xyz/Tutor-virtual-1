import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { FormBuilder, Validators, AbstractControl, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';
import { Navbar } from "../../shared/navbar/navbar";

@Component({
  selector: 'app-register',
  standalone: true,
  templateUrl: './admin-register.html',
  styleUrls: ['./admin-register.scss'],
  imports: [ReactiveFormsModule, CommonModule, Navbar]
})
export class AdminRegister {

  private authService = inject(AuthService);
  private router = inject(Router);
  private fb = inject(FormBuilder);

  registerForm = this.fb.group({
    nombres: ['', [Validators.required, Validators.minLength(3)]],
    usuario: ['', [Validators.required, Validators.minLength(4)]],
    correo: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    confirmPassword: ['', [Validators.required]],
    codigoRegistro: ['', [Validators.required]]
  }, {
    validators: this.passwordsIguales
  });

  passwordsIguales(form: AbstractControl) {
    const pass = form.get('password')?.value;
    const confirm = form.get('confirmPassword')?.value;
    return pass === confirm ? null : { passwordMismatch: true };
  }

  onSubmit() {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    // 🔥 MAPEO CLAVE (Angular → Backend)
    const payload = {
      apellidosNombres: this.registerForm.value.nombres,
      nombreUsuario: this.registerForm.value.usuario,
      correo: this.registerForm.value.correo,
      contraseña: this.registerForm.value.password,
      confirmarContraseña: this.registerForm.value.confirmPassword,
      codigoRegistro: this.registerForm.value.codigoRegistro
    };

    this.authService.register(payload).subscribe({
      next: () => {
        alert('Usuario registrado correctamente');
        this.router.navigate(['/admin-login']);
      },
      error: (err) => {
        console.error(err);
        alert(err.error || 'Error al registrar usuario');
      }
    });
    console.log('PAYLOAD FINAL:', payload);

  }

  goLogin() {
    this.router.navigate(['/admin-login']);
  }
}
