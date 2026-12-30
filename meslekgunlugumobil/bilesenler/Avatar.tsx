import { Image, Text, View } from "react-native";
import { SUNUCU_ADRESI } from "../api";
import { useTema } from "../tema";

type AvatarProps = {
  kisi: { id: number; adSoyad: string; profilFotoUrl: string | null };
  boyut?: number;
};

export default function Avatar({ kisi, boyut = 40 }: AvatarProps) {
  const { renk } = useTema();
  const olcu = { width: boyut, height: boyut, borderRadius: boyut / 2 };

  if (kisi.profilFotoUrl) {
    return <Image source={{ uri: SUNUCU_ADRESI + kisi.profilFotoUrl }} style={olcu} />;
  }

  const kelimeler = kisi.adSoyad.trim().split(/\s+/);
  const son = kelimeler.length > 1 ? kelimeler[kelimeler.length - 1][0] : "";
  const harfler = (kelimeler[0][0] + son).toLocaleUpperCase("tr-TR");

  return (
    <View
      style={[
        olcu,
        {
          alignItems: "center",
          justifyContent: "center",
          backgroundColor: kisi.id % 2 === 0 ? renk.ana : renk.ikinci,
        },
      ]}
    >
      <Text style={{ color: "#FFFFFF", fontSize: 15, fontWeight: "600" }}>{harfler}</Text>
    </View>
  );
}
