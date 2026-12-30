import * as ImagePicker from "expo-image-picker";
import { useEffect, useState } from "react";
import {
  Alert,
  BackHandler,
  Image,
  Pressable,
  ScrollView,
  Text,
  TextInput,
  View,
} from "react-native";
import { Foto, fotoEkle, Gunluk, istek, SUNUCU_ADRESI } from "../api";
import { useUygulama } from "../baglam";
import Avatar from "../bilesenler/Avatar";
import Buton from "../bilesenler/Buton";
import Simge from "../bilesenler/Simge";
import { useTema } from "../tema";

export default function GunlukYaz({ gunluk }: { gunluk?: Gunluk }) {
  const { ben, geri, anaEkranaGit, uyar } = useUygulama();
  const { renk, stil } = useTema();
  const [icerik, setIcerik] = useState(gunluk?.icerik ?? "");
  const [yeniFotolar, setYeniFotolar] = useState<Foto[]>([]);
  const [fotoKaldir, setFotoKaldir] = useState(false);
  const [hata, setHata] = useState("");
  const [bekliyor, setBekliyor] = useState(false);

  const taslakMi = gunluk?.durum === "TASLAK";
  const yayindaMi = gunluk?.durum === "YAYINDA";
  const metinSiniri = ben!.premium ? 10000 : 5000;
  const fotoSiniri = ben!.premium ? 4 : 1;
  const tekFoto = fotoSiniri === 1;

  const eskiFotolar = gunluk?.fotoUrl && !fotoKaldir ? [gunluk.fotoUrl, ...gunluk.ekFotolar] : [];
  const gorunenEskiler = tekFoto && yeniFotolar.length > 0 ? [] : eskiFotolar;
  const fotoSayisi = gorunenEskiler.length + yeniFotolar.length;
  const bos = icerik.trim() === "" && fotoSayisi === 0;
  const degisti = icerik !== (gunluk?.icerik ?? "") || yeniFotolar.length > 0 || fotoKaldir;

  async function fotoSec() {
    const sonuc = await ImagePicker.launchImageLibraryAsync({
      mediaTypes: ["images"],
      allowsMultipleSelection: !tekFoto,
      selectionLimit: fotoSiniri,
      quality: 0.8,
    });
    if (sonuc.canceled) return;
    if (tekFoto) {
      setYeniFotolar(sonuc.assets.slice(0, 1));
      return;
    }
    const yer = fotoSiniri - fotoSayisi;
    if (sonuc.assets.length > yer) uyar(`En fazla ${fotoSiniri} fotoğraf ekleyebilirsin`);
    setYeniFotolar([...yeniFotolar, ...sonuc.assets.slice(0, yer)]);
  }

  function fotolariKaldir() {
    setYeniFotolar([]);
    setFotoKaldir(true);
  }

  async function gonder(islem: () => Promise<void>) {
    setBekliyor(true);
    setHata("");
    try {
      await islem();
    } catch (hata: any) {
      setHata(hata.message);
      setBekliyor(false);
    }
  }

  function formOlustur() {
    const form = new FormData();
    form.append("icerik", icerik);
    yeniFotolar.forEach((foto) => fotoEkle(form, "foto", foto));
    if (fotoKaldir) form.append("fotoKaldir", "true");
    return form;
  }

  async function yayinla() {
    if (yayindaMi) {
      await istek(`/gunlukler/${gunluk!.id}`, "PUT", formOlustur());
      uyar("Günlük güncellendi");
      geri();
      return;
    }
    if (taslakMi) {
      await istek(`/taslaklar/${gunluk!.id}`, "PUT", formOlustur());
      await istek(`/taslaklar/${gunluk!.id}/yayinla`, "POST");
    } else {
      await istek("/gunlukler", "POST", formOlustur());
    }
    uyar("Günlüğün paylaşıldı");
    anaEkranaGit({ ad: "anasayfa" });
  }

  async function taslakKaydet() {
    if (taslakMi) await istek(`/taslaklar/${gunluk!.id}`, "PUT", formOlustur());
    else await istek("/taslaklar", "POST", formOlustur());
    uyar("Taslak olarak kaydedildi");
    anaEkranaGit({ ad: "taslaklar" });
  }

  function kapat() {
    if (!degisti || bos || yayindaMi) {
      geri();
      return;
    }
    Alert.alert(
      "Değişiklikler kaydedilsin mi?",
      "Yarıda bıraktığın bu günlüğü taslak olarak kaydedebilirsin. Taslaklar yayınlanmaz.",
      [
        { text: "Yazmaya dön" },
        { text: "Kaydetme", onPress: geri },
        { text: "Taslak olarak kaydet", onPress: () => gonder(taslakKaydet) },
      ],
    );
  }

  useEffect(() => {
    const dinleyici = BackHandler.addEventListener("hardwareBackPress", () => {
      kapat();
      return true;
    });
    return () => dinleyici.remove();
  });

  return (
    <ScrollView contentContainerStyle={stil.icerik} keyboardShouldPersistTaps="handled">
      <View style={stil.arali}>
        <Pressable onPress={kapat} hitSlop={12}>
          <Text style={stil.baglanti}>✕ Kapat</Text>
        </Pressable>
        <View style={[stil.satir, { gap: 8 }]}>
          {!yayindaMi && (
            <Buton
              yazi="Taslak kaydet"
              onPress={() => gonder(taslakKaydet)}
              pasif={bekliyor || bos}
              bos
              hap
            />
          )}
          <Buton
            yazi={yayindaMi ? "Kaydet" : "Paylaş"}
            onPress={() => gonder(yayinla)}
            pasif={bekliyor || bos}
            hap
          />
        </View>
      </View>

      {hata !== "" && <Text style={stil.hata}>{hata}</Text>}

      <View style={[stil.kutu, { padding: 20, borderRadius: 24 }]}>
        <View style={stil.satir}>
          <Avatar kisi={ben!} />
          <Text style={stil.ad}>{ben!.adSoyad}</Text>
          <Text style={stil.kucuk}>{ben!.meslek?.ad}</Text>
        </View>
        <TextInput
          style={{
            minHeight: 220,
            fontSize: 17,
            lineHeight: 26,
            color: renk.metin,
            textAlignVertical: "top",
          }}
          placeholder="Bugün mesleğinde neler yaşadın? Notlarını paylaş..."
          placeholderTextColor={renk.soluk}
          multiline
          maxLength={metinSiniri}
          value={icerik}
          onChangeText={setIcerik}
        />

        {fotoSayisi > 0 && (
          <View style={{ flexDirection: "row", flexWrap: "wrap", gap: 8 }}>
            {[
              ...gorunenEskiler.map((foto) => SUNUCU_ADRESI + foto),
              ...yeniFotolar.map((foto) => foto.uri),
            ].map((uri) => (
              <Image
                key={uri}
                source={{ uri }}
                style={{ width: 128, height: 128, borderRadius: 16 }}
              />
            ))}
          </View>
        )}
        {fotoSayisi > 0 && !yayindaMi && (
          <Text style={stil.hata} onPress={fotolariKaldir}>
            Fotoğrafları kaldır
          </Text>
        )}

        <View style={stil.arali}>
          {yayindaMi ? (
            <View />
          ) : (
            <Pressable onPress={fotoSec} hitSlop={12} accessibilityLabel="Fotoğraf ekle">
              <Simge ad="image" boyut={26} renkKodu={renk.vurgu} />
            </Pressable>
          )}
          <Text style={stil.soluk}>
            {icerik.length} / {metinSiniri}
          </Text>
        </View>
      </View>
    </ScrollView>
  );
}
