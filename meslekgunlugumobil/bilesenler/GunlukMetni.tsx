import { useState } from "react";
import { Text, View } from "react-native";
import { useTema } from "../tema";

const SATIR_SINIRI = 7;

type GunlukMetniProps = {
  icerik: string;
  kisalt?: boolean;
};

export default function GunlukMetni({ icerik, kisalt }: GunlukMetniProps) {
  const { stil } = useTema();
  const [acik, setAcik] = useState(false);

  const baslik = icerik.match(/^[^:\n]{2,80}:(?=\s)/)?.[0] ?? "";
  const uzun = icerik.length > 300 || icerik.split("\n").length > SATIR_SINIRI;
  const kisa = kisalt && uzun && !acik;

  return (
    <View style={{ gap: 6 }}>
      <Text style={stil.metin} numberOfLines={kisa ? SATIR_SINIRI : undefined}>
        <Text style={stil.kalin}>{baslik}</Text>
        {icerik.slice(baslik.length)}
      </Text>
      {kisa && (
        <Text style={stil.baglanti} onPress={() => setAcik(true)}>
          Devamını oku
        </Text>
      )}
    </View>
  );
}
