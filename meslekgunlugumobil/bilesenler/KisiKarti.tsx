import { Pressable, Text, View } from "react-native";
import { Kisi } from "../api";
import { useUygulama } from "../baglam";
import { useTema } from "../tema";
import Avatar from "./Avatar";
import MaviTik from "./MaviTik";
import TakipDugmesi from "./TakipDugmesi";

export default function KisiKarti({ kisi }: { kisi: Kisi }) {
  const { git } = useUygulama();
  const { stil } = useTema();

  return (
    <View style={[stil.kutu, stil.arali, { marginHorizontal: 24, marginTop: 12 }]}>
      <Pressable
        style={[stil.satir, { flex: 1 }]}
        onPress={() => git({ ad: "profil", kullaniciAdi: kisi.kullaniciAdi })}
      >
        <Avatar kisi={kisi} boyut={44} />
        <View style={{ flex: 1 }}>
          <View style={[stil.satir, { gap: 6 }]}>
            <Text style={[stil.ad, { flexShrink: 1 }]} numberOfLines={1}>
              {kisi.adSoyad}
            </Text>
            {kisi.premium && <MaviTik />}
          </View>
          <Text style={stil.soluk} numberOfLines={1}>
            @{kisi.kullaniciAdi}
            {kisi.meslekAdi && ` · ${kisi.meslekAdi}`}
          </Text>
        </View>
      </Pressable>
      {!kisi.kendisi && (
        <TakipDugmesi kullaniciAdi={kisi.kullaniciAdi} takipDurumu={kisi.takipDurumu} />
      )}
    </View>
  );
}
