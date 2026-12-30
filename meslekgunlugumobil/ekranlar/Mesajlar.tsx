import { useEffect, useState } from "react";
import { FlatList, Pressable, Text, View } from "react-native";
import { istek, SohbetOzeti } from "../api";
import { mesajOzeti, useUygulama } from "../baglam";
import Avatar from "../bilesenler/Avatar";
import Girdi from "../bilesenler/Girdi";
import Rozet from "../bilesenler/Rozet";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import { mesajDinle } from "../soket";
import { useTema } from "../tema";
import { sohbetZamani } from "../zaman";

export default function Mesajlar() {
  const { git } = useUygulama();
  const { stil } = useTema();
  const [aranan, setAranan] = useState("");
  const [sohbetler, setSohbetler] = useState<SohbetOzeti[]>([]);
  const [yukleniyor, setYukleniyor] = useState(true);
  const [hata, setHata] = useState("");

  async function getir() {
    try {
      setSohbetler(await istek(`/sohbetler?ara=${encodeURIComponent(aranan.trim())}`));
      setHata("");
    } catch (hata: any) {
      setHata(hata.message);
    }
    setYukleniyor(false);
  }

  useEffect(() => {
    const zamanlayici = setTimeout(getir, aranan ? 250 : 0);
    const dinlemeyiBirak = mesajDinle(getir);
    return () => {
      clearTimeout(zamanlayici);
      dinlemeyiBirak();
    };
  }, [aranan]);

  let bosYazi = "Henüz mesajın yok. Bir profildeki “Mesaj At” düğmesiyle sohbet başlatabilirsin.";
  if (aranan.trim()) bosYazi = "Aramanla eşleşen sohbet yok.";
  if (yukleniyor) bosYazi = "Yükleniyor...";

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Mesajlar" />
      <View style={stil.ustBaslik}>
        <Girdi placeholder="Meslektaş veya sohbet ara..." value={aranan} onChangeText={setAranan} />
        {hata !== "" && <Text style={stil.hata}>{hata}</Text>}
      </View>
      <FlatList
        data={sohbetler}
        keyExtractor={(sohbet) => String(sohbet.id)}
        refreshing={false}
        onRefresh={getir}
        keyboardShouldPersistTaps="handled"
        ListEmptyComponent={<Text style={[stil.soluk, stil.icerik]}>{hata ? "" : bosYazi}</Text>}
        renderItem={({ item }) => {
          const kisi = item.karsiKullanici;
          const ozet = mesajOzeti(item.sonMesaj ?? "");
          return (
            <Pressable
              style={[stil.satir, stil.kart, { paddingVertical: 14 }]}
              onPress={() => git({ ad: "sohbet", kullaniciAdi: kisi.kullaniciAdi })}
            >
              <Avatar kisi={kisi} boyut={44} />
              <View style={{ flex: 1 }}>
                <View style={stil.arali}>
                  <Text style={[stil.ad, { flexShrink: 1 }]} numberOfLines={1}>
                    {kisi.adSoyad}
                  </Text>
                  <Text style={stil.soluk}>{sohbetZamani(item.sonMesajZamani)}</Text>
                </View>
                <View style={stil.arali}>
                  <Text style={[stil.soluk, { flexShrink: 1 }]} numberOfLines={1}>
                    {item.sonMesajBenden ? "Sen: " + ozet : ozet}
                  </Text>
                  <Rozet sayi={item.okunmamisSayisi} />
                </View>
              </View>
            </Pressable>
          );
        }}
      />
    </View>
  );
}
