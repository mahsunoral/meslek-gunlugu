import { useEffect, useState } from "react";
import { Pressable, Text, View } from "react-native";
import { istek, Kisi, Meslek } from "../api";
import { useUygulama } from "../baglam";
import Avatar from "../bilesenler/Avatar";
import Girdi from "../bilesenler/Girdi";
import GunlukKarti from "../bilesenler/GunlukKarti";
import KisiKarti from "../bilesenler/KisiKarti";
import Liste from "../bilesenler/Liste";
import MeslekSecici from "../bilesenler/MeslekSecici";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import Sekmeler from "../bilesenler/Sekmeler";
import { useTema } from "../tema";
import Gundem from "./Gundem";

export default function Kesfet({ ilkSekme = "populer" }: { ilkSekme?: string }) {
  const { ben, git } = useUygulama();
  const { stil } = useTema();
  const [sekme, setSekme] = useState(ilkSekme);
  const [yazilan, setYazilan] = useState("");
  const [aranan, setAranan] = useState("");
  const [meslek, setMeslek] = useState<Meslek | null>(ben?.meslek ?? null);
  const [oneriler, setOneriler] = useState<Kisi[]>([]);

  const sekmeler = [
    ["populer", "Popüler"],
    ["kisiler", "Kişiler"],
  ];
  if (ben) sekmeler.push(["gundem", "Gündem"]);

  const metin = yazilan.trim();

  async function onerileriGetir() {
    const q = encodeURIComponent(metin.replace(/^@/, ""));
    try {
      setOneriler((await istek(`/arama/kullanicilar?boyut=6&q=${q}`)).icerik);
    } catch {
      setOneriler([]);
    }
  }

  useEffect(() => {
    if (metin === "" || metin === aranan) {
      setOneriler([]);
      return;
    }
    const zamanlayici = setTimeout(onerileriGetir, 250);
    return () => clearTimeout(zamanlayici);
  }, [metin, aranan]);

  function ara(yeni: string) {
    setYazilan(yeni);
    setAranan(yeni.trim());
    if (sekme === "gundem") setSekme("populer");
  }

  function sifirla() {
    ara("");
    setMeslek(ben?.meslek ?? null);
  }

  const kisiler = sekme === "kisiler";
  const sorgu = `q=${encodeURIComponent(aranan)}&meslekId=${meslek?.id ?? 0}&`;

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik={ben ? "Keşfet" : "Meslek Günlüklerini Keşfet"}>
        <Text style={stil.baglanti} onPress={sifirla}>
          Sıfırla
        </Text>
      </SayfaBasligi>

      <View style={stil.ustBaslik}>
        <Girdi
          placeholder="Meslek, kişi veya @kullanıcıadı ara..."
          autoCapitalize="none"
          returnKeyType="search"
          value={yazilan}
          onChangeText={setYazilan}
          onSubmitEditing={() => ara(yazilan)}
        />
        {metin !== "" && metin !== aranan && (
          <View style={stil.kutu}>
            <Text style={stil.baglanti} onPress={() => ara(yazilan)}>
              “{metin}” için ara
            </Text>
            {oneriler.map((kisi) => (
              <Pressable
                key={kisi.id}
                style={stil.satir}
                onPress={() => git({ ad: "profil", kullaniciAdi: kisi.kullaniciAdi })}
              >
                <Avatar kisi={kisi} boyut={36} />
                <View>
                  <Text style={stil.ad}>{kisi.adSoyad}</Text>
                  <Text style={stil.soluk}>@{kisi.kullaniciAdi}</Text>
                </View>
              </Pressable>
            ))}
          </View>
        )}
        <Sekmeler sekmeler={sekmeler} secili={sekme} sec={setSekme} />
        {sekme !== "gundem" && (
          <MeslekSecici secili={meslek} sec={setMeslek} bosYazi="Tüm Meslekler" hepsiVar />
        )}
      </View>

      {sekme === "gundem" ? (
        <Gundem
          ara={ara}
          meslegiKaldir={() => setMeslek(null)}
          kisilereGit={() => setSekme("kisiler")}
        />
      ) : (
        <Liste
          key={sekme + sorgu}
          adres={
            kisiler ? `/arama/kullanicilar?${sorgu}` : `/arama/gunlukler?siralama=POPULER&${sorgu}`
          }
          satir={(oge, yenile) =>
            kisiler ? <KisiKarti kisi={oge} /> : <GunlukKarti gunluk={oge} silindi={yenile} />
          }
          bosYazi={
            kisiler ? "Aramanla eşleşen kişi bulunamadı." : "Aramanla eşleşen günlük bulunamadı."
          }
        />
      )}
    </View>
  );
}
