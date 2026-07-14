import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  
  private apiUrl = 'http://localhost:8080/api/chat';

  constructor(private http: HttpClient) {}

  preguntar(pregunta: string): Observable<{ respuesta: string }> {
    return this.http.post<{ respuesta: string }>(
      `${this.apiUrl}/preguntar`,
      { pregunta }
    );
  }

  // ✅ Endpoint ANTIGUO (para compatibilidad)
  descargarRespuesta(pregunta: string, respuesta: string): Observable<Blob> {
    return this.http.post(
      `${this.apiUrl}/descargar-respuesta`,
      { pregunta, respuesta },
      { responseType: 'blob' }
    );
  }

  // ✅ NUEVO: Descargar conversación completa
  descargarConversacionCompleta(mensajes: Array<{ tipo: string, texto: string }>): Observable<Blob> {
    return this.http.post(
      `${this.apiUrl}/descargar-conversacion`,
      { mensajes },
      { responseType: 'blob' }
    );
  }
}