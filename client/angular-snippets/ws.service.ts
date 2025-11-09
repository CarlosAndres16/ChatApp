import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';

export interface IncomingMsg { type: string; from: string; text: string; groupId?: number; }

@Injectable({ providedIn: 'root' })
export class WsService {
  private ws?: WebSocket;
  stream = new Subject<IncomingMsg>();

  connect(token: string, apiBase: string) {
    const wsUrl = apiBase.replace(/^http/i, 'ws') + '/ws/chat';
    this.ws = new WebSocket(wsUrl);
    this.ws.onopen = () => {
      this.ws?.send(JSON.stringify({type: 'AUTH', token}));
    };
    this.ws.onmessage = (ev) => {
      try { this.stream.next(JSON.parse(ev.data)); } catch {}
    };
  }

  sendToUser(to: string, text: string) {
    this.ws?.send(JSON.stringify({type: 'MSG_USER', to, text}));
  }

  sendToGroup(groupId: number, text: string) {
    this.ws?.send(JSON.stringify({type: 'MSG_GROUP', groupId, text}));
  }
}
