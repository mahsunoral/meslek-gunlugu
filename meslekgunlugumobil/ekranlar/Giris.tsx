import { useState } from "react";
import { Pressable, ScrollView, Text, View } from "react-native";
import { istek, Meslek } from "../api";
import { useUygulama } from "../baglam";
import Buton from "../bilesenler/Buton";
import Girdi from "../bilesenler/Girdi";
import Logo from "../bilesenler/Logo";
import MeslekSecici from "../bilesenler/MeslekSecici";
import { useTema } from "../tema";

export default function Giris() {
  const { git, anaEkranaGit, girisYapildi, uyar } = useUygulama();
  const { renk, stil } = useTema();
  const [kayitMi, setKayitMi] = useState(false);
  const [kimlik, setKimlik] = useState("");
  const [sifre, setSifre] = useState("");
  const [adSoyad, setAdSoyad] = useState("");
  const [kullaniciAdi, setKullaniciAdi] = useState("");
  const [email, setEmail] = useState("");
  const [meslek, setMeslek] = useState<Meslek | null>(null);
  const [hata, setHata] = useState("");
  const [bekliyor, setBekliyor] = useState(false);

  async function gonder() {
    setBekliyor(true);
    setHata("");
    try {
      const sonuc = kayitMi
        ? await istek("/kimlik/kayit", "POST", {
            adSoyad,
            kullaniciAdi,
            email: email.trim(),
            sifre,
            meslekId: meslek?.id,
          })
        : await istek("/kimlik/giris", "POST", { kimlik, sifre });
      await girisYapildi(sonuc.token);
      if (kayitMi) uyar("Hoş geldin! Hesabın oluşturuldu.");
    } catch (hata: any) {
      setHata(hata.message);
      setBekliyor(false);
    }
  }

  function sekmeDegistir(kayitSekmesi: boolean) {
    setKayitMi(kayitSekmesi);
    setSifre("");
    setHata("");
  }

  return (
    <ScrollView
      contentContainerStyle={{ flexGrow: 1, justifyContent: "center", padding: 24, gap: 18 }}
      keyboardShouldPersistTaps="handled"
    >
      <View style={{ alignItems: "center", gap: 12 }}>
        <Logo />
        <Text style={stil.baslik}>Hoş Geldin</Text>
        <Text style={[stil.metin, { color: renk.soluk, textAlign: "center" }]}>
          Hesabına giriş yap veya yeni bir günlük hesabı oluştur.
        </Text>
      </View>

      <View style={[stil.kutu, { flexDirection: "row", padding: 4, gap: 0 }]}>
        {[false, true].map((kayitSekmesi) => (
          <Pressable
            key={String(kayitSekmesi)}
            style={{
              flex: 1,
              alignItems: "center",
              paddingVertical: 10,
              borderRadius: 12,
              backgroundColor: kayitMi === kayitSekmesi ? renk.ana : "transparent",
            }}
            onPress={() => sekmeDegistir(kayitSekmesi)}
          >
            <Text style={[stil.baglanti, kayitMi === kayitSekmesi && { color: "#FFFFFF" }]}>
              {kayitSekmesi ? "Kayıt Ol" : "Giriş Yap"}
            </Text>
          </Pressable>
        ))}
      </View>

      {kayitMi ? (
        <>
          <Girdi
            etiket="Ad Soyad"
            placeholder="Ahmet Yılmaz"
            maxLength={80}
            value={adSoyad}
            onChangeText={setAdSoyad}
          />
          <Girdi
            etiket="Kullanıcı Adı"
            placeholder="ahmetyilmaz"
            autoCapitalize="none"
            maxLength={30}
            value={kullaniciAdi}
            onChangeText={setKullaniciAdi}
          />
          <Girdi
            etiket="E-posta"
            placeholder="ornek@meslekgunlugu.com"
            autoCapitalize="none"
            keyboardType="email-address"
            maxLength={120}
            value={email}
            onChangeText={setEmail}
          />
          <View style={{ gap: 6 }}>
            <Text style={stil.soluk}>Meslek</Text>
            <MeslekSecici secili={meslek} sec={setMeslek} bosYazi="Mesleğini seç" />
          </View>
        </>
      ) : (
        <Girdi
          etiket="E-posta veya Kullanıcı Adı"
          placeholder="ornek@meslekgunlugu.com"
          autoCapitalize="none"
          value={kimlik}
          onChangeText={setKimlik}
        />
      )}
      <Girdi
        etiket="Şifre"
        placeholder={kayitMi ? "En az 6 karakter" : "••••••••"}
        autoCapitalize="none"
        secureTextEntry
        maxLength={72}
        value={sifre}
        onChangeText={setSifre}
      />
      {!kayitMi && (
        <Text style={stil.kucuk} onPress={() => git({ ad: "sifre" })}>
          Şifremi unuttum
        </Text>
      )}

      {hata !== "" && <Text style={stil.hata}>{hata}</Text>}

      <Buton yazi={kayitMi ? "Kayıt Ol" : "Giriş Yap"} onPress={gonder} pasif={bekliyor} />
      <Text
        style={[stil.kucuk, { textAlign: "center", padding: 8 }]}
        onPress={() => anaEkranaGit({ ad: "kesfet" })}
      >
        Giriş yapmadan keşfet →
      </Text>
    </ScrollView>
  );
}
