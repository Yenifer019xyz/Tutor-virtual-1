import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Navbar } from '../../shared/navbar/navbar';
import { Footer } from '../../shared/footer/footer';
import {
  HistorialService,
  Consulta,
  EstadisticaTramite,
  ReporteConsultas
} from '../../services/historial.service';
import { ActivatedRoute } from '@angular/router';
import { RouterModule } from '@angular/router';

type VistaActiva = 'historial' | 'estadisticas' | 'reporte' | 'noRespondidas';
type Periodo = 'dia' | 'semana' | 'mes';

@Component({
  selector: 'app-historial-consultas',
  templateUrl: './historial-consultas.html',
  styleUrls: ['./historial-consultas.scss'],
  standalone: true,
  imports: [Navbar, Footer, CommonModule, FormsModule, RouterModule]
})
export class HistorialConsultas implements OnInit {

  constructor(private historialService: HistorialService,private route: ActivatedRoute ) {}

  // ─── Estado general ───────────────────────────────────────────
  vistaActiva: VistaActiva = 'historial';
  cargando = false;

  // ─── RF22 / RF23 / RF24 – Historial ───────────────────────────
  consultas: Consulta[] = [];
  consultasFiltradas: Consulta[] = [];
  busqueda = '';
  consultaExpandida: number | null = null;

  // ─── RF25 – Estadísticas ───────────────────────────────────────
  estadisticas: EstadisticaTramite[] = [];
  totalConsultasEstadistica = 0;

  // ─── RF26 – Reporte por período ────────────────────────────────
  periodoSeleccionado: Periodo = 'semana';
  reporte: ReporteConsultas | null = null;

  // ─── RF28 – No respondidas ─────────────────────────────────────
  noRespondidas: Consulta[] = [];

  // ──────────────────────────────────────────────────────────────
  ngOnInit(): void {
     this.route.queryParams.subscribe(params => {
    this.vistaActiva = params['vista'] || 'historial';
  });

  this.cargarHistorial();
  }

  // ─── Navegación entre vistas ──────────────────────────────────
  cambiarVista(vista: VistaActiva): void {
    this.vistaActiva = vista;

    if (vista === 'estadisticas' && this.estadisticas.length === 0) {
      this.cargarEstadisticas();
    }
    if (vista === 'reporte') {
      this.cargarReporte();
    }
    if (vista === 'noRespondidas' && this.noRespondidas.length === 0) {
      this.cargarNoRespondidas();
    }
  }

  // ─── RF21 / RF22 / RF23 – Cargar historial ────────────────────
  cargarHistorial(): void {
    this.cargando = true;
    this.historialService.listarConsultas().subscribe({
      next: (data) => {
        this.consultas = data;
        this.consultasFiltradas = data;
        this.cargando = false;
      },
      error: () => {
        this.cargando = false;
      }
    });
  }

  // ─── RF24 – Buscador local ────────────────────────────────────
  filtrar(): void {
    const q = this.busqueda.toLowerCase().trim();
    if (!q) {
      this.consultasFiltradas = this.consultas;
      return;
    }
    this.consultasFiltradas = this.consultas.filter(c =>
      c.pregunta.toLowerCase().includes(q) ||
      c.respuesta.toLowerCase().includes(q) ||
      (c.tramiteRelacionado ?? '').toLowerCase().includes(q)
    );
  }

  // RF24 – Buscar en backend
  buscarEnBackend(): void {
    if (!this.busqueda.trim()) { this.cargarHistorial(); return; }
    this.cargando = true;
    this.historialService.buscarConsultas(this.busqueda).subscribe({
      next: (data) => { this.consultasFiltradas = data; this.cargando = false; },
      error: () => { this.filtrar(); this.cargando = false; }
    });
  }

  // ─── RF25 – Estadísticas ──────────────────────────────────────
  cargarEstadisticas(): void {
    this.cargando = true;
    this.historialService.estadisticasTramites().subscribe({
      next: (data) => {
        this.estadisticas = data;
        this.totalConsultasEstadistica = data.reduce((s, e) => s + e.cantidad, 0);
        this.cargando = false;
      },
      error: () => { this.cargando = false; }
    });
  }

  porcentaje(cantidad: number): number {
    if (this.totalConsultasEstadistica === 0) return 0;
    return Math.round((cantidad / this.totalConsultasEstadistica) * 100);
  }

  // ─── RF26 – Reporte ───────────────────────────────────────────
  cargarReporte(): void {
    this.cargando = true;
    this.historialService.reportePorPeriodo(this.periodoSeleccionado).subscribe({
      next: (data) => { this.reporte = data; this.cargando = false; },
      error: () => { this.cargando = false; }
    });
  }

  porcentajeRespondidas(): number {
    if (!this.reporte || this.reporte.totalConsultas === 0) return 0;
    return Math.round((this.reporte.respondidas / this.reporte.totalConsultas) * 100);
  }

  maxDetalle(): number {
    if (!this.reporte) return 1;
    return Math.max(...this.reporte.detalle.map(d => d.cantidad), 1);
  }

  // ─── RF27 – Eliminar consulta ─────────────────────────────────
  eliminarConsulta(id: number, event: Event): void {
    event.stopPropagation();
    if (!confirm('¿Eliminar este registro de consulta?')) return;

    this.historialService.eliminarConsulta(id).subscribe({
      next: () => {
        this.consultas = this.consultas.filter(c => c.id !== id);
        this.consultasFiltradas = this.consultasFiltradas.filter(c => c.id !== id);
      },
      error: () => {
        this.consultas = this.consultas.filter(c => c.id !== id);
        this.consultasFiltradas = this.consultasFiltradas.filter(c => c.id !== id);
      }
    });
  }

  // ─── RF28 – No respondidas ────────────────────────────────────
  cargarNoRespondidas(): void {
    this.cargando = true;
    this.historialService.consultasNoRespondidas().subscribe({
      next: (data) => { this.noRespondidas = data; this.cargando = false; },
      error: () => { this.cargando = false; }
    });
  }

  // ─── Helpers de UI ────────────────────────────────────────────
  toggleExpandir(id: number): void {
    this.consultaExpandida = this.consultaExpandida === id ? null : id;
  }

  formatearFecha(iso: string): string {
    if (!iso) return '';
    return new Date(iso).toLocaleDateString('es-PE', { day: '2-digit', month: 'short', year: 'numeric' });
  }

  formatearHora(iso: string): string {
    if (!iso) return '';
    return new Date(iso).toLocaleTimeString('es-PE', { hour: '2-digit', minute: '2-digit' });
  }
}
