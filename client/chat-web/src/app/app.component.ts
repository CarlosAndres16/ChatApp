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
    <input placeholder="usuario" [(ngModel)]="u"> 
    <input placeholder="clave" type="password" [(ngModel)]="p">
    <button (click)="doLogin()">Entrar</button>
    <div style="margin-top:8px">
      <button (click)="doRegister()" style="background:none;border:1px solid #1976d2;color:#1976d2;cursor:pointer;padding:4px 8px">Registrarse</button>
    </div>
    <div *ngIf="err" style="color:red">{{err}}</div>
  </div>

  <div *ngIf="logged">
    <h3>Bienvenido {{me}}</h3>
    <!-- Boton para salir -->
    <button (click)="logout()" style="margin-left:10px; padding:4px 8px; cursor:pointer; background:#f44336; color:white; border:none; border-radius:4px">
      SALIR
    </button>

    <div style="display:flex; gap:12px;">

      <!-- Columna 1: Contactos -->
      <div style="flex:0 0 250px">
        <h4>Contactos</h4>
        <table class="contacts">
          <thead>
            <tr><th>Usuario</th><th>Estado</th><th></th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let c of contactos">
              <td>{{c.username}}</td>
              <td><span class="badge" [ngClass]="c.estado==='ACTIVO' ? 'ok':'off'">{{c.estado}}</span></td>
              <td><button (click)="seleccionarUsuario(c.username)">Chat</button></td>
            </tr>
          </tbody>
        </table>
        <div style="margin-top:8px">
          <input placeholder="agregar usuario" [(ngModel)]="nuevoContacto">
          <button (click)="addContacto()">Agregar</button>
        </div>
      </div>

      <!-- Columna 2: Grupos -->
      <div style="flex:0 0 250px">
        <h4>Grupos</h4>
        <table class="contacts">
          <thead>
            <tr>
              <th>Nombre</th>
              <th>Miembros</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let g of grupos">
              <td>{{ g.nombre }}</td>
              <td>{{ g.miembros?.length }}</td>
              <td>
                <button (click)="verMiembrosGrupo(g)">Ver miembros</button>
                 <button (click)="seleccionarGrupo(g)" style="margin-left:4px">Chat</button>
              </td>
            </tr>
          </tbody>
        </table>

        <button (click)="mostrarModalGrupo = true" style="margin-top:10px; padding:4px 8px; cursor:pointer">
          Crear grupo
        </button>
      </div>

      <!-- Columna 3: Chat -->
      <div style="flex:1">
        <h4>Chat</h4>
        <div class="chat-box" style="height:280px; overflow:auto">
          <div *ngFor="let m of msgs"
               [ngStyle]="{'text-align': m.from === me ? 'right' : 'left',
                           'color': m.from === me ? 'blue' : 'black',
                           'margin':'4px 0'}">
            <strong>{{m.from}}:</strong> {{m.text}}
          </div>
        </div>
        <input style="width:80%" [(ngModel)]="texto"> 
        <button (click)="enviar()">Enviar</button>
        <div style="margin-top:8px; color:#666">Destino: {{selUser || (selGroup?.nombre||'--')}} </div>
      </div>

    </div>

    <!-- MODAL CREAR GRUPO -->
    <div *ngIf="mostrarModalGrupo"
         style="position:fixed; top:0; left:0; width:100%; height:100%; background:rgba(0,0,0,0.4); display:flex; justify-content:center; align-items:center;">
      <div style="background:white; padding:20px; border-radius:8px; width:400px; max-height:80%; overflow:auto;">
        <h3>Nuevo grupo</h3>
        <label>Nombre del grupo:</label>
        <input style="width:100%; margin-bottom:10px" [(ngModel)]="nuevoGrupo">
        <h4>Miembros</h4>
        <div *ngFor="let c of contactos"
             (click)="toggleMiembroClick(c.username)"
             [ngStyle]="{
               'cursor': 'pointer',
               'padding': '4px 8px',
               'margin':'3px 0',
               'border-radius':'6px',
               'background': miembrosSeleccionados.includes(c.username) ? '#1976d2' : '#eee',
               'color': miembrosSeleccionados.includes(c.username) ? 'white' : 'black'
             }">
          {{c.username}}
        </div>
        <div style="margin-top:12px; text-align:right">
          <button (click)="crearGrupo()" style="margin-right:6px">Crear</button>
          <button (click)="cerrarModal()">Cancelar</button>
        </div>
      </div>
    </div>
    <!-- FIN MODAL -->

    <!-- MODAL MIEMBROS DE GRUPO -->
    <div *ngIf="mostrarModalMiembros"
         style="position:fixed; top:0; left:0; width:100%; height:100%; background:rgba(0,0,0,0.4); display:flex; justify-content:center; align-items:center;">
      <div style="background:white; padding:20px; border-radius:8px; width:350px; max-height:80%; overflow:auto;">
        <h3>Miembros de {{ grupoSeleccionado?.nombre }}</h3>
        <ul>
          <li *ngFor="let m of grupoSeleccionado?.miembros">
            {{ m }}
          </li>
        </ul>
        <div style="text-align:right; margin-top:10px">
          <button (click)="cerrarModalMiembros()">Cerrar</button>
        </div>
      </div>
    </div>
    <!-- FIN MODAL -->

  </div>
  `
})
export class AppComponent {
  u = ''; p = ''; me = ''; err=''; logged=false; token='';
  contactos: any[] = []; grupos: any[] = [];
  selUser: string | null = null; selGroup: any = null;
  msgs: IncomingMsg[] = []; texto='';
  nuevoContacto=''; nuevoGrupo=''; miembrosGrupo='';
  historialUsuarios: Record<string, IncomingMsg[]> = {};
  historialGrupos: Record<number, IncomingMsg[]> = {};
  miembrosSeleccionados: string[] = [];
  mostrarModalGrupo = false;
  mostrarModalMiembros = false;
grupoSeleccionado: any = null;
  //ip='';

  api = new ApiService();
  ws = new WsService();

  constructor() {
    //this.ws.stream.subscribe(m => { if (m.type==='MSG') this.msgs.push(m); });
    this.ws.stream.subscribe(m => {
  if (m.type === 'MSG') {

    if (m.groupId) {
      // Mensaje para un grupo
      if (!this.historialGrupos[m.groupId]) {
        this.historialGrupos[m.groupId] = [];
      }
      this.historialGrupos[m.groupId].push(m);

    } else {
      // Mensaje directo a usuario
      const from = m.from;
      if (!this.historialUsuarios[from]) {
        this.historialUsuarios[from] = [];
      }
      this.historialUsuarios[from].push(m);
    }

    this.cargarConversacionActual();
  }
});
  }
    // Actualiza la vista de mensajes según la conversación seleccionada
  cargarConversacionActual() {
  if (this.selUser) {
    this.msgs = this.historialUsuarios[this.selUser] || [];
  } else if (this.selGroup) {
    this.msgs = this.historialGrupos[this.selGroup.id] || [];
  } else {
    this.msgs = [];
  }
}

  async doRegister() {
    if (!this.u?.trim() || !this.p?.trim() /*|| !this.ip?.trim()*/) {
      //this.err = 'Coloca usuario, contraseña e IPv4 para registrarte';
      this.err = 'Coloca usuario y contraseña para registrarte';
      return;
    }
    try {
      await this.api.register(this.u.trim(), this.p.trim()/*, this.ip.trim()*/);
      this.err = 'Registrado';
    } catch(e:any){
      this.err = e?.message || 'Registro falló';
    }
  }

  async doLogin() {
    try {
      //if (!this.u?.trim() || !this.p?.trim() || !this.ip?.trim()) { this.err = 'Ingresa usuario, contraseña e IPv4'; return; }
      if (!this.u?.trim() || !this.p?.trim()) {
        this.err = 'Ingresa usuario y contraseña';
         return;
        }
      //const r = await this.api.login(this.u, this.p, this.ip);
      const r = await this.api.login(this.u, this.p);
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
  if (!this.nuevoGrupo.trim()) {
    alert("Coloca un nombre para el grupo");
    return;
  }

  if (this.miembrosSeleccionados.length === 0) {
    alert("Selecciona al menos un miembro");
    return;
  }

  await this.api.createGroup(this.nuevoGrupo, this.miembrosSeleccionados);

  this.nuevoGrupo = '';
  this.miembrosSeleccionados = [];
  this.mostrarModalGrupo = false;

  await this.refresh();
}

enviar() {
  if (!this.texto) return;

  const outgoing: IncomingMsg = {
    type: 'MSG',
    from: this.me,
    text: this.texto,
    groupId: this.selGroup?.id  // si es grupo, groupId tiene valor
  };

  // Guardar en historial según destino
  if (this.selGroup) {
    // Mensaje para grupo
    if (!this.historialGrupos[this.selGroup.id]) {
      this.historialGrupos[this.selGroup.id] = [];
    }
    this.historialGrupos[this.selGroup.id].push(outgoing);
  } else if (this.selUser) {
    // Mensaje directo a usuario
    if (!this.historialUsuarios[this.selUser]) {
      this.historialUsuarios[this.selUser] = [];
    }
    this.historialUsuarios[this.selUser].push(outgoing);
  }

  // Recargar vista
  this.cargarConversacionActual();

  // Enviar por WebSocket
  if (this.selGroup) {
    this.ws.sendToGroup(this.selGroup.id, this.texto);
  } else if (this.selUser) {
    this.ws.sendToUser(this.selUser, this.texto);
  }

  this.texto = '';
}

// Maneja la selección de usuario o grupo y carga la conversación correspondiente
seleccionarUsuario(username: string) {
  this.selUser = username;
  this.selGroup = null;
  this.cargarConversacionActual();
}
// Maneja la selección de grupo y carga la conversación correspondiente
seleccionarGrupo(g: any) {
  this.selGroup = g;
  this.selUser = null;
  this.cargarConversacionActual();
}


// Maneja la selección y deselección de miembros para un nuevo grupo
toggleMiembroClick(username: string) {
  if (this.miembrosSeleccionados.includes(username)) {
    // Quitar si ya estaba seleccionado
    this.miembrosSeleccionados = this.miembrosSeleccionados.filter(u => u !== username);
  } else {
    // Agregar si no estaba
    this.miembrosSeleccionados.push(username);
  }
}
cerrarModal() {
  this.mostrarModalGrupo = false;
  this.nuevoGrupo = '';
  this.miembrosSeleccionados = [];
}
verMiembrosGrupo(g: any) {
  this.grupoSeleccionado = g;
  this.mostrarModalMiembros = true;
}

cerrarModalMiembros() {
  this.mostrarModalMiembros = false;
  this.grupoSeleccionado = null;
}

logout() {
  this.logged = false;  // vuelve a la pantalla de login
  this.token = '';
  this.me = '';
  this.u = '';
  this.p = '';
  this.err = '';
  this.contactos = [];
  this.grupos = [];
  this.selUser = null;
  this.selGroup = null;
  this.msgs = [];
  this.historialUsuarios = {};
  this.historialGrupos = {};
  this.miembrosSeleccionados = [];
  this.mostrarModalGrupo = false;
  this.mostrarModalMiembros = false;


}


}
