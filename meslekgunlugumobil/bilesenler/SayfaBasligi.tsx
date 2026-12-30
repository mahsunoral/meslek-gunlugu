import { ReactNode } from "react";
import { Pressable, Text, View } from "react-native";
import { useUygulama } from "../baglam";
import { useTema } from "../tema";
import Simge from "./Simge";

type SayfaBasligiProps = {
  baslik: string;
  geriDon?: boolean;
  children?: ReactNode;
};

export default function SayfaBasligi({ baslik, geriDon, children }: SayfaBasligiProps) {
  const { geri } = useUygulama();
  const { renk, stil } = useTema();

  return (
    <View style={[stil.ustBaslik, stil.arali, { minHeight: 68 }]}>
      <View style={[stil.satir, { flexShrink: 1 }]}>
        {geriDon && (
          <Pressable onPress={geri} hitSlop={12} accessibilityLabel="Geri dön">
            <Simge ad="arrow_back" boyut={24} renkKodu={renk.metin} />
          </Pressable>
        )}
        <Text style={[stil.baslik, { flexShrink: 1 }]}>{baslik}</Text>
      </View>
      {children}
    </View>
  );
}
