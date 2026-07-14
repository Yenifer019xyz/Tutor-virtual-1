import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';

export interface Consulta {
  id: number;
  pregunta: string;
  respuesta: string;
  fechaHora: string;               // "2025-06-29T14:30:00"
  respondidaCorrectamente: boolean;
  tramiteRelacionado?: string;
}

export interface EstadisticaTramite {
  tramite: string;
  cantidad: number;
}

export interface ReporteConsultas {
  periodo: string;
  totalConsultas: number;
  respondidas: number;
  noRespondidas: number;
  detalle: { fecha: string; cantidad: number }[];
}

@Injectable({ providedIn: 'root' })
export class HistorialService {

  // ✅ El backend usa /api/consultas (no /api/historial)
  private apiUrl = 'http://localhost:8080/api/consultas';

  constructor(private http: HttpClient) {}

  // RF22 – listar todas las consultas
  listarConsultas(): Observable<Consulta[]> {
    return this.http.get<Consulta[]>(this.apiUrl);
  }

  // RF24 – buscar por palabra clave
  // ✅ El backend espera ?palabra= (no ?q=)
  buscarConsultas(keyword: string): Observable<Consulta[]> {
    const params = new HttpParams().set('palabra', keyword);
    return this.http.get<Consulta[]>(`${this.apiUrl}/buscar`, { params });
  }

  // RF25 – estadísticas de trámites más consultados
  // ✅ El backend devuelve [{ tramite, totalConsultas }] → mapeamos a { tramite, cantidad }
  estadisticasTramites(): Observable<EstadisticaTramite[]> {
    return this.http.get<any[]>(`${this.apiUrl}/estadisticas`).pipe(
      map(data => data.map(item => ({
        tramite: item.tramite ?? 'Sin clasificar',
        cantidad: item.totalConsultas ?? 0
      })))
    );
  }

  // RF26 – reporte por período
  // ✅ El backend devuelve List<Consulta>; construimos el resumen aquí en el frontend
  reportePorPeriodo(periodo: 'dia' | 'semana' | 'mes'): Observable<ReporteConsultas> {
    const params = new HttpParams().set('periodo', periodo);
    return this.http.get<Consulta[]>(`${this.apiUrl}/reporte`, { params }).pipe(
      map(consultas => this.construirReporte(consultas, periodo))
    );
  }

  // RF27 – eliminar registro
  eliminarConsulta(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`);
  }

  // RF28 – consultas no respondidas
  consultasNoRespondidas(): Observable<Consulta[]> {
    return this.http.get<Consulta[]>(`${this.apiUrl}/no-respondidas`);
  }

  // ─── Helper: construir objeto de reporte a partir de la lista del backend ──
  private construirReporte(consultas: Consulta[], periodo: string): ReporteConsultas {
    const respondidas   = consultas.filter(c => c.respondidaCorrectamente).length;
    const noRespondidas = consultas.filter(c => !c.respondidaCorrectamente).length;

    // Agrupar por día para el gráfico
    const porDia: Record<string, number> = {};
    for (const c of consultas) {
      const fecha = new Date(c.fechaHora);
      let clave: string;

      if (periodo === 'dia') {
        clave = fecha.toLocaleTimeString('es-PE', { hour: '2-digit' }) + 'h';
      } else if (periodo === 'semana') {
        clave = fecha.toLocaleDateString('es-PE', { weekday: 'short' });
      } else {
        clave = fecha.toLocaleDateString('es-PE', { day: '2-digit', month: 'short' });
      }

      porDia[clave] = (porDia[clave] ?? 0) + 1;
    }

    const detalle = Object.entries(porDia).map(([fecha, cantidad]) => ({ fecha, cantidad }));

    return {
      periodo,
      totalConsultas: consultas.length,
      respondidas,
      noRespondidas,
      detalle
    };
  }
}
