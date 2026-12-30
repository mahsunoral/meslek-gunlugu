import { useState } from "react";
import { Pressable, Text, View } from "react-native";
import { Bildirim, istek } from "../api";
import { useUygulama } from "../baglam";
import Avatar from "../bilesenler/Avatar";
import BosDurum from "../bilesenler/BosDurum";
import Buton from "../bilesenler/Buton";
import Liste from "../bilesenler/Liste";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import Sekmeler from "../bilesenler/Sekmeler";
import TakipDugmesi from "../bilesenler/TakipDugmesi";
import { useTema } from "../tema";
import { once } from "../zaman";

const FILTRELER = [
  ["", "Tümü"],
  ["yorumlar", "Yorumlar"],
  ["takdirler", "Takdirler"],
];

function ozet(icerik: string | null) {
  if (!icerik) return "Günlük";
  const baslik = icerik.match(/^([^:\n]{2,80}):\s/);
  if (baslik) return baslik[1].trim();
  return icerik.length <= 40 ? icerik : icerik.slice(0, 40).trim() + "…";
}

function bildirimYazisi(bildirim: Bildirim) {
  if (bildirim.tur === "YORUM") {
    return `senin "${ozet(bildirim.gunlukOzeti)}" notuna yorum yaptı.`;
  }
  if (bildirim.tur === "TAKDIR") return "günlük notunu takdir etti.";
  if (bildirim.tur === "YENIDEN_PAYLASIM") return "günlük notunu yeniden paylaştı.";
  if (bildirim.tur === "TAKIP") return "seni takip etmeye başladı.";
  return "seni takip etmek istiyor.";
}

export default function Bildirimler() {
  const { git, uyar, sayilariYenile } = useUygulama();
  const { renk, stil } = useTema();
  const [filtre, setFiltre] = useState("");
  const [surum, setSurum] = useState(0);

  async function gonder(adres: string, yontem: string, yenile: () => void) {
    try {
      const sonuc = await istek(adres, yontem);
      if (sonuc.mesaj) uyar(sonuc.mesaj);
      yenile();
      sayilariYenile();
    } catch (hata: any) {
      uyar(hata.message);
    }
  }

  function satir(bildirim: Bildirim, yenile: () => void) {
    const { tetikleyen, gunlukId, takipIstegiId } = bildirim;
    const profil = { ad: "profil", kullaniciAdi: tetikleyen.kullaniciAdi };

    return (
      <View
        style={[
          stil.kutu,
          { marginHorizontal: 24, marginTop: 12 },
          !bildirim.okundu && { borderColor: renk.ana },
        ]}
      >
        <View style={[stil.satir, { alignItems: "flex-start" }]}>
          <Pressable onPress={() => git(profil)}>
            <Avatar kisi={tetikleyen} boyut={44} />
          </Pressable>
          <Pressable
            style={{ flex: 1, gap: 4 }}
            onPress={() => git(gunlukId ? { ad: "detay", gunlukId } : profil)}
          >
            <Text style={stil.metin}>
              <Text style={stil.kalin}>{tetikleyen.adSoyad}</Text>
              {tetikleyen.meslekAdi && ` (${tetikleyen.meslekAdi})`} {bildirimYazisi(bildirim)}
            </Text>
            {bildirim.yorumIcerigi && <Text style={stil.soluk}>"{bildirim.yorumIcerigi}"</Text>}
            <Text style={stil.kucuk}>{once(bildirim.olusturmaZamani)}</Text>
          </Pressable>
        </View>
        {bildirim.tur === "TAKIP" && tetikleyen.takipDurumu === "YOK" && (
          <TakipDugmesi
            kullaniciAdi={tetikleyen.kullaniciAdi}
            takipDurumu={tetikleyen.takipDurumu}
          />
        )}
        {bildirim.tur === "TAKIP_ISTEGI" && takipIstegiId && (
          <View style={stil.satir}>
            <Buton
              yazi="Onayla"
              onPress={() => gonder(`/takip-istekleri/${takipIstegiId}/onayla`, "POST", yenile)}
              hap
            />
            <Buton
              yazi="Reddet"
              onPress={() => gonder(`/takip-istekleri/${takipIstegiId}`, "DELETE", yenile)}
              bos
              hap
            />
          </View>
        )}
      </View>
    );
  }

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Bildirimler">
        <Text
          style={stil.kucuk}
          onPress={() => gonder("/bildirimler/okundu", "PUT", () => setSurum(surum + 1))}
        >
          Tümünü okundu say
        </Text>
      </SayfaBasligi>
      <View style={stil.ustBaslik}>
        <Sekmeler sekmeler={FILTRELER} secili={filtre} sec={setFiltre} />
      </View>
      <Liste
        key={filtre + surum}
        adres={filtre ? `/bildirimler?filtre=${filtre}&` : "/bildirimler?"}
        satir={satir}
        bosYazi="Bu filtrede bildirim yok."
        bosDurum={
          filtre ? undefined : (
            <BosDurum
              baslik="Şimdilik yeni bildirim yok"
              aciklama="Günlüklerine gelen takdirler, yorumlar ve yeni takipçilerin burada görünecek. Paylaştıkça bildirimler de gelmeye başlar."
              dugme="Günlük Yaz"
              ekran="yaz"
            />
          )
        }
      />
    </View>
  );
}
