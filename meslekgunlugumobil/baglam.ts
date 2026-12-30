import { createContext, useContext } from "react";
import { Alert } from "react-native";
import { Gunluk, Profil } from "./api";

export const PAYLASILAN_GUNLUK = /^\s*(?:https?:\/\/[^\s/]+)?\/gunluk\/(\d{1,9})\/?\s*$/;

export type Ekran = {
  ad: string;
  gunlukId?: number;
  gunluk?: Gunluk;
  kullaniciAdi?: string;
  aranan?: string;
  sekme?: string;
};

type Uygulama = {
  ben: Profil | null;
  koyu: boolean;
  okunmamis: { bildirim: number; mesaj: number };
  git: (ekran: Ekran) => void;
  geri: () => void;
  anaEkranaGit: (ekran: Ekran) => void;
  uyar: (mesaj: string) => void;
  girisYapildi: (token: string) => Promise<void>;
  cikis: () => void;
  beniYenile: () => Promise<Profil>;
  sayilariYenile: () => void;
  temaDegistir: () => void;
  paylas: (gunluk: Gunluk) => void;
  fotoGoster: (adres: string) => void;
};

export const UygulamaBaglami = createContext<Uygulama>(null!);

export function useUygulama() {
  return useContext(UygulamaBaglami);
}

export function mesajOzeti(icerik: string) {
  return PAYLASILAN_GUNLUK.test(icerik) ? "Paylaşılan günlük" : icerik;
}

export function onayla(baslik: string, metin: string, dugme: string, evet: () => void) {
  Alert.alert(baslik, metin, [{ text: "Vazgeç" }, { text: dugme, onPress: evet }]);
}
