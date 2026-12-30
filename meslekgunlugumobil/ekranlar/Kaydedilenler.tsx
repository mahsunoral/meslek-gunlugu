import { View } from "react-native";
import BosDurum from "../bilesenler/BosDurum";
import GunlukKarti from "../bilesenler/GunlukKarti";
import Liste from "../bilesenler/Liste";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import { useTema } from "../tema";

export default function Kaydedilenler() {
  const { stil } = useTema();

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Kaydedilenler" />
      <Liste
        adres="/kaydedilenler?"
        satir={(gunluk, yenile) => <GunlukKarti gunluk={gunluk} silindi={yenile} />}
        bosDurum={
          <BosDurum
            baslik="Kaydedilmiş günlük bulunmuyor"
            aciklama="İlham aldığın veya daha sonra tekrar okumak istediğin meslek günlüklerini yer imine ekle; hepsi burada seni bekler."
            dugme="Akışa Göz At"
            ekran="anasayfa"
          />
        }
      />
    </View>
  );
}
