import { Client } from "@stomp/stompjs";
import { Mesaj, SUNUCU_ADRESI } from "./api";

type Dinleyici = (mesaj: Mesaj) => void;

const dinleyiciler = new Set<Dinleyici>();
let istemci: Client | null = null;

export function mesajDinle(dinleyici: Dinleyici) {
  dinleyiciler.add(dinleyici);
  return () => {
    dinleyiciler.delete(dinleyici);
  };
}

export function soketBaslat(token: string, bildirimGeldi: () => void) {
  const yeni = new Client({
    brokerURL: SUNUCU_ADRESI.replace("http", "ws") + "/ws",
    connectHeaders: { Authorization: "Bearer " + token },
    reconnectDelay: 5000,
    heartbeatIncoming: 0,
    heartbeatOutgoing: 0,
    forceBinaryWSFrames: true,
    appendMissingNULLonIncoming: true,
  });
  yeni.onConnect = () => {
    yeni.subscribe("/user/queue/mesajlar", (ileti) => {
      const mesaj = JSON.parse(ileti.body);
      dinleyiciler.forEach((dinleyici) => dinleyici(mesaj));
    });
    yeni.subscribe("/user/queue/bildirimler", bildirimGeldi);
  };
  yeni.activate();
  istemci = yeni;
}

export function soketDurdur() {
  istemci?.deactivate();
  istemci = null;
}
