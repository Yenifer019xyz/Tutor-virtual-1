// src/app/chat-tutor/chat-tutor.component.ts
import { Component } from '@angular/core';
import { Footer } from "../../shared/footer/footer";
import { Navbar } from "../../shared/navbar/navbar";

import { ChatMessage } from '../models/chat-message.model';
import { CommonModule } from '@angular/common'; // Import CommonModule for directives
import { FormsModule } from '@angular/forms'; // Import FormsModule for ngModel

@Component({
  selector: 'app-chat-tutor',
  imports: [Footer, Navbar, CommonModule, FormsModule], // Add CommonModule and FormsModule
  templateUrl: './chat-tutor.html',
  styleUrl: './chat-tutor.scss',
  standalone: true,
})
export class ChatTutor {
  messages: ChatMessage[] = []; // Chat starts empty
  newMessageText: string = '';

  sendMessage(): void {
    if (this.newMessageText.trim()) {
      // Add user message
      this.messages.push({
        text: this.newMessageText,
        sender: 'user',
        timestamp: new Date()
      });
      const userQuery = this.newMessageText;
      this.newMessageText = ''; // Clear input field
      
      // Simulate a coherent bot response (replace with API call for real AI)
      this.simulateBotResponse(userQuery);
    }
  }

  simulateBotResponse(query: string): void {
    let botResponse = 'Lo siento, no tengo una respuesta programada para eso.';
    
    if (query.toLowerCase().includes('constancia')) {
      botResponse = 'Para obtener una constancia de estudios: 1. Solicitar en secretaría académica 2. Presentar recibo de matrícula vigente 3. Pagar el derecho correspondiente 4. Recoger el mismo día.';
    }

    setTimeout(() => { // Simulate API latency
      this.messages.push({
        text: botResponse,
        sender: 'bot',
        timestamp: new Date()
      });
      // Logic to scroll to the bottom of the chat can be added here
    }, 1000);
  }
}
