import { useState } from "react";
import { View } from "react-native";
import BosDurum from "../bilesenler/BosDurum";
import GunlukKarti from "../bilesenler/GunlukKarti";
import Liste from "../bilesenler/Liste";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import Sekmeler from "../bilesenler/Sekmeler";
import { useTema } from "../tema";

const SEKMELER = [
  ["tumu", "Tümü"],
  ["takip", "Takip Edilenler"],
];

export default function AnaSayfa() {
  const { stil } = useTema();
  const [sekme, setSekme] = useState("tumu");

  const takip = sekme === "takip";

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Akış">
        <View>
          <Sekmeler sekmeler={SEKMELER} secili={sekme} sec={setSekme} />
        </View>
      </SayfaBasligi>
      <Liste
        key={sekme}
        adres={takip ? "/gunlukler/takip-akisi?" : "/arama/gunlukler?siralama=YENI&"}
        satir={(gunluk, yenile) => <GunlukKarti gunluk={gunluk} silindi={yenile} />}
        bosDurum={
          takip ? (
            <BosDurum
              baslik="Takip ettiğin kimse henüz yazmadı"
              aciklama="Keşfet sayfasından meslektaşlarını bulup takip edebilirsin; günlükleri burada görünür."
              dugme="Keşfet"
              ekran="kesfet"
            />
          ) : (
            <BosDurum
              baslik="Henüz günlük paylaşılmadı"
              aciklama="Mesleğinde bugün neler yaşadığını yazarak ilk günlüğü sen paylaşabilirsin."
              dugme="Günlük Yaz"
              ekran="yaz"
            />
          )
        }
      />
    </View>
  );
}
