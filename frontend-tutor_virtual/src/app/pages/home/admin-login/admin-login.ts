import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Navbar } from "../../../shared/navbar/navbar";
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-admin-login',
  templateUrl: './admin-login.html',
  styleUrl: './admin-login.scss',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, Navbar]
})
export class AdminLogin implements OnInit {

  loginForm!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.loginForm = this.fb.group({
      username: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  goRegister() {
    this.router.navigate(['/admin-register']);
  }

  onLogin() {
    if (this.loginForm.invalid) return;

    const loginData = {
      nombreUsuario: this.loginForm.value.username,
      contraseña: this.loginForm.value.password
    };

    this.authService.login(loginData).subscribe({
      next: (response) => {
        console.log('Login exitoso', response);

        // ✅ Guardar token
        this.authService.saveToken(response.token);

        // ✅ Redirigir al dashboard
        this.router.navigate(['/admin-dashboard']);
      },
      error: (err) => {
        console.error('Error en login', err);
        alert('Usuario o contraseña incorrectos');
      }
    });
  }
}
