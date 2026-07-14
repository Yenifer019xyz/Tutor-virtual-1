import { Routes } from '@angular/router';

import { Home } from './pages/home/home';
import { AdminLogin } from './pages/home/admin-login/admin-login';
import { AdminRegister } from './pages/admin-register/admin-register';
import { AdminDashboard } from './pages/admin-dashboard/admin-dashboard';
import { UploadDocuments } from './pages/upload-documents/upload-documents';
import { ChatTutor } from './pages/chat-tutor/chat-tutor';
import { ForgotPassword } from './pages/forgot-password/forgot-password';
import { ResetPassword } from './pages/reset-password/reset-password';
import { HistorialConsultas } from './pages/historial-consultas/historial-consultas';
import { Categorias } from './pages/categorias/categorias';
import { Perfil } from './pages/perfil/perfil';

import { AuthGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: '', component: Home },
  { path: '', redirectTo: 'admin-login', pathMatch: 'full' },

  { path: 'admin-login', component: AdminLogin },
  { path: 'admin-register', component: AdminRegister },
  { path: 'forgot-password', component: ForgotPassword },
  { path: 'reset-password', component: ResetPassword },

  {
    path: 'admin-dashboard',
    component: AdminDashboard,
    canActivate: [AuthGuard]
  },
  {
    path: 'admin-upload',
    component: UploadDocuments,
    canActivate: [AuthGuard]
  },
  {
    path: 'historial-consultas',
    component: HistorialConsultas,
    canActivate: [AuthGuard]
  },
  {
    path: 'categorias',
    component: Categorias,
    canActivate: [AuthGuard]
  },
  {
    path: 'perfil',
    component: Perfil,
    canActivate: [AuthGuard]
  },

  { path: 'chat-tutor', component: ChatTutor },

  { path: '**', redirectTo: '' }
];