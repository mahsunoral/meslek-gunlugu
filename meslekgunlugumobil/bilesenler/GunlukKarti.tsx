import { useEffect, useState } from "react";
import { Alert, Image, Pressable, Text, View } from "react-native";
import { Gunluk, istek, SUNUCU_ADRESI } from "../api";
import { useUygulama } from "../baglam";
import { useTema } from "../tema";
import { once } from "../zaman";
import GunlukMetni from "./GunlukMetni";
import Simge, { SimgeAdi } from "./Simge";
import YazarSatiri from "./YazarSatiri";

type GunlukKartiProps = {
  gunluk: Gunluk;
  silindi: () => void;
  detayda?: boolean;
};

export default function GunlukKarti({ gunluk, silindi, detayda }: GunlukKartiProps) {
  const { ben, git, uyar, paylas, fotoGoster } = useUygulama();
  const { renk, stil } = useTema();
  const [durum, setDurum] = useState(gunluk);

  useEffect(() => {
    setDurum(gunluk);
  }, [gunluk]);

  const fotolar = gunluk.fotoUrl ? [gunluk.fotoUrl, ...gunluk.ekFotolar] : [];
  const paylasan = gunluk.yenidenPaylasan;

  function detayaGit() {
    if (!detayda) git({ ad: "detay", gunlukId: gunluk.id });
  }

  async function etkilesim(tur: string, aktif: boolean) {
    if (!ben) {
      git({ ad: "giris" });
      return;
    }
    try {
      const sonuc = await istek(`/gunlukler/${gunluk.id}/${tur}`, aktif ? "DELETE" : "POST");
      setDurum({ ...durum, ...sonuc });
      if (tur === "kayit") {
        uyar(aktif ? "Kaydedilenlerden çıkarıldı" : "Kaydedilenlere eklendi");
      }
      if (tur === "yeniden-paylasim" && !aktif) uyar("Takipçilerinin akışında paylaşıldı");
    } catch (hata: any) {
      uyar(hata.message);
    }
  }

  async function sil() {
    try {
      await istek(`/gunlukler/${gunluk.id}`, "DELETE");
      uyar("Günlük silindi");
      silindi();
    } catch (hata: any) {
      uyar(hata.message);
    }
  }

  function menuAc() {
    Alert.alert(
      "Günlük",
      "Silersen yorumları, takdirleri ve yeniden paylaşımlarıyla birlikte kalıcı olarak silinir.",
      [
        { text: "Vazgeç" },
        { text: "Düzenle", onPress: () => git({ ad: "yaz", gunluk }) },
        { text: "Sil", onPress: sil },
      ],
    );
  }

  function etkilesimDugmesi(
    etiket: string,
    simge: SimgeAdi,
    basinca: () => void,
    sayi?: number,
    aktifRenk?: string,
  ) {
    return (
      <Pressable
        style={[stil.satir, { gap: 8 }]}
        onPress={basinca}
        hitSlop={10}
        accessibilityLabel={etiket}
      >
        <Simge ad={simge} boyut={22} renkKodu={aktifRenk} />
        {sayi !== undefined && (
          <Text style={[stil.soluk, aktifRenk ? { color: aktifRenk } : null]}>{sayi}</Text>
        )}
      </Pressable>
    );
  }

  return (
    <View style={stil.kart}>
      {paylasan && (
        <Pressable
          style={[stil.satir, { gap: 8 }]}
          onPress={() => git({ ad: "profil", kullaniciAdi: paylasan.kullaniciAdi })}
        >
          <Simge ad="repeat" boyut={16} />
          <Text style={stil.soluk}>
            {paylasan.kendisi ? "Yeniden paylaştın" : `${paylasan.adSoyad} yeniden paylaştı`}
          </Text>
        </Pressable>
      )}

      <YazarSatiri
        kisi={gunluk.yazar}
        zaman={once(gunluk.yayinZamani)}
        ek={gunluk.duzenlendi ? "Düzenlendi" : undefined}
        menuAc={gunluk.kendisininMi ? menuAc : undefined}
      />

      {!!gunluk.icerik && (
        <Pressable onPress={detayaGit}>
          <GunlukMetni icerik={gunluk.icerik} kisalt={!detayda} />
        </Pressable>
      )}

      {fotolar.map((foto) => (
        <Pressable key={foto} onPress={() => fotoGoster(foto)} accessibilityLabel="Fotoğrafı büyüt">
          <Image source={{ uri: SUNUCU_ADRESI + foto }} style={stil.foto} />
        </Pressable>
      ))}

      <View style={stil.arali}>
        {etkilesimDugmesi("Yorumlar", "chat_bubble", detayaGit, durum.yorumSayisi)}
        {etkilesimDugmesi(
          "Yeniden paylaş",
          "repeat",
          () => etkilesim("yeniden-paylasim", durum.yenidenPaylasildi),
          durum.yenidenPaylasimSayisi,
          durum.yenidenPaylasildi ? renk.vurgu : undefined,
        )}
        {etkilesimDugmesi(
          "Takdir et",
          durum.takdirEdildi ? "takdir_dolu" : "takdir",
          () => etkilesim("takdir", durum.takdirEdildi),
          durum.takdirSayisi,
          durum.takdirEdildi ? renk.ikinci : undefined,
        )}
        {ben && (
          <View style={[stil.satir, { gap: 18 }]}>
            {etkilesimDugmesi(
              "Kaydet",
              durum.kaydedildi ? "bookmark_dolu" : "bookmark",
              () => etkilesim("kayit", durum.kaydedildi),
              undefined,
              durum.kaydedildi ? renk.vurgu : undefined,
            )}
            {etkilesimDugmesi("Paylaş", "share", () => paylas(gunluk))}
          </View>
        )}
      </View>
    </View>
  );
}
