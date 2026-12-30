import { View } from "react-native";
import BosDurum from "../bilesenler/BosDurum";
import GunlukKarti from "../bilesenler/GunlukKarti";
import Liste from "../bilesenler/Liste";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import { useTema } from "../tema";

export default function AnaSayfa() {
  const { stil } = useTema();

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Akış" />
      <Liste
        adres="/gunlukler/takip-akisi?"
        satir={(gunluk, yenile) => <GunlukKarti gunluk={gunluk} silindi={yenile} />}
        bosDurum={
          <BosDurum
            baslik="Takip ettiğin kimse henüz yazmadı"
            aciklama="Keşfet sayfasından meslektaşlarını bulup takip edebilirsin; günlükleri burada görünür."
            dugme="Keşfet"
            ekran="kesfet"
          />
        }
      />
    </View>
  );
}
