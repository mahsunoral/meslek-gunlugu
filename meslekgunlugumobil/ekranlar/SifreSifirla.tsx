import { useState } from "react";
import { ScrollView, Text, View } from "react-native";
import { istek } from "../api";
import { useUygulama } from "../baglam";
import Buton from "../bilesenler/Buton";
import Girdi from "../bilesenler/Girdi";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import { useTema } from "../tema";

export default function SifreSifirla() {
  const { geri, uyar } = useUygulama();
  const { stil } = useTema();
  const [email, setEmail] = useState("");
  const [kodGonderildi, setKodGonderildi] = useState(false);
  const [kod, setKod] = useState("");
  const [yeniSifre, setYeniSifre] = useState("");
  const [tekrar, setTekrar] = useState("");
  const [hata, setHata] = useState("");
  const [bekliyor, setBekliyor] = useState(false);

  async function kodIste() {
    const sonuc = await istek("/kimlik/sifre-sifirlama/kod", "POST", { email: email.trim() });
    uyar(sonuc.mesaj);
    setKodGonderildi(true);
  }

  async function sifreyiDegistir() {
    if (yeniSifre !== tekrar) throw new Error("Şifreler eşleşmiyor");
    const bilgiler = { email: email.trim(), kod: kod.trim(), yeniSifre };
    const sonuc = await istek("/kimlik/sifre-sifirlama/onay", "POST", bilgiler);
    uyar(sonuc.mesaj);
    geri();
  }

  async function gonder() {
    setBekliyor(true);
    setHata("");
    try {
      await (kodGonderildi ? sifreyiDegistir() : kodIste());
    } catch (hata: any) {
      setHata(hata.message);
    }
    setBekliyor(false);
  }

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Şifre Sıfırlama" geriDon />
      <ScrollView contentContainerStyle={stil.icerik} keyboardShouldPersistTaps="handled">
        <Text style={stil.soluk}>
          {kodGonderildi
            ? "E-postana gelen 6 haneli kodu ve yeni şifreni yaz."
            : "Hesabının e-posta adresini yaz, sana şifre sıfırlama kodu gönderelim."}
        </Text>
        <Girdi
          etiket="E-posta"
          placeholder="ornek@meslekgunlugu.com"
          autoCapitalize="none"
          keyboardType="email-address"
          editable={!kodGonderildi}
          value={email}
          onChangeText={setEmail}
        />
        {kodGonderildi && (
          <>
            <Girdi
              etiket="Doğrulama Kodu"
              placeholder="6 haneli kod"
              keyboardType="number-pad"
              maxLength={6}
              value={kod}
              onChangeText={setKod}
            />
            <Girdi
              etiket="Yeni Şifre"
              placeholder="En az 6 karakter"
              secureTextEntry
              maxLength={72}
              value={yeniSifre}
              onChangeText={setYeniSifre}
            />
            <Girdi
              etiket="Yeni Şifre (tekrar)"
              placeholder="Şifreni tekrar yaz"
              secureTextEntry
              maxLength={72}
              value={tekrar}
              onChangeText={setTekrar}
            />
          </>
        )}
        {hata !== "" && <Text style={stil.hata}>{hata}</Text>}
        <Buton
          yazi={kodGonderildi ? "Şifreyi Değiştir" : "Kod Gönder"}
          onPress={gonder}
          pasif={bekliyor}
        />
      </ScrollView>
    </View>
  );
}
