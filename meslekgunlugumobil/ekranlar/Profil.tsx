import { useEffect, useState } from "react";
import { Image, Pressable, StyleSheet, Text, View } from "react-native";
import { istek, Profil, ProfilYorumu, SUNUCU_ADRESI } from "../api";
import { useUygulama } from "../baglam";
import Avatar from "../bilesenler/Avatar";
import Buton from "../bilesenler/Buton";
import GunlukKarti from "../bilesenler/GunlukKarti";
import Liste from "../bilesenler/Liste";
import MaviTik from "../bilesenler/MaviTik";
import Sekmeler from "../bilesenler/Sekmeler";
import TakipDugmesi from "../bilesenler/TakipDugmesi";
import YazarSatiri from "../bilesenler/YazarSatiri";
import { useTema } from "../tema";
import { once } from "../zaman";

const BOS_YAZILAR: Record<string, string> = {
  gunlukler: "Henüz günlük yok.",
  yorumlar: "Henüz yorum yok.",
  "yeniden-paylasimlar": "Henüz yeniden gönderi yok.",
  takdirler: "Henüz takdir ettiğin bir günlük yok.",
};

export default function ProfilEkrani({ kullaniciAdi }: { kullaniciAdi: string }) {
  const { ben, git } = useUygulama();
  const { renk, stil } = useTema();
  const [profil, setProfil] = useState<Profil | null>(null);
  const [sekme, setSekme] = useState("gunlukler");
  const [hata, setHata] = useState("");

  const adres = `/kullanicilar/${kullaniciAdi}`;

  async function profiliGetir() {
    try {
      setProfil(await istek(adres));
    } catch (hata: any) {
      setHata(hata.message);
    }
  }

  useEffect(() => {
    profiliGetir();
  }, []);

  if (!profil) return <Text style={[stil.hata, stil.icerik]}>{hata}</Text>;

  const sekmeler = [
    ["gunlukler", "Günlükler"],
    ["yorumlar", "Yorumlar"],
    ["yeniden-paylasimlar", "Yeniden Gönderiler"],
  ];
  if (profil.kendisi) sekmeler.push(["takdirler", "Takdirler"]);

  const meslekBilgisi = [
    profil.meslek?.ad,
    profil.deneyimYili ? `${profil.deneyimYili} Yıl Deneyim` : null,
  ];

  const listeAcilir = ben && profil.icerikGorunur;

  function sayi(deger: number, yazi: string, ekranAdi?: string) {
    return (
      <Text
        style={stil.metin}
        onPress={ekranAdi && listeAcilir ? () => git({ ad: ekranAdi, kullaniciAdi }) : undefined}
      >
        <Text style={stil.kalin}>{deger}</Text> {yazi}
      </Text>
    );
  }

  function yorumSatiri({ yorum, gunluk }: ProfilYorumu) {
    return (
      <View style={stil.kart}>
        <YazarSatiri kisi={yorum.yazar} zaman={once(yorum.olusturmaZamani)} />
        <Text style={stil.metin}>{yorum.icerik}</Text>
        <Pressable style={stil.kutu} onPress={() => git({ ad: "detay", gunlukId: gunluk.id })}>
          <Text style={stil.soluk}>
            {gunluk.yazar.adSoyad} · @{gunluk.yazar.kullaniciAdi}
          </Text>
          <Text style={stil.metin} numberOfLines={2}>
            {gunluk.icerik || "Fotoğraf"}
          </Text>
        </Pressable>
      </View>
    );
  }

  const ust = (
    <View>
      <View style={{ height: 176, backgroundColor: renk.ana }}>
        {profil.kapakFotoUrl && (
          <Image
            source={{ uri: SUNUCU_ADRESI + profil.kapakFotoUrl }}
            style={StyleSheet.absoluteFill}
          />
        )}
      </View>
      <View
        style={{
          marginTop: -48,
          marginLeft: 24,
          alignSelf: "flex-start",
          borderWidth: 4,
          borderColor: renk.zemin,
          borderRadius: 48,
        }}
      >
        <Avatar kisi={profil} boyut={88} />
      </View>

      <View style={[stil.kart, { paddingTop: 12 }]}>
        <View>
          <View style={[stil.satir, { gap: 6 }]}>
            <Text style={stil.baslik}>{profil.adSoyad}</Text>
            {profil.premium && <MaviTik boyut={20} />}
          </View>
          <Text style={stil.soluk}>@{profil.kullaniciAdi}</Text>
          <Text style={[stil.metin, { color: renk.vurgu }]}>
            {meslekBilgisi.filter(Boolean).join(" • ")}
          </Text>
          {profil.kendisi && !profil.premium && (
            <Text style={stil.baglanti} onPress={() => git({ ad: "premium" })}>
              Premium ol
            </Text>
          )}
        </View>

        {profil.kendisi ? (
          <Buton yazi="Profili Düzenle" onPress={() => git({ ad: "profil-duzenle" })} bos hap />
        ) : (
          <View style={stil.satir}>
            <TakipDugmesi
              kullaniciAdi={kullaniciAdi}
              takipDurumu={profil.takipDurumu}
              degisti={profiliGetir}
            />
            {ben && (
              <Buton yazi="Mesaj At" onPress={() => git({ ad: "sohbet", kullaniciAdi })} bos hap />
            )}
          </View>
        )}

        {profil.biyografi && <Text style={stil.metin}>{profil.biyografi}</Text>}

        <View style={[stil.satir, { gap: 24 }]}>
          {sayi(profil.gunlukSayisi, "Günlük")}
          {sayi(profil.takipciSayisi, "Takipçi", "takipciler")}
          {sayi(profil.takipEdilenSayisi, "Takip", "takip-edilenler")}
        </View>

        {!profil.kendisi && profil.uzmanlikAlanlari.length > 0 && (
          <Text style={stil.kucuk}>Uzmanlık: {profil.uzmanlikAlanlari.join(", ")}</Text>
        )}

        {profil.icerikGorunur ? (
          <Sekmeler sekmeler={sekmeler} secili={sekme} sec={setSekme} />
        ) : (
          <Text style={stil.soluk}>
            Bu profil gizli. Günlüklerini görmek için takip isteği gönder; onaylandığında burada
            görünür.
          </Text>
        )}
      </View>
    </View>
  );

  if (!profil.icerikGorunur) return ust;

  const yorumSekmesi = sekme === "yorumlar";

  return (
    <Liste
      key={sekme}
      adres={sekme === "takdirler" ? "/takdirler?" : `${adres}/${sekme}?`}
      ust={ust}
      satir={(oge, yenile) =>
        yorumSekmesi ? yorumSatiri(oge) : <GunlukKarti gunluk={oge} silindi={yenile} />
      }
      bosYazi={BOS_YAZILAR[sekme]}
    />
  );
}
