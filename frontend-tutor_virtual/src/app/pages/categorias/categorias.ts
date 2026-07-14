import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CategoriaService, Categoria } from '../../services/categoria.service';

@Component({
  selector: 'app-categorias',
  standalone: true,
  templateUrl: './categorias.html',
  styleUrls: ['./categorias.scss'],
  imports: [CommonModule, FormsModule]
})
export class Categorias implements OnInit {

  constructor(
    private categoriaService: CategoriaService,
    private router: Router
  ) {}

  categorias: Categoria[] = [];
  cargando = false;
  errorCarga = '';

  // Formulario nueva categoría
  mostrarFormulario = false;
  nombreNuevaCategoria = '';
  guardando = false;
  errorFormulario = '';

  // Edición inline
  categoriaEditandoId: number | null = null;
  nombreEditado = '';

  ngOnInit(): void {
    this.cargarCategorias();
  }

  cargarCategorias(): void {
    this.cargando = true;
    this.errorCarga = '';

    this.categoriaService.listar().subscribe({
      next: (data) => {
        this.categorias = data;
        this.cargando = false;
      },
      error: () => {
        this.errorCarga = 'Error al cargar las categorías';
        this.cargando = false;
      }
    });
  }

  cerrarError(): void {
    this.errorCarga = '';
  }

  // ─── Crear categoría ───────────────────────────────────────────
  abrirFormulario(): void {
    this.mostrarFormulario = true;
    this.nombreNuevaCategoria = '';
    this.errorFormulario = '';
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
    this.nombreNuevaCategoria = '';
    this.errorFormulario = '';
  }

  guardarNuevaCategoria(): void {
    const nombre = this.nombreNuevaCategoria.trim();
    if (!nombre) {
      this.errorFormulario = 'El nombre es obligatorio';
      return;
    }

    this.guardando = true;
    this.errorFormulario = '';

    this.categoriaService.crear(nombre).subscribe({
      next: () => {
        this.guardando = false;
        this.mostrarFormulario = false;
        this.nombreNuevaCategoria = '';
        this.cargarCategorias();
      },
      error: (err) => {
        this.guardando = false;
        this.errorFormulario = err?.error?.error ?? 'No se pudo crear la categoría';
      }
    });
  }

  // ─── Editar categoría ──────────────────────────────────────────
  iniciarEdicion(cat: Categoria): void {
    this.categoriaEditandoId = cat.id;
    this.nombreEditado = cat.nombre;
  }

  cancelarEdicion(): void {
    this.categoriaEditandoId = null;
    this.nombreEditado = '';
  }

  guardarEdicion(id: number): void {
    const nombre = this.nombreEditado.trim();
    if (!nombre) return;

    this.categoriaService.actualizar(id, nombre).subscribe({
      next: () => {
        this.categoriaEditandoId = null;
        this.cargarCategorias();
      },
      error: (err) => {
        alert(err?.error?.error ?? 'No se pudo actualizar la categoría');
      }
    });
  }

  // ─── Eliminar categoría ────────────────────────────────────────
  eliminarCategoria(cat: Categoria): void {
    const confirmacion = confirm(
      `¿Eliminar la categoría "${cat.nombre}"?\n\nLos documentos asociados quedarán sin categoría.`
    );
    if (!confirmacion) return;

    this.categoriaService.eliminar(cat.id).subscribe({
      next: () => this.cargarCategorias(),
      error: () => alert('No se pudo eliminar la categoría')
    });
  }

  volverAlPanel(): void {
    this.router.navigate(['/admin-dashboard']);
  }
}