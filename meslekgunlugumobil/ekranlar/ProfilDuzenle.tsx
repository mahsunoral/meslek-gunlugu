import * as ImagePicker from "expo-image-picker";
import { useState } from "react";
import { Image, Pressable, ScrollView, StyleSheet, Text, View } from "react-native";
import { fotoEkle, istek, SUNUCU_ADRESI } from "../api";
import { useUygulama } from "../baglam";
import Avatar from "../bilesenler/Avatar";
import Buton from "../bilesenler/Buton";
import Girdi from "../bilesenler/Girdi";
import MeslekSecici from "../bilesenler/MeslekSecici";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import Simge from "../bilesenler/Simge";
import { useTema } from "../tema";

export default function ProfilDuzenle() {
  const { ben, geri, uyar, beniYenile } = useUygulama();
  const { renk, stil } = useTema();
  const [adSoyad, setAdSoyad] = useState(ben!.adSoyad);
  const [meslek, setMeslek] = useState(ben!.meslek);
  const [deneyim, setDeneyim] = useState(String(ben!.deneyimYili ?? ""));
  const [uzmanlik, setUzmanlik] = useState(ben!.uzmanlikAlanlari.join(", "));
  const [biyografi, setBiyografi] = useState(ben!.biyografi ?? "");
  const [hata, setHata] = useState("");
  const [bekliyor, setBekliyor] = useState(false);

  async function calistir(islem: () => Promise<void>) {
    setBekliyor(true);
    setHata("");
    try {
      await islem();
      await beniYenile();
    } catch (hata: any) {
      setHata(hata.message);
    }
    setBekliyor(false);
  }

  async function fotoYukle(alan: "foto" | "kapak") {
    const sonuc = await ImagePicker.launchImageLibraryAsync({
      mediaTypes: ["images"],
      quality: 0.8,
    });
    if (sonuc.canceled) return;
    const form = new FormData();
    fotoEkle(form, "dosya", sonuc.assets[0]);
    await calistir(async () => {
      await istek(`/profil/${alan}`, "POST", form);
      uyar(alan === "foto" ? "Profil fotoğrafı güncellendi" : "Kapak fotoğrafı güncellendi");
    });
  }

  async function kaydet() {
    await istek("/profil", "PUT", {
      adSoyad,
      meslekId: meslek?.id,
      deneyimYili: deneyim === "" ? null : Number(deneyim),
      uzmanlikAlanlari: uzmanlik,
      biyografi,
      konum: ben!.konum,
    });
    uyar("Profil güncellendi");
    geri();
  }

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Profili Düzenle" geriDon />
      <ScrollView contentContainerStyle={stil.icerik} keyboardShouldPersistTaps="handled">
        <Pressable
          style={{
            height: 140,
            borderRadius: 16,
            overflow: "hidden",
            alignItems: "center",
            justifyContent: "center",
            backgroundColor: renk.ana,
          }}
          onPress={() => fotoYukle("kapak")}
          accessibilityLabel="Kapak fotoğrafı ekle"
        >
          {ben!.kapakFotoUrl && (
            <Image
              source={{ uri: SUNUCU_ADRESI + ben!.kapakFotoUrl }}
              style={StyleSheet.absoluteFill}
            />
          )}
          <Simge ad="add_a_photo" boyut={28} renkKodu="#FFFFFF" />
        </Pressable>
        <Pressable
          style={stil.satir}
          onPress={() => fotoYukle("foto")}
          accessibilityLabel="Profil fotoğrafı ekle"
        >
          <Avatar kisi={ben!} boyut={72} />
          <Simge ad="add_a_photo" boyut={24} />
          <Text style={stil.baglanti}>Profil fotoğrafını değiştir</Text>
        </Pressable>

        <Girdi etiket="Ad Soyad" maxLength={80} value={adSoyad} onChangeText={setAdSoyad} />
        <View style={{ gap: 6 }}>
          <Text style={stil.soluk}>Meslek</Text>
          <MeslekSecici secili={meslek} sec={setMeslek} bosYazi="Mesleğini seç" />
        </View>
        <Girdi
          etiket="Deneyim (yıl)"
          keyboardType="number-pad"
          maxLength={2}
          value={deneyim}
          onChangeText={(yeni) => setDeneyim(yeni.replace(/\D/g, ""))}
        />
        <Girdi
          etiket="Uzmanlık Alanları"
          placeholder="Virgülle ayır: Mobil Mimari, Spring Boot"
          maxLength={300}
          value={uzmanlik}
          onChangeText={setUzmanlik}
        />
        <Girdi
          etiket="Hakkında"
          multiline
          maxLength={300}
          value={biyografi}
          onChangeText={setBiyografi}
        />
        {hata !== "" && <Text style={stil.hata}>{hata}</Text>}
        <Buton yazi="Kaydet" onPress={() => calistir(kaydet)} pasif={bekliyor} />
      </ScrollView>
    </View>
  );
}
