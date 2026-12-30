import { useEffect, useState } from "react";
import { ScrollView, Text, View } from "react-native";
import { Ayar, istek } from "../api";
import { useUygulama } from "../baglam";
import AyarSatiri from "../bilesenler/AyarSatiri";
import Buton from "../bilesenler/Buton";
import Girdi from "../bilesenler/Girdi";
import SayfaBasligi from "../bilesenler/SayfaBasligi";
import { useTema } from "../tema";

export default function Gizlilik() {
  const { uyar, beniYenile } = useUygulama();
  const { stil } = useTema();
  const [ayar, setAyar] = useState<Ayar | null>(null);
  const [acikForm, setAcikForm] = useState("");
  const [kullaniciAdi, setKullaniciAdi] = useState("");
  const [mevcutSifre, setMevcutSifre] = useState("");
  const [yeniSifre, setYeniSifre] = useState("");
  const [tekrar, setTekrar] = useState("");
  const [hata, setHata] = useState("");
  const [bekliyor, setBekliyor] = useState(false);

  async function calistir(islem: () => Promise<void>) {
    setBekliyor(true);
    setHata("");
    try {
      await islem();
    } catch (hata: any) {
      setHata(hata.message);
    }
    setBekliyor(false);
  }

  async function getir() {
    const sonuc = await istek("/ayarlar");
    setAyar(sonuc);
    setKullaniciAdi(sonuc.kullaniciAdi);
  }

  useEffect(() => {
    calistir(getir);
  }, []);

  function formAc(form: string) {
    setAcikForm(acikForm === form ? "" : form);
    setHata("");
  }

  async function gizliligiDegistir() {
    setAyar(await istek("/ayarlar/gizlilik", "PUT", { gizliProfil: !ayar!.gizliProfil }));
  }

  async function kullaniciAdiniDegistir() {
    const veri = { yeniKullaniciAdi: kullaniciAdi };
    setAyar(await istek("/ayarlar/kullanici-adi", "PUT", veri));
    await beniYenile();
    setAcikForm("");
    uyar("Kullanıcı adın değiştirildi");
  }

  async function sifreyiDegistir() {
    if (yeniSifre !== tekrar) throw new Error("Şifreler eşleşmiyor");
    const sonuc = await istek("/ayarlar/sifre", "PUT", { mevcutSifre, yeniSifre });
    setMevcutSifre("");
    setYeniSifre("");
    setTekrar("");
    setAcikForm("");
    uyar(sonuc.mesaj);
  }

  return (
    <View style={stil.sayfa}>
      <SayfaBasligi baslik="Gizlilik ve Güvenlik" geriDon />
      <ScrollView keyboardShouldPersistTaps="handled">
        {hata !== "" && <Text style={[stil.hata, stil.icerik]}>{hata}</Text>}
        {ayar && (
          <>
            <AyarSatiri
              baslik="Gizli Profil"
              aciklama="Profilini yalnızca takipçilerin görebilir"
              simge="lock"
              acik={ayar.gizliProfil}
              onPress={() => calistir(gizliligiDegistir)}
            />
            <AyarSatiri
              baslik="Kullanıcı Adını Değiştir"
              aciklama={"@" + ayar.kullaniciAdi}
              simge="alternate_email"
              onPress={() => formAc("kullanici-adi")}
            />
            {acikForm === "kullanici-adi" && (
              <View style={stil.icerik}>
                <Text style={stil.soluk}>
                  Küçük harf, rakam, nokta ve alt çizgi kullanabilirsin.
                </Text>
                <Girdi
                  placeholder="Yeni kullanıcı adı"
                  autoCapitalize="none"
                  maxLength={30}
                  value={kullaniciAdi}
                  onChangeText={setKullaniciAdi}
                />
                <Buton
                  yazi="Kaydet"
                  onPress={() => calistir(kullaniciAdiniDegistir)}
                  pasif={bekliyor}
                />
              </View>
            )}
            <AyarSatiri baslik="Şifreyi Değiştir" simge="key" onPress={() => formAc("sifre")} />
            {acikForm === "sifre" && (
              <View style={stil.icerik}>
                <Girdi
                  placeholder="Mevcut şifre"
                  secureTextEntry
                  value={mevcutSifre}
                  onChangeText={setMevcutSifre}
                />
                <Girdi
                  placeholder="Yeni şifre (en az 6 karakter)"
                  secureTextEntry
                  maxLength={72}
                  value={yeniSifre}
                  onChangeText={setYeniSifre}
                />
                <Girdi
                  placeholder="Yeni şifre (tekrar)"
                  secureTextEntry
                  maxLength={72}
                  value={tekrar}
                  onChangeText={setTekrar}
                />
                <Buton
                  yazi="Yeni Şifreyi Kaydet"
                  onPress={() => calistir(sifreyiDegistir)}
                  pasif={bekliyor}
                />
              </View>
            )}
          </>
        )}
      </ScrollView>
    </View>
  );
}
