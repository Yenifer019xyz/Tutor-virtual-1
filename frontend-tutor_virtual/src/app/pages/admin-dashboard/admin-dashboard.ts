import { Component, OnInit } from '@angular/core';
import { Navbar } from "../../shared/navbar/navbar";
import { Footer } from "../../shared/footer/footer";
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DocumentoService } from '../../services/documento.service';

interface DocumentFile {
  id: number;
  name: string;
  date: string;
  size: string;
  category: string;
}

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.html',
  styleUrls: ['./admin-dashboard.scss'],
  standalone: true,
  imports: [Navbar, Footer, CommonModule, FormsModule]
})
export class AdminDashboard implements OnInit {

  constructor(private documentoService: DocumentoService) {}

  files: DocumentFile[] = [];
  filesFiltrados: DocumentFile[] = [];

  archivoSeleccionado!: File;
  idDocumentoActualizar!: number;

 documentosHoy = 0;
  busqueda = '';

  ngOnInit(): void {
    this.cargarDocumentos();

   
  }

  cargarDocumentos() {
    this.documentoService.listarDocumentos().subscribe({
      next: (data: any[]) => {
        this.files = data.map(doc => ({
          id: doc.id,
          name: doc.nombreArchivo,
          date: doc.fechaSubida,
          size: `${doc.tamañoArchivo.toFixed(2)} MB`,
          category: doc.categoria
        }));
        this.filesFiltrados = this.files;
      },
      error: () => alert('Error al cargar documentos')
    });
  }

  // ======================
  // SUBIR
  // ======================
  onFile(event: any) {
    const file = event.target.files[0];
    if (!file) return;

    this.archivoSeleccionado = file;
    this.upload();
  }

  upload() {
    this.documentoService
      .subirDocumento(this.archivoSeleccionado, 'General')
      .subscribe({
        next: () => {
          alert('Documento subido correctamente');
          this.cargarDocumentos();
        },
        error: () => alert('Error al subir documento')
      });
  }

  // ======================
  // ELIMINAR
  // ======================
  eliminar(id: number) {
    if (!confirm('¿Eliminar documento?')) return;

    this.documentoService.eliminarDocumento(id).subscribe({
      next: () => this.cargarDocumentos(),
      error: () => alert('Error al eliminar')
    });
  }

  // ======================
  // VER / DESCARGAR
  // ======================
  verDocumento(id: number) {
    window.open(`http://localhost:8080/api/documentos/ver/${id}`, '_blank');
  }

  descargarDocumento(id: number) {
    window.open(`http://localhost:8080/api/documentos/ver/${id}`, '_blank');
  }

  // ======================
  // ACTUALIZAR
  // ======================
  seleccionarArchivoActualizar(id: number) {
    this.idDocumentoActualizar = id;

    const input = document.createElement('input');
    input.type = 'file';
    input.accept = 'application/pdf';

    input.onchange = (event: any) => {
      const archivo = event.target.files[0];
      if (!archivo) return;

      this.documentoService
        .actualizarDocumento(this.idDocumentoActualizar, archivo, 'General')
        .subscribe({
          next: () => {
            alert('Documento actualizado');
            this.cargarDocumentos();
          },
          error: () => alert('Error al actualizar')
        });
    };

    input.click();
  }

  // ======================
  // ESTADÍSTICAS
  // ======================
  totalCategorias(): number {
    return new Set(this.files.map(f => f.category)).size;
  }
  documentosSubidosHoy(): number {
  const hoy = new Date().toISOString().split('T')[0];
  return this.files.filter(f => f.date === hoy).length;
}


  // ======================
  // BUSCADOR
  // ======================
  filtrar() {
    this.filesFiltrados = this.files.filter(f =>
      f.name.toLowerCase().includes(this.busqueda.toLowerCase()) ||
      f.category.toLowerCase().includes(this.busqueda.toLowerCase())
    );
  }
}
