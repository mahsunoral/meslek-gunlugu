export const SUNUCU_ADRESI = "http://13.48.6.142:8080";

export type Meslek = {
  id: number;
  ad: string;
};

export type Kisi = {
  id: number;
  adSoyad: string;
  kullaniciAdi: string;
  meslekAdi: string | null;
  profilFotoUrl: string | null;
  kendisi: boolean;
  takipDurumu: string;
  premium: boolean;
};

export type Gunluk = {
  id: number;
  yazar: Kisi;
  icerik: string;
  fotoUrl: string | null;
  ekFotolar: string[];
  durum: string;
  yayinZamani: string;
  olusturmaZamani: string;
  guncellemeZamani: string | null;
  takdirSayisi: number;
  yorumSayisi: number;
  yenidenPaylasimSayisi: number;
  takdirEdildi: boolean;
  yenidenPaylasildi: boolean;
  kaydedildi: boolean;
  kendisininMi: boolean;
  duzenlendi: boolean;
  yenidenPaylasan: Kisi | null;
};

export type Yorum = {
  id: number;
  yazar: Kisi;
  icerik: string;
  olusturmaZamani: string;
  silebilir: boolean;
};

export type ProfilYorumu = {
  yorum: Yorum;
  gunluk: Gunluk;
};

export type Profil = {
  id: number;
  adSoyad: string;
  kullaniciAdi: string;
  meslek: Meslek | null;
  deneyimYili: number | null;
  biyografi: string | null;
  konum: string | null;
  uzmanlikAlanlari: string[];
  profilFotoUrl: string | null;
  kapakFotoUrl: string | null;
  premium: boolean;
  gunlukSayisi: number;
  takipciSayisi: number;
  takipEdilenSayisi: number;
  kendisi: boolean;
  takipDurumu: string;
  icerikGorunur: boolean;
};

export type Bildirim = {
  id: number;
  tur: string;
  tetikleyen: Kisi;
  gunlukId: number | null;
  gunlukOzeti: string | null;
  yorumIcerigi: string | null;
  takipIstegiId: number | null;
  okundu: boolean;
  olusturmaZamani: string;
};

export type SohbetOzeti = {
  id: number;
  karsiKullanici: Kisi;
  sonMesaj: string | null;
  sonMesajZamani: string;
  sonMesajBenden: boolean;
  okunmamisSayisi: number;
};

export type Mesaj = {
  id: number;
  gonderen: Kisi;
  aliciKullaniciAdi: string;
  icerik: string;
  benden: boolean;
  bildirimGoster: boolean;
  olusturmaZamani: string;
};

export type Trend = {
  kelime: string;
  aramaMetni: string;
  aciklama: string;
  gunlukSayisi: number;
  kisiSayisi: number;
};

export type Ayar = {
  gizliProfil: boolean;
  kullaniciAdi: string;
  yorumBildirimi: boolean;
  takdirBildirimi: boolean;
  mesajBildirimi: boolean;
  dil: string | null;
};

export type Foto = {
  uri: string;
  mimeType?: string;
};

let token = "";
let oturumBitti = () => {};

export function oturumAyarla(yeniToken: string, bitince: () => void) {
  token = yeniToken;
  oturumBitti = bitince;
}

export function fotoEkle(form: FormData, alan: string, foto: Foto) {
  const tur = foto.mimeType ?? "image/jpeg";
  form.append(alan, { uri: foto.uri, name: "foto", type: tur } as any);
}

function formGonder(adres: string, yontem: string, form: FormData) {
  return new Promise<{ status: number; ok: boolean; json: () => any }>((tamam, hata) => {
    const gonderim = new XMLHttpRequest();
    gonderim.open(yontem, adres);
    if (token) gonderim.setRequestHeader("Authorization", "Bearer " + token);
    gonderim.onload = () =>
      tamam({
        status: gonderim.status,
        ok: gonderim.status < 400,
        json: () => JSON.parse(gonderim.responseText),
      });
    gonderim.onerror = hata;
    gonderim.send(form);
  });
}

export async function istek(adres: string, yontem = "GET", veri?: object) {
  const basliklar: Record<string, string> = {};
  if (token) basliklar["Authorization"] = "Bearer " + token;
  if (veri) basliklar["Content-Type"] = "application/json";

  let cevap;
  let sonuc;
  try {
    cevap =
      veri instanceof FormData
        ? await formGonder(SUNUCU_ADRESI + "/api" + adres, yontem, veri)
        : await fetch(SUNUCU_ADRESI + "/api" + adres, {
            method: yontem,
            headers: basliklar,
            body: JSON.stringify(veri),
          });
    sonuc = await cevap.json();
  } catch {
    throw new Error("Sunucuya ulaşılamadı, internetini kontrol edip tekrar dene");
  }

  if (cevap.status === 401 && token) oturumBitti();
  if (!cevap.ok) {
    const alanHatalari: string[] = Object.values(sonuc.alanHatalari ?? {});
    throw new Error(alanHatalari[0] ?? sonuc.mesaj);
  }
  return sonuc;
}
