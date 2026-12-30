import { useEffect, useState } from "react";
import { FlatList, KeyboardAvoidingView, Modal, Pressable, Share, Text, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Gunluk, istek, Kisi, SUNUCU_ADRESI } from "../api";
import { useUygulama } from "../baglam";
import { useTema } from "../tema";
import Avatar from "./Avatar";
import Buton from "./Buton";
import Girdi from "./Girdi";
import Simge from "./Simge";

type PaylasPenceresiProps = {
  gunluk: Gunluk;
  kapat: () => void;
};

export default function PaylasPenceresi({ gunluk, kapat }: PaylasPenceresiProps) {
  const { ben, uyar, anaEkranaGit } = useUygulama();
  const { renk, stil } = useTema();
  const [aranan, setAranan] = useState("");
  const [kisiler, setKisiler] = useState<Kisi[]>([]);
  const [secililer, setSecililer] = useState<Kisi[]>([]);
  const [not, setNot] = useState("");
  const [bekliyor, setBekliyor] = useState(false);

  const adres = `${SUNUCU_ADRESI}/gunluk/${gunluk.id}`;

  async function kisileriGetir() {
    const ara = encodeURIComponent(aranan.trim());
    try {
      const sonuc = await istek(
        `/kullanicilar/${ben!.kullaniciAdi}/takip-edilenler?boyut=50&ara=${ara}`,
      );
      setKisiler(sonuc.icerik);
    } catch (hata: any) {
      uyar(hata.message);
    }
  }

  useEffect(() => {
    const zamanlayici = setTimeout(kisileriGetir, 200);
    return () => clearTimeout(zamanlayici);
  }, [aranan]);

  function seciliMi(kisi: Kisi) {
    return secililer.some((s) => s.id === kisi.id);
  }

  function kisiSec(kisi: Kisi) {
    if (seciliMi(kisi)) setSecililer(secililer.filter((s) => s.id !== kisi.id));
    else setSecililer([...secililer, kisi]);
  }

  async function gonder() {
    setBekliyor(true);
    try {
      for (const kisi of secililer) {
        const yol = `/sohbetler/${kisi.kullaniciAdi}/mesajlar`;
        await istek(yol, "POST", { icerik: adres });
        if (not.trim()) await istek(yol, "POST", { icerik: not });
      }
      kapat();
      uyar(
        secililer.length === 1
          ? `Günlük ${secililer[0].adSoyad} kişisine gönderildi`
          : `Günlük ${secililer.length} kişiye gönderildi`,
      );
    } catch (hata: any) {
      kapat();
      uyar(hata.message);
    }
  }

  function kisileriBul() {
    kapat();
    anaEkranaGit({ ad: "kesfet", sekme: "kisiler" });
  }

  return (
    <Modal animationType="slide" onRequestClose={kapat}>
      <SafeAreaView style={stil.sayfa}>
        <KeyboardAvoidingView style={{ flex: 1, padding: 24, gap: 16 }} behavior="padding">
          <Pressable style={stil.arali} onPress={kapat} accessibilityLabel="Kapat">
            <Text style={stil.baslik}>Paylaş</Text>
            <Simge ad="close" />
          </Pressable>
          <Girdi
            placeholder="Takip ettiğin kişilerde ara"
            value={aranan}
            onChangeText={setAranan}
          />
          <FlatList
            data={kisiler}
            keyExtractor={(kisi) => String(kisi.id)}
            keyboardShouldPersistTaps="handled"
            ListEmptyComponent={
              <View style={{ gap: 12 }}>
                <Text style={stil.soluk}>
                  {aranan.trim()
                    ? `“${aranan.trim()}” ile eşleşen, takip ettiğin biri yok.`
                    : "Takip ettiğin kişiler burada listelenir, günlükleri onlara mesajla gönderebilirsin."}
                </Text>
                <Text style={stil.baglanti} onPress={kisileriBul}>
                  Keşfet’te kişileri bul
                </Text>
              </View>
            }
            renderItem={({ item }) => (
              <Pressable
                style={[stil.satir, { paddingVertical: 10 }]}
                onPress={() => kisiSec(item)}
              >
                <Avatar kisi={item} boyut={44} />
                <View style={{ flex: 1 }}>
                  <Text style={stil.ad}>{item.adSoyad}</Text>
                  <Text style={stil.soluk}>@{item.kullaniciAdi}</Text>
                </View>
                {seciliMi(item) && <Simge ad="check" boyut={24} renkKodu={renk.vurgu} />}
              </Pressable>
            )}
          />
          {secililer.length > 0 && (
            <>
              <Girdi
                placeholder="Mesaj ekle (isteğe bağlı)"
                maxLength={500}
                value={not}
                onChangeText={setNot}
              />
              <Buton
                yazi={secililer.length > 1 ? `Gönder (${secililer.length})` : "Gönder"}
                onPress={gonder}
                pasif={bekliyor}
              />
            </>
          )}
          <Buton
            yazi="Bağlantıyı paylaş veya kopyala"
            onPress={() => Share.share({ message: adres })}
            bos
          />
        </KeyboardAvoidingView>
      </SafeAreaView>
    </Modal>
  );
}
