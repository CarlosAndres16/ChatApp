import { Injectable } from '@angular/core';

export interface LoginRes { token: string; userId: number; username: string; pending: number; }

@Injectable({ providedIn: 'root' })
export class ApiService {
  base: string;
  token: string | null = null;

  private headers() {
    const h: any = {'Content-Type': 'application/json'};
    if (this.token) h['X-Auth'] = this.token;
    return h;
  }

  constructor(){
    const loc = window.location;
    this.base = (loc.port === '8080') ? `${loc.protocol}//${loc.host}` : `${loc.protocol}//${loc.hostname}:8080`;
  }

  async register(username: string, password: string, ipv4: string) {
    const r = await fetch(`${this.base}/api/auth/register`, {method: 'POST', headers: this.headers(), body: JSON.stringify({username, password, ipv4})});
    if (!r.ok) throw new Error('Registro falló');
  }

  async login(username: string, password: string, ipv4?: string): Promise<LoginRes> {
    const body: any = {username, password}; if (ipv4 && ipv4.trim()) body.ipv4 = ipv4.trim();
    const r = await fetch(`${this.base}/api/auth/login`, {method: 'POST', headers: this.headers(), body: JSON.stringify(body)});
    if (!r.ok) throw new Error('Login falló');
    const data = await r.json();
    this.token = data.token;
    return data;
  }

  async listContacts() {
    const r = await fetch(`${this.base}/api/contacts`, {headers: this.headers()});
    return r.json();
  }

  async addContact(username: string) {
    return fetch(`${this.base}/api/contacts`, {method: 'POST', headers: this.headers(), body: JSON.stringify({username})});
  }

  async listGroups() {
    const r = await fetch(`${this.base}/api/groups`, {headers: this.headers()});
    return r.json();
  }

  async createGroup(nombre: string, miembros: string[]) {
    return fetch(`${this.base}/api/groups`, {method: 'POST', headers: this.headers(), body: JSON.stringify({nombre, miembros})});
  }
}
