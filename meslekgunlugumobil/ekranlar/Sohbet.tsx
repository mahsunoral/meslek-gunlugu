import { useEffect, useState } from "react";
import { FlatList, Pressable, Text, View } from "react-native";
import { istek, Mesaj, Profil } from "../api";
import { PAYLASILAN_GUNLUK, useUygulama } from "../baglam";
import Avatar from "../bilesenler/Avatar";
import Buton from "../bilesenler/Buton";
import Girdi from "../bilesenler/Girdi";
import PaylasilanGunluk from "../bilesenler/PaylasilanGunluk";
import Simge from "../bilesenler/Simge";
import { mesajDinle } from "../soket";
import { useTema } from "../tema";
import { saat } from "../zaman";

export default function Sohbet({ kullaniciAdi }: { kullaniciAdi: string }) {
  const { git, geri, uyar, sayilariYenile } = useUygulama();
  const { renk, stil } = useTema();
  const [karsi, setKarsi] = useState<Profil | null>(null);
  const [cevrimici, setCevrimici] = useState(false);
  const [mesajlar, setMesajlar] = useState<Mesaj[]>([]);
  const [sayfa, setSayfa] = useState(0);
  const [sonSayfa, setSonSayfa] = useState(true);
  const [yeniMesaj, setYeniMesaj] = useState("");
  const [bekliyor, setBekliyor] = useState(true);
  const [hata, setHata] = useState("");

  const adres = `/sohbetler/${kullaniciAdi}`;

  function ekle(gelenler: Mesaj[]) {
    setMesajlar((eskiler) => {
      const yeniler = gelenler.filter((m) => !eskiler.some((e) => e.id === m.id));
      return [...eskiler, ...yeniler].sort((a, b) => b.id - a.id);
    });
  }

  async function mesajlariGetir(yeniSayfa: number) {
    setBekliyor(true);
    try {
      const sonuc = await istek(`${adres}/mesajlar?boyut=50&sayfa=${yeniSayfa}`);
      ekle(sonuc.icerik);
      setSonSayfa(sonuc.sonSayfa);
      setSayfa(yeniSayfa);
      setHata("");
      sayilariYenile();
    } catch (hata: any) {
      setHata(hata.message);
    }
    setBekliyor(false);
  }

  async function kisiyiGetir() {
    try {
      setKarsi(await istek(`/kullanicilar/${kullaniciAdi}`));
      setCevrimici(await istek(`${adres}/cevrimici`));
    } catch {
      setCevrimici(false);
    }
  }

  async function yeniMesajGeldi(mesaj: Mesaj) {
    const kisi = mesaj.benden ? mesaj.aliciKullaniciAdi : mesaj.gonderen.kullaniciAdi;
    if (kisi !== kullaniciAdi) return;
    ekle([mesaj]);
    if (mesaj.benden) return;
    await istek(`${adres}/mesajlar?boyut=1`).catch(() => {});
    sayilariYenile();
  }

  useEffect(() => {
    kisiyiGetir();
    mesajlariGetir(0);
    return mesajDinle(yeniMesajGeldi);
  }, []);

  async function gonder() {
    setBekliyor(true);
    try {
      ekle([await istek(`${adres}/mesajlar`, "POST", { icerik: yeniMesaj.trim() })]);
      setYeniMesaj("");
    } catch (hata: any) {
      uyar(hata.message);
    }
    setBekliyor(false);
  }

  function mesajBalonu(mesaj: Mesaj) {
    const gunlukId = mesaj.icerik.match(PAYLASILAN_GUNLUK)?.[1];
    const yaziRengi = mesaj.benden ? "#FFFFFF" : renk.metin;

    return (
      <View style={{ alignSelf: mesaj.benden ? "flex-end" : "flex-start", maxWidth: "80%" }}>
        {gunlukId ? (
          <PaylasilanGunluk gunlukId={Number(gunlukId)} />
        ) : (
          <View style={[stil.kutu, { padding: 12 }, mesaj.benden && { backgroundColor: renk.ana }]}>
            <Text style={[stil.metin, { color: yaziRengi }]}>{mesaj.icerik}</Text>
          </View>
        )}
        <Text style={[stil.soluk, { fontSize: 11, alignSelf: "flex-end" }]}>
          {saat(mesaj.olusturmaZamani)}
        </Text>
      </View>
    );
  }

  const bilgiler = [karsi?.meslek?.ad, cevrimici ? "Çevrimiçi" : null].filter(Boolean);

  return (
    <View style={stil.sayfa}>
      <View style={[stil.ustBaslik, stil.satir]}>
        <Pressable onPress={geri} hitSlop={12} accessibilityLabel="Sohbetlere dön">
          <Simge ad="arrow_back" boyut={24} renkKodu={renk.metin} />
        </Pressable>
        {karsi && (
          <Pressable
            style={[stil.satir, { flex: 1 }]}
            onPress={() => git({ ad: "profil", kullaniciAdi })}
          >
            <Avatar kisi={karsi} />
            <View style={{ flex: 1 }}>
              <Text style={stil.ad}>{karsi.adSoyad}</Text>
              <Text style={stil.kucuk}>{bilgiler.join(" • ") || "@" + kullaniciAdi}</Text>
            </View>
          </Pressable>
        )}
      </View>

      <FlatList
        inverted
        data={mesajlar}
        keyExtractor={(mesaj) => String(mesaj.id)}
        contentContainerStyle={{ padding: 16, gap: 10 }}
        keyboardShouldPersistTaps="handled"
        renderItem={({ item }) => mesajBalonu(item)}
        ListFooterComponent={
          sonSayfa ? undefined : (
            <Buton
              yazi="Daha eski mesajlar"
              onPress={() => mesajlariGetir(sayfa + 1)}
              pasif={bekliyor}
              bos
            />
          )
        }
      />
      {hata !== "" && <Text style={[stil.hata, { padding: 16 }]}>{hata}</Text>}
      {karsi && !bekliyor && hata === "" && mesajlar.length === 0 && (
        <Text style={[stil.soluk, { padding: 16, textAlign: "center" }]}>
          {karsi.adSoyad} ile ilk mesajını yaz.
        </Text>
      )}

      <View style={[stil.satir, { padding: 12 }]}>
        <Girdi
          style={{ flex: 1 }}
          placeholder="Mesaj yaz"
          maxLength={2000}
          value={yeniMesaj}
          onChangeText={setYeniMesaj}
        />
        <Buton yazi="Gönder" onPress={gonder} pasif={bekliyor || yeniMesaj.trim() === ""} />
      </View>
    </View>
  );
}
