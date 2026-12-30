import { ReactElement, useEffect, useState } from "react";
import { FlatList, Text, View } from "react-native";
import { istek } from "../api";
import { useTema } from "../tema";
import Buton from "./Buton";

type ListeProps = {
  adres: string;
  satir: (oge: any, yenile: () => void) => ReactElement;
  bosYazi?: string;
  bosDurum?: ReactElement;
  ust?: ReactElement;
};

export default function Liste({ adres, satir, bosYazi, bosDurum, ust }: ListeProps) {
  const { stil } = useTema();
  const [ogeler, setOgeler] = useState<any[]>([]);
  const [sayfa, setSayfa] = useState(0);
  const [sonSayfa, setSonSayfa] = useState(true);
  const [yukleniyor, setYukleniyor] = useState(true);
  const [hata, setHata] = useState("");

  async function getir(yeniSayfa: number) {
    setYukleniyor(true);
    setHata("");
    try {
      const sonuc = await istek(`${adres}sayfa=${yeniSayfa}`);
      setOgeler(yeniSayfa === 0 ? sonuc.icerik : [...ogeler, ...sonuc.icerik]);
      setSonSayfa(sonuc.sonSayfa);
      setSayfa(yeniSayfa);
    } catch (hata: any) {
      setHata(hata.message);
    }
    setYukleniyor(false);
  }

  useEffect(() => {
    getir(0);
  }, []);

  return (
    <FlatList
      data={ogeler}
      keyExtractor={(oge, sira) => `${oge.id ?? oge.yorum?.id}-${sira}`}
      renderItem={({ item }) => satir(item, () => getir(0))}
      refreshing={yukleniyor}
      onRefresh={() => getir(0)}
      keyboardShouldPersistTaps="handled"
      ListHeaderComponent={ust}
      ListFooterComponent={
        <View style={stil.icerik}>
          {hata !== "" && <Text style={stil.hata}>{hata}</Text>}
          {!yukleniyor &&
            hata === "" &&
            ogeler.length === 0 &&
            (bosDurum ?? <Text style={stil.soluk}>{bosYazi}</Text>)}
          {!sonSayfa && (
            <Buton yazi="Daha fazla göster" onPress={() => getir(sayfa + 1)} pasif={yukleniyor} />
          )}
        </View>
      }
    />
  );
}
