import { useEffect, useState } from "react";
import { Image, Pressable, ScrollView, Text, View } from "react-native";
import { Gunluk, istek, SUNUCU_ADRESI } from "../api";
import { onayla, useUygulama } from "../baglam";
import BosDurum from "../bilesenler/BosDurum";
import Buton from "../bilesenler/Buton";
import GunlukMetni from "../bilesenler/GunlukMetni";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import { useTema } from "../tema";
import { once } from "../zaman";

export default function Taslaklar() {
  const { git, uyar } = useUygulama();
  const { stil } = useTema();
  const [taslaklar, setTaslaklar] = useState<Gunluk[] | null>(null);
  const [hata, setHata] = useState("");

  async function getir() {
    try {
      setTaslaklar(await istek("/taslaklar"));
    } catch (hata: any) {
      setHata(hata.message);
    }
  }

  useEffect(() => {
    getir();
  }, []);

  async function sil(id: number) {
    try {
      const sonuc = await istek(`/taslaklar/${id}`, "DELETE");
      uyar(sonuc.mesaj);
      await getir();
    } catch (hata: any) {
      uyar(hata.message);
    }
  }

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Taslaklar">
        <Buton yazi="Yeni Taslak" onPress={() => git({ ad: "yaz" })} hap />
      </SayfaBasligi>
      <ScrollView>
        {hata !== "" && <Text style={[stil.hata, stil.icerik]}>{hata}</Text>}
        {taslaklar?.length === 0 && (
          <View style={stil.icerik}>
            <BosDurum
              baslik="Henüz taslağın yok"
              aciklama="Yarım bıraktığın günlüklerin burada güvenle saklanır. İlk notunu yazarak başlayabilirsin."
              dugme="Yeni Günlük Yaz"
              ekran="yaz"
            />
          </View>
        )}
        {taslaklar?.map((taslak) => (
          <View key={taslak.id} style={stil.kart}>
            <Text style={stil.kucuk}>
              Taslak · {once(taslak.guncellemeZamani ?? taslak.olusturmaZamani)}
            </Text>
            <Pressable style={{ gap: 14 }} onPress={() => git({ ad: "yaz", gunluk: taslak })}>
              <GunlukMetni icerik={taslak.icerik || "Fotoğraf"} kisalt />
              {taslak.fotoUrl && (
                <Image source={{ uri: SUNUCU_ADRESI + taslak.fotoUrl }} style={stil.foto} />
              )}
            </Pressable>
            <View style={stil.satir}>
              <Buton yazi="Düzenle" onPress={() => git({ ad: "yaz", gunluk: taslak })} hap />
              <Buton
                yazi="Sil"
                onPress={() =>
                  onayla("Taslak silinsin mi?", "Bu taslak kalıcı olarak silinir.", "Sil", () =>
                    sil(taslak.id),
                  )
                }
                bos
                hap
              />
            </View>
          </View>
        ))}
      </ScrollView>
    </View>
  );
}
