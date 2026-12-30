import { Pressable, Text, View } from "react-native";
import { Kisi } from "../api";
import { useUygulama } from "../baglam";
import { useTema } from "../tema";
import Avatar from "./Avatar";
import MaviTik from "./MaviTik";
import Simge from "./Simge";

type YazarSatiriProps = {
  kisi: Kisi;
  zaman: string;
  ek?: string;
  menuAc?: () => void;
};

export default function YazarSatiri({ kisi, zaman, ek, menuAc }: YazarSatiriProps) {
  const { git } = useUygulama();
  const { renk, stil } = useTema();

  return (
    <View style={stil.satir}>
      <Pressable
        style={[stil.satir, { flex: 1 }]}
        onPress={() => git({ ad: "profil", kullaniciAdi: kisi.kullaniciAdi })}
      >
        <Avatar kisi={kisi} />
        <View style={{ flex: 1 }}>
          <View style={[stil.satir, { gap: 6 }]}>
            <Text style={[stil.ad, { flexShrink: 1 }]} numberOfLines={1}>
              {kisi.adSoyad}
            </Text>
            {kisi.premium && <MaviTik />}
            <Text style={[stil.soluk, { flexShrink: 1 }]} numberOfLines={1}>
              @{kisi.kullaniciAdi}
            </Text>
          </View>
          <Text style={stil.kucuk}>
            {kisi.meslekAdi ? `${kisi.meslekAdi} · ${zaman}` : zaman}
            {ek && <Text style={{ color: renk.soluk }}> · {ek}</Text>}
          </Text>
        </View>
      </Pressable>
      {menuAc && (
        <Pressable onPress={menuAc} hitSlop={12} accessibilityLabel="Seçenekler">
          <Simge ad="more_vert" />
        </Pressable>
      )}
    </View>
  );
}
