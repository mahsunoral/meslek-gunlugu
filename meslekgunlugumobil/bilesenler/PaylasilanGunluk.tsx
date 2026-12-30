import { useEffect, useState } from "react";
import { Image, Pressable, Text, View } from "react-native";
import { Gunluk, istek, SUNUCU_ADRESI } from "../api";
import { useUygulama } from "../baglam";
import { useTema } from "../tema";
import Avatar from "./Avatar";

export default function PaylasilanGunluk({ gunlukId }: { gunlukId: number }) {
  const { git } = useUygulama();
  const { stil } = useTema();
  const [gunluk, setGunluk] = useState<Gunluk | null>(null);
  const [bulunamadi, setBulunamadi] = useState(false);

  async function getir() {
    try {
      setGunluk(await istek(`/gunlukler/${gunlukId}`));
    } catch {
      setBulunamadi(true);
    }
  }

  useEffect(() => {
    getir();
  }, []);

  if (bulunamadi) {
    return (
      <View style={stil.kutu}>
        <Text style={stil.soluk}>Bu günlük artık görüntülenemiyor.</Text>
      </View>
    );
  }

  return (
    <Pressable style={[stil.kutu, { width: 260 }]} onPress={() => git({ ad: "detay", gunlukId })}>
      {gunluk && (
        <>
          {gunluk.fotoUrl && (
            <Image
              source={{ uri: SUNUCU_ADRESI + gunluk.fotoUrl }}
              style={[stil.foto, { height: 140 }]}
            />
          )}
          <View style={stil.satir}>
            <Avatar kisi={gunluk.yazar} boyut={32} />
            <View style={{ flex: 1 }}>
              <Text style={stil.ad} numberOfLines={1}>
                {gunluk.yazar.adSoyad}
              </Text>
              <Text style={stil.soluk}>@{gunluk.yazar.kullaniciAdi}</Text>
            </View>
          </View>
          {!!gunluk.icerik && (
            <Text style={stil.metin} numberOfLines={3}>
              {gunluk.icerik}
            </Text>
          )}
        </>
      )}
      <Text style={stil.kucuk}>Günlüğü görüntüle</Text>
    </Pressable>
  );
}
