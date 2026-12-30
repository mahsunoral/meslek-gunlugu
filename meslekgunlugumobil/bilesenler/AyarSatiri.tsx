import { Pressable, Switch, Text, View } from "react-native";
import { useTema } from "../tema";
import Simge, { SimgeAdi } from "./Simge";

type AyarSatiriProps = {
  baslik: string;
  aciklama?: string;
  simge?: SimgeAdi;
  acik?: boolean;
  onPress: () => void;
};

export default function AyarSatiri({ baslik, aciklama, simge, acik, onPress }: AyarSatiriProps) {
  const { renk, stil } = useTema();

  return (
    <Pressable style={[stil.kart, stil.arali, { paddingVertical: 18 }]} onPress={onPress}>
      {simge && <Simge ad={simge} boyut={22} renkKodu={renk.vurgu} />}
      <View style={{ flex: 1 }}>
        <Text style={stil.ad}>{baslik}</Text>
        {aciklama && <Text style={stil.soluk}>{aciklama}</Text>}
      </View>
      {acik === undefined ? (
        <Simge ad="chevron_right" />
      ) : (
        <Switch
          value={acik}
          onValueChange={onPress}
          trackColor={{ true: renk.ana, false: renk.cizgi }}
          thumbColor="#FFFFFF"
          accessibilityLabel={baslik}
        />
      )}
    </Pressable>
  );
}
