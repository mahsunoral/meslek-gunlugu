import { Text, View } from "react-native";
import { useUygulama } from "../baglam";
import { useTema } from "../tema";
import Buton from "./Buton";

type BosDurumProps = {
  baslik: string;
  aciklama: string;
  dugme: string;
  ekran: string;
};

export default function BosDurum({ baslik, aciklama, dugme, ekran }: BosDurumProps) {
  const { anaEkranaGit } = useUygulama();
  const { stil } = useTema();

  return (
    <View style={{ alignItems: "center", gap: 12, paddingVertical: 48 }}>
      <Text style={[stil.baslik, { textAlign: "center" }]}>{baslik}</Text>
      <Text style={[stil.soluk, { textAlign: "center" }]}>{aciklama}</Text>
      <Buton yazi={dugme} onPress={() => anaEkranaGit({ ad: ekran })} />
    </View>
  );
}
