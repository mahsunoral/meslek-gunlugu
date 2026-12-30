import { useEffect, useState } from "react";
import { Linking, ScrollView, Text, View } from "react-native";
import { Ayar, istek } from "../api";
import { useUygulama } from "../baglam";
import AyarSatiri from "../bilesenler/AyarSatiri";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import { useTema } from "../tema";

const BASLIKLAR: Record<string, string> = {
  "": "Ayarlar",
  bildirimler: "Bildirimler",
  dil: "Dil",
  destek: "Uygulama ve Destek",
};

export default function Ayarlar({ sekme = "" }: { sekme?: string }) {
  const { git, cikis, uyar } = useUygulama();
  const { renk, stil } = useTema();
  const [ayar, setAyar] = useState<Ayar | null>(null);
  const [hata, setHata] = useState("");

  async function getir() {
    try {
      setAyar(await istek("/ayarlar"));
    } catch (hata: any) {
      setHata(hata.message);
    }
  }

  useEffect(() => {
    getir();
  }, []);

  async function guncelle(adres: string, veri: object) {
    try {
      setAyar(await istek(adres, "PUT", veri));
    } catch (hata: any) {
      uyar(hata.message);
    }
  }

  const dil = ayar?.dil ?? "tr";

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik={BASLIKLAR[sekme]} geriDon={sekme !== ""} />
      {hata !== "" && <Text style={[stil.hata, stil.icerik]}>{hata}</Text>}

      {ayar && sekme === "" && (
        <ScrollView>
          <AyarSatiri
            baslik="Gizlilik ve Güvenlik"
            aciklama="Hesap görünürlüğü, kullanıcı adı ve şifre"
            onPress={() => git({ ad: "gizlilik" })}
          />
          <AyarSatiri
            baslik="Bildirim Tercihleri"
            aciklama="Yorum, takdir ve mesaj bildirimleri"
            onPress={() => git({ ad: "ayarlar", sekme: "bildirimler" })}
          />
          <AyarSatiri
            baslik="Dil"
            aciklama={dil === "en" ? "English" : "Türkçe (Varsayılan)"}
            onPress={() => git({ ad: "ayarlar", sekme: "dil" })}
          />
          <AyarSatiri
            baslik="Uygulama ve Destek"
            aciklama="Sürüm bilgisi ve destek iletişimi"
            onPress={() => git({ ad: "ayarlar", sekme: "destek" })}
          />
          <AyarSatiri
            baslik="Çıkış Yap"
            aciklama={`@${ayar.kullaniciAdi} hesabından çık`}
            onPress={cikis}
          />
        </ScrollView>
      )}

      {ayar && sekme === "bildirimler" && (
        <View>
          <AyarSatiri
            baslik="Yorum Bildirimleri"
            simge="chat_bubble"
            acik={ayar.yorumBildirimi}
            onPress={() =>
              guncelle("/ayarlar/bildirimler", { yorumBildirimi: !ayar.yorumBildirimi })
            }
          />
          <AyarSatiri
            baslik="Takdir Bildirimleri"
            simge="takdir"
            acik={ayar.takdirBildirimi}
            onPress={() =>
              guncelle("/ayarlar/bildirimler", { takdirBildirimi: !ayar.takdirBildirimi })
            }
          />
          <AyarSatiri
            baslik="Mesaj Bildirimleri"
            simge="mail"
            acik={ayar.mesajBildirimi}
            onPress={() =>
              guncelle("/ayarlar/bildirimler", { mesajBildirimi: !ayar.mesajBildirimi })
            }
          />
        </View>
      )}

      {ayar && sekme === "dil" && (
        <View>
          <AyarSatiri
            baslik="Türkçe (TR)"
            acik={dil === "tr"}
            onPress={() => guncelle("/ayarlar/dil", { dil: "tr" })}
          />
          <AyarSatiri
            baslik="English (EN)"
            acik={dil === "en"}
            onPress={() => guncelle("/ayarlar/dil", { dil: "en" })}
          />
        </View>
      )}

      {sekme === "destek" && (
        <View style={stil.icerik}>
          <View style={stil.arali}>
            <Text style={stil.metin}>Sürüm</Text>
            <Text style={[stil.metin, { color: renk.soluk }]}>Mobil v1.0.0</Text>
          </View>
          <View style={{ gap: 4 }}>
            <Text style={stil.metin}>Destek E-postası</Text>
            <Text
              style={stil.baglanti}
              onPress={() => Linking.openURL("mailto:destek@meslekgunlugu.com")}
            >
              destek@meslekgunlugu.com
            </Text>
          </View>
        </View>
      )}
    </View>
  );
}
