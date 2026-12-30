import { SUNUCU_ADRESI } from "./api";

const AYLAR = ["Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"];
const GUNLER = ["Paz", "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt"];
const GUN = 24 * 60 * 60 * 1000;

let saatFarki = 0;

function oku(zaman: string) {
  return Date.parse(zaman.slice(0, 19) + "Z");
}

export async function saatFarkiniOgren() {
  try {
    const cevap = await fetch(SUNUCU_ADRESI + "/api/profil");
    saatFarki = Date.now() - oku((await cevap.json()).zaman);
  } catch {
    saatFarki = 0;
  }
}

function gunFarki(tarih: Date) {
  const gun = new Date(tarih.getFullYear(), tarih.getMonth(), tarih.getDate());
  return Math.round((new Date().setHours(0, 0, 0, 0) - gun.getTime()) / GUN);
}

function gunVeAy(tarih: Date) {
  const metin = `${tarih.getDate()} ${AYLAR[tarih.getMonth()]}`;
  const buYil = tarih.getFullYear() === new Date().getFullYear();
  return buYil ? metin : `${metin} ${tarih.getFullYear()}`;
}

export function saat(zaman: string) {
  const tarih = new Date(oku(zaman) + saatFarki);
  const ikiHane = (sayi: number) => String(sayi).padStart(2, "0");
  return `${ikiHane(tarih.getHours())}:${ikiHane(tarih.getMinutes())}`;
}

export function once(zaman: string) {
  const tarih = new Date(oku(zaman) + saatFarki);
  const dakika = Math.floor((Date.now() - tarih.getTime()) / 60000);
  const gun = gunFarki(tarih);

  if (dakika < 1) return "Az önce";
  if (dakika < 60) return `${dakika} dakika önce`;
  if (gun === 0) return `${Math.floor(dakika / 60)} saat önce`;
  if (gun === 1) return "Dün";
  if (gun < 7) return `${gun} gün önce`;
  return gunVeAy(tarih);
}

export function sohbetZamani(zaman: string) {
  const tarih = new Date(oku(zaman) + saatFarki);
  const gun = gunFarki(tarih);

  if (gun === 0) return saat(zaman);
  if (gun === 1) return "Dün";
  if (gun < 7) return GUNLER[tarih.getDay()];
  return gunVeAy(tarih);
}
