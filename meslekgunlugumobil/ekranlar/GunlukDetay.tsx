import { useEffect, useState } from "react";
import { ScrollView, Text, View } from "react-native";
import { Gunluk, istek, Yorum } from "../api";
import { onayla, useUygulama } from "../baglam";
import Buton from "../bilesenler/Buton";
import Girdi from "../bilesenler/Girdi";
import GunlukKarti from "../bilesenler/GunlukKarti";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import YazarSatiri from "../bilesenler/YazarSatiri";
import { useTema } from "../tema";
import { once } from "../zaman";

export default function GunlukDetay({ gunlukId }: { gunlukId: number }) {
  const { ben, git, geri, uyar } = useUygulama();
  const { stil } = useTema();
  const [gunluk, setGunluk] = useState<Gunluk | null>(null);
  const [yorumlar, setYorumlar] = useState<Yorum[]>([]);
  const [sonSayfa, setSonSayfa] = useState(true);
  const [yeniYorum, setYeniYorum] = useState("");
  const [hata, setHata] = useState("");
  const [bekliyor, setBekliyor] = useState(false);

  const yorumAdresi = `/gunlukler/${gunlukId}/yorumlar`;

  async function calistir(islem: () => Promise<void>) {
    setBekliyor(true);
    setHata("");
    try {
      await islem();
    } catch (hata: any) {
      setHata(hata.message);
    }
    setBekliyor(false);
  }

  async function getir() {
    setGunluk(await istek(`/gunlukler/${gunlukId}`));
    const sonuc = await istek(`${yorumAdresi}?boyut=50`);
    setYorumlar(sonuc.icerik);
    setSonSayfa(sonuc.sonSayfa);
  }

  async function devaminiGetir() {
    const sayfa = Math.floor(yorumlar.length / 50);
    const sonuc = await istek(`${yorumAdresi}?boyut=50&sayfa=${sayfa}`);
    setYorumlar([...yorumlar, ...sonuc.icerik]);
    setSonSayfa(sonuc.sonSayfa);
  }

  useEffect(() => {
    calistir(getir);
  }, []);

  async function yorumYaz() {
    await istek(yorumAdresi, "POST", { icerik: yeniYorum });
    setYeniYorum("");
    await getir();
  }

  async function yorumSil(yorumId: number) {
    await istek(`/yorumlar/${yorumId}`, "DELETE");
    uyar("Yorum silindi");
    await getir();
  }

  function silmeyiSor(yorumId: number) {
    onayla("Yorum silinsin mi?", "Bu yorum kalıcı olarak silinir.", "Sil", () =>
      calistir(() => yorumSil(yorumId)),
    );
  }

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Günlük" geriDon />
      <ScrollView keyboardShouldPersistTaps="handled">
        {gunluk && <GunlukKarti gunluk={gunluk} silindi={geri} detayda />}

        <View style={stil.icerik}>
          {hata !== "" && <Text style={stil.hata}>{hata}</Text>}
          {gunluk && ben && (
            <View style={stil.satir}>
              <Girdi
                style={{ flex: 1 }}
                placeholder="Bu günlüğe yorum ekle"
                maxLength={1000}
                value={yeniYorum}
                onChangeText={setYeniYorum}
              />
              <Buton
                yazi="Yorum Yap"
                onPress={() => calistir(yorumYaz)}
                pasif={bekliyor || yeniYorum.trim() === ""}
              />
            </View>
          )}
          {gunluk && !ben && (
            <View style={stil.arali}>
              <Text style={stil.soluk}>Yorum yapmak için giriş yap</Text>
              <Buton yazi="Giriş Yap" onPress={() => git({ ad: "giris" })} hap />
            </View>
          )}
          {gunluk && !bekliyor && yorumlar.length === 0 && (
            <Text style={stil.soluk}>Henüz yorum yok.</Text>
          )}
        </View>

        {yorumlar.map((yorum) => (
          <View key={yorum.id} style={stil.kart}>
            <YazarSatiri
              kisi={yorum.yazar}
              zaman={once(yorum.olusturmaZamani)}
              menuAc={yorum.silebilir ? () => silmeyiSor(yorum.id) : undefined}
            />
            <Text style={stil.metin}>{yorum.icerik}</Text>
          </View>
        ))}
        {!sonSayfa && (
          <View style={stil.icerik}>
            <Buton
              yazi="Daha fazla göster"
              onPress={() => calistir(devaminiGetir)}
              pasif={bekliyor}
            />
          </View>
        )}
      </ScrollView>
    </View>
  );
}
