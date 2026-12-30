import { useEffect, useState } from "react";
import { ScrollView, Text, View } from "react-native";
import { WebView } from "react-native-webview";
import { istek, SUNUCU_ADRESI } from "../api";
import { useUygulama } from "../baglam";
import Buton from "../bilesenler/Buton";
import Girdi from "../bilesenler/Girdi";
import MaviTik from "../bilesenler/MaviTik";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import { useTema } from "../tema";

export default function Premium() {
  const { ben, uyar, beniYenile } = useUygulama();
  const { stil } = useTema();
  const [fiyat, setFiyat] = useState(0);
  const [tcKimlikNo, setTcKimlikNo] = useState("");
  const [telefon, setTelefon] = useState("");
  const [adres, setAdres] = useState("");
  const [odemeFormu, setOdemeFormu] = useState("");
  const [hata, setHata] = useState("");
  const [bekliyor, setBekliyor] = useState(false);

  async function fiyatiGetir() {
    try {
      setFiyat((await istek("/premium")).fiyat);
    } catch (hata: any) {
      setHata(hata.message);
    }
  }

  useEffect(() => {
    fiyatiGetir();
  }, []);

  async function odemeyeGec() {
    setBekliyor(true);
    setHata("");
    try {
      const sonuc = await istek("/premium", "POST", { tcKimlikNo, telefon, adres });
      setOdemeFormu(sonuc.odemeFormu);
    } catch (hata: any) {
      setHata(hata.message);
    }
    setBekliyor(false);
  }

  async function sayfaDegisti(sayfaAdresi: string) {
    const bitti = sayfaAdresi.includes("/odeme?durum=") || sayfaAdresi.endsWith("/giris");
    if (!bitti || !sayfaAdresi.startsWith(SUNUCU_ADRESI)) return;
    setOdemeFormu("");
    try {
      const profil = await beniYenile();
      uyar(
        profil.premium
          ? "Ödemen alındı, Premium üyeliğin etkinleştirildi"
          : "Ödeme tamamlanamadı, kartından ücret alınmadıysa tekrar deneyebilirsin",
      );
    } catch (hata: any) {
      setHata(hata.message);
    }
  }

  const tutar = `${fiyat.toFixed(2).replace(".", ",")} TL`;

  if (odemeFormu) {
    const sayfa = `<html><head><meta name="viewport" content="width=device-width, initial-scale=1"></head>
      <body><div id="iyzipay-checkout-form" class="responsive"></div>${odemeFormu}</body></html>`;

    return (
      <View style={stil.sayfa}>
        <SayfaBasligi baslik="Ödeme ve Sipariş Onayı">
          <Text style={stil.baglanti} onPress={() => setOdemeFormu("")}>
            Vazgeç
          </Text>
        </SayfaBasligi>
        <View style={stil.ustBaslik}>
          <Text style={stil.ad}>Meslek Günlüğü Premium</Text>
          <View style={stil.arali}>
            <Text style={stil.soluk}>Adet: 1</Text>
            <Text style={stil.ad}>Genel Toplam: {tutar}</Text>
          </View>
        </View>
        <WebView
          source={{ html: sayfa, baseUrl: SUNUCU_ADRESI }}
          onNavigationStateChange={(durum) => sayfaDegisti(durum.url)}
        />
      </View>
    );
  }

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Premium Hesap" geriDon />
      <ScrollView contentContainerStyle={stil.icerik} keyboardShouldPersistTaps="handled">
        <Text style={stil.baslik}>Meslek Günlüğü Premium</Text>
        <Text style={stil.metin}>
          Premium üyeler daha uzun (10.000 karaktere kadar) ve daha görselli (4 fotoğrafa kadar)
          günlük paylaşır, profillerinde mavi Premium rozetiyle görünür. Üyelik hesabına kalıcı
          olarak tanımlanır.
        </Text>
        <View style={stil.kutu}>
          <Text style={stil.soluk}>Profilinde böyle görünecek</Text>
          <View style={[stil.satir, { gap: 6 }]}>
            <Text style={stil.ad}>{ben!.adSoyad}</Text>
            <MaviTik />
          </View>
        </View>

        {ben!.premium ? (
          <Text style={stil.baglanti}>Hesabın Premium</Text>
        ) : (
          <>
            <Girdi
              etiket="TC Kimlik No"
              keyboardType="number-pad"
              maxLength={11}
              value={tcKimlikNo}
              onChangeText={setTcKimlikNo}
            />
            <Girdi
              etiket="Telefon (isteğe bağlı)"
              placeholder="+905xxxxxxxxx"
              keyboardType="phone-pad"
              maxLength={20}
              value={telefon}
              onChangeText={setTelefon}
            />
            <Girdi etiket="Adres" multiline maxLength={200} value={adres} onChangeText={setAdres} />
            {fiyat > 0 && (
              <View style={stil.arali}>
                <Text style={stil.metin}>Toplam:</Text>
                <Text style={stil.ad}>{tutar}</Text>
              </View>
            )}
            {hata !== "" && <Text style={stil.hata}>{hata}</Text>}
            <Buton yazi="Ödemeye Geç" onPress={odemeyeGec} pasif={bekliyor || fiyat === 0} />
          </>
        )}
      </ScrollView>
    </View>
  );
}
