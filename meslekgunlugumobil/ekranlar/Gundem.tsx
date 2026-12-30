import { useEffect, useState } from "react";
import { Pressable, ScrollView, Text, View } from "react-native";
import { istek, Kisi, Trend } from "../api";
import KisiKarti from "../bilesenler/KisiKarti";
import { useTema } from "../tema";

type GundemProps = {
  ara: (metin: string) => void;
  meslegiKaldir: () => void;
  kisilereGit: () => void;
};

export default function Gundem({ ara, meslegiKaldir, kisilereGit }: GundemProps) {
  const { stil } = useTema();
  const [trendler, setTrendler] = useState<Trend[]>([]);
  const [donem, setDonem] = useState("");
  const [onerilenler, setOnerilenler] = useState<Kisi[]>([]);
  const [hepsi, setHepsi] = useState(false);
  const [hata, setHata] = useState("");

  async function getir() {
    try {
      const trend = await istek("/arama/trendler");
      setTrendler(trend.trendler);
      setDonem(trend.donem);
      setOnerilenler(await istek("/arama/onerilen-hesaplar"));
    } catch (hata: any) {
      setHata(hata.message);
    }
  }

  useEffect(() => {
    getir();
  }, []);

  function trendAra(trend: Trend) {
    meslegiKaldir();
    ara(trend.aramaMetni);
  }

  return (
    <ScrollView contentContainerStyle={{ paddingBottom: 24 }}>
      <View style={stil.kart}>
        <Text style={stil.baslik}>Trend</Text>
        <Text style={stil.soluk}>
          {donem === "HAFTA"
            ? "Bugün yeterli paylaşım yok; bu haftanın gündemi"
            : "Bugün günlüklerde en çok konuşulanlar"}
        </Text>
        {hata !== "" && <Text style={stil.hata}>{hata}</Text>}
        {donem !== "" && trendler.length === 0 && (
          <Text style={stil.soluk}>Henüz gündem oluşmadı.</Text>
        )}
        {trendler.slice(0, hepsi ? 10 : 5).map((trend, sira) => (
          <Pressable key={trend.aramaMetni} onPress={() => trendAra(trend)}>
            <Text style={stil.soluk}>
              {sira + 1} · {trend.aciklama}
            </Text>
            <Text style={stil.ad}>{trend.kelime}</Text>
            <Text style={stil.soluk}>
              {trend.gunlukSayisi} günlük
              {trend.kisiSayisi > 1 && ` · ${trend.kisiSayisi} kişi`}
            </Text>
          </Pressable>
        ))}
        {trendler.length > 5 && (
          <Text style={stil.baglanti} onPress={() => setHepsi(!hepsi)}>
            {hepsi ? "Daha az göster" : "Daha fazla göster"}
          </Text>
        )}
      </View>

      <Text style={[stil.baslik, { paddingHorizontal: 24, paddingTop: 24 }]}>
        Önerilen Hesaplar
      </Text>
      {onerilenler.map((kisi) => (
        <KisiKarti key={kisi.id} kisi={kisi} />
      ))}
      <Text style={[stil.baglanti, { padding: 24 }]} onPress={kisilereGit}>
        Daha fazla kişi göster
      </Text>
    </ScrollView>
  );
}
