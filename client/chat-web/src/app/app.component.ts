import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';
import { WsService, IncomingMsg } from './ws.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
  <div *ngIf="!logged">
    <h3>Login</h3>
    <input placeholder="usuario" [(ngModel)]="u"> <input placeholder="clave" type="password" [(ngModel)]="p">
    <div style="margin:6px 0"><small>IPv4 del equipo:</small>
      <input placeholder="192.168.x.x" [(ngModel)]="ip" style="margin-left:6px"></div>
    <button (click)="doLogin()">Entrar</button>
    <div style="margin-top:8px">
      <button (click)="doRegister()" style="background:none;border:1px solid #1976d2;color:#1976d2;cursor:pointer;padding:4px 8px">Registrarse</button>
    </div>
    <div *ngIf="err" style="color:red">{{err}}</div>
  </div>
  <div *ngIf="logged">
    <h3>Bienvenido {{me}}</h3>
    <div style="display:flex; gap:12px">
      <div>
        <h4>Contactos</h4>
        <table class="contacts">
          <thead>
            <tr><th>Usuario</th><th>Estado</th><th></th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let c of contactos">
              <td>{{c.username}}</td>
              <td><span class="badge" [ngClass]="c.estado==='ACTIVO' ? 'ok':'off'">{{c.estado}}</span></td>
              <td><button (click)="selUser=c.username; selGroup=null">Chat</button></td>
            </tr>
          </tbody>
        </table>
        <div style="margin-top:8px">
          <input placeholder="agregar usuario" [(ngModel)]="nuevoContacto">
          <button (click)="addContacto()">Agregar</button>
        </div>
      </div>
      <div>
        <h4>Grupos</h4>
        <div *ngFor="let g of grupos" (click)="selGroup=g; selUser=null" style="cursor:pointer">{{g.nombre}}</div>
        <input placeholder="nuevo grupo" [(ngModel)]="nuevoGrupo">
        <input placeholder="miembros (separados por coma)" [(ngModel)]="miembrosGrupo">
        <button (click)="crearGrupo()">Crear</button>
      </div>
      <div style="flex:1">
        <h4>Chat</h4>
        <div class="chat-box" style="height:280px; overflow:auto">
          <div *ngFor="let m of msgs">{{m.from}}: {{m.text}}</div>
        </div>
        <input style="width:80%" [(ngModel)]="texto"> <button (click)="enviar()">Enviar</button>
        <div style="margin-top:8px; color:#666">Destino: {{selUser || (selGroup?.nombre||'--')}} </div>
      </div>
    </div>
  </div>
  `
})
export class AppComponent {
  u = ''; p = ''; me = ''; err=''; logged=false; token='';
  contactos: any[] = []; grupos: any[] = [];
  selUser: string | null = null; selGroup: any = null;
  msgs: IncomingMsg[] = []; texto='';
  nuevoContacto=''; nuevoGrupo=''; miembrosGrupo='';
  ip='';

  api = new ApiService();
  ws = new WsService();

  constructor() {
    this.ws.stream.subscribe(m => { if (m.type==='MSG') this.msgs.push(m); });
  }

  async doRegister() {
    if (!this.u?.trim() || !this.p?.trim() || !this.ip?.trim()) {
      this.err = 'Coloca usuario, contraseña e IPv4 para registrarte';
      return;
    }
    try {
      await this.api.register(this.u.trim(), this.p.trim(), this.ip.trim());
      this.err = 'Registrado';
    } catch(e:any){
      this.err = e?.message || 'Registro falló';
    }
  }

  async doLogin() {
    try {
      if (!this.u?.trim() || !this.p?.trim() || !this.ip?.trim()) { this.err = 'Ingresa usuario, contraseña e IPv4'; return; }
      const r = await this.api.login(this.u, this.p, this.ip);
      this.token = r.token; this.me = r.username; this.logged = true;
      this.ws.connect(this.token, this.api.base);
      await this.refresh();
    } catch(e:any) { this.err = e.message || 'error'; }
  }

  async refresh() {
    this.contactos = await this.api.listContacts();
    this.grupos = await this.api.listGroups();
  }

  async addContacto() {
    if (!this.nuevoContacto) return;
    await this.api.addContact(this.nuevoContacto); this.nuevoContacto=''; this.refresh();
  }

  async crearGrupo() {
    const miembros = this.miembrosGrupo.split(',').map(s=>s.trim()).filter(Boolean);
    await this.api.createGroup(this.nuevoGrupo, miembros);
    this.nuevoGrupo=''; this.miembrosGrupo=''; this.refresh();
  }

  enviar() {
    if (!this.texto) return;
    if (this.selUser) this.ws.sendToUser(this.selUser, this.texto);
    else if (this.selGroup) this.ws.sendToGroup(this.selGroup.id, this.texto);
    this.texto='';
  }
}
