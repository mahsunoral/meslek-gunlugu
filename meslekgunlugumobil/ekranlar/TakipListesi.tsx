import { useState } from "react";
import { View } from "react-native";
import KisiKarti from "../bilesenler/KisiKarti";
import Liste from "../bilesenler/Liste";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import Sekmeler from "../bilesenler/Sekmeler";
import { useTema } from "../tema";

const SEKMELER = [
  ["takipciler", "Takipçiler"],
  ["takip-edilenler", "Takip Edilenler"],
];

type TakipListesiProps = {
  kullaniciAdi: string;
  ilkSekme: string;
};

export default function TakipListesi({ kullaniciAdi, ilkSekme }: TakipListesiProps) {
  const { stil } = useTema();
  const [sekme, setSekme] = useState(ilkSekme);

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik={"@" + kullaniciAdi} geriDon />
      <View style={stil.ustBaslik}>
        <Sekmeler sekmeler={SEKMELER} secili={sekme} sec={setSekme} />
      </View>
      <Liste
        key={sekme}
        adres={`/kullanicilar/${kullaniciAdi}/${sekme}?`}
        satir={(kisi) => <KisiKarti kisi={kisi} />}
        bosYazi={sekme === "takipciler" ? "Henüz takipçi yok." : "Henüz kimse takip edilmiyor."}
      />
    </View>
  );
}
