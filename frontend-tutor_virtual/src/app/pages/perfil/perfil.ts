import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService, UsuarioAutenticado } from '../../services/auth.service';

@Component({
  selector: 'app-perfil',
  standalone: true,
  templateUrl: './perfil.html',
  styleUrls: ['./perfil.scss'],
  imports: [CommonModule, FormsModule]
})
export class Perfil implements OnInit {

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  usuario: UsuarioAutenticado | null = null;

  editando = false;
  nombreEditado = '';

  // Cambio de contraseña (reutiliza el flujo de recuperación que ya existe en backend)
  enviandoRecuperacion = false;
  mensajeRecuperacion = '';
  errorRecuperacion = '';

  ngOnInit(): void {
    this.usuario = this.authService.getUser();
    this.nombreEditado = this.usuario?.nombre_usuario ?? '';
  }

  // El backend no guarda fecha de registro del usuario; se usa la fecha de
  // inicio de la sesión actual como referencia, igual que se hace al loguear.
  fechaSesion(): string {
    const guardada = localStorage.getItem('sesion_inicio');
    const fecha = guardada ? new Date(guardada) : new Date();

    if (!guardada) {
      localStorage.setItem('sesion_inicio', fecha.toISOString());
    }

    return fecha.toLocaleDateString('es-PE', {
      day: 'numeric', month: 'long', year: 'numeric'
    }) + ' a las ' + fecha.toLocaleTimeString('es-PE', {
      hour: '2-digit', minute: '2-digit'
    });
  }

  activarEdicion(): void {
    this.editando = true;
    this.nombreEditado = this.usuario?.nombre_usuario ?? '';
  }

  cancelarEdicion(): void {
    this.editando = false;
  }

  // Nota: el backend actual no expone un endpoint para actualizar el perfil,
  // por eso este cambio se guarda localmente para que la sesión lo refleje.
  guardarEdicion(): void {
    if (!this.usuario) return;
    this.usuario.nombre_usuario = this.nombreEditado.trim();
    this.authService.saveUser(this.usuario);
    this.editando = false;
  }

  solicitarCambioPassword(): void {
    if (!this.usuario?.email) return;

    this.enviandoRecuperacion = true;
    this.mensajeRecuperacion = '';
    this.errorRecuperacion = '';

    this.authService.forgotPassword(this.usuario.email).subscribe({
      next: () => {
        this.enviandoRecuperacion = false;
        this.mensajeRecuperacion = 'Te enviamos un enlace a tu correo para cambiar tu contraseña.';
      },
      error: () => {
        this.enviandoRecuperacion = false;
        this.errorRecuperacion = 'No se pudo enviar el correo. Intenta nuevamente en unos minutos.';
      }
    });
  }

  volver(): void {
    this.router.navigate(['/admin-dashboard']);
  }
}