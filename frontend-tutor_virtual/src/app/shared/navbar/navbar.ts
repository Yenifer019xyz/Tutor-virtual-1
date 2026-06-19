import { Component } from '@angular/core';
import { Location, CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';

@Component({
  selector: 'app-navbar',
  standalone: true,
  templateUrl: './navbar.html',
  styleUrls: ['./navbar.scss'],
  imports: [RouterModule, CommonModule]
})
export class Navbar {

  constructor(
    private location: Location,
    private router: Router
  ) {}

  goBack(): void {
    this.location.back();
  }

  // 🔥 ESTA FUNCIÓN DECIDE SI SE MUESTRA LA FLECHA
  mostrarFlecha(): boolean {
  const ruta = this.router.url;
  return ruta !== '/' && ruta !== '';
}

}

