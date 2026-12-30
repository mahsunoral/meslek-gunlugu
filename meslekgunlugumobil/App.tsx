import * as SecureStore from "expo-secure-store";
import { StatusBar } from "expo-status-bar";
import { useEffect, useRef, useState } from "react";
import {
  AppState,
  BackHandler,
  Image,
  KeyboardAvoidingView,
  Modal,
  Pressable,
  StyleSheet,
  Text,
  View,
} from "react-native";
import { SafeAreaProvider, SafeAreaView } from "react-native-safe-area-context";
import { Gunluk, istek, oturumAyarla, Profil, SUNUCU_ADRESI } from "./api";
import { Ekran, mesajOzeti, UygulamaBaglami } from "./baglam";
import Buton from "./bilesenler/Buton";
import Logo from "./bilesenler/Logo";
import Menu from "./bilesenler/Menu";
import PaylasPenceresi from "./bilesenler/PaylasPenceresi";
import UstCubuk from "./bilesenler/UstCubuk";
import AnaSayfa from "./ekranlar/AnaSayfa";
import Ayarlar from "./ekranlar/Ayarlar";
import Bildirimler from "./ekranlar/Bildirimler";
import Giris from "./ekranlar/Giris";
import Gizlilik from "./ekranlar/Gizlilik";
import GunlukDetay from "./ekranlar/GunlukDetay";
import GunlukYaz from "./ekranlar/GunlukYaz";
import Kaydedilenler from "./ekranlar/Kaydedilenler";
import Kesfet from "./ekranlar/Kesfet";
import Mesajlar from "./ekranlar/Mesajlar";
import Premium from "./ekranlar/Premium";
import ProfilEkrani from "./ekranlar/Profil";
import ProfilDuzenle from "./ekranlar/ProfilDuzenle";
import SifreSifirla from "./ekranlar/SifreSifirla";
import Sohbet from "./ekranlar/Sohbet";
import TakipListesi from "./ekranlar/TakipListesi";
import Taslaklar from "./ekranlar/Taslaklar";
import { mesajDinle, soketBaslat, soketDurdur } from "./soket";
import { KoyuTema, useTema } from "./tema";
import { saatFarkiniOgren } from "./zaman";

function EkranGoster({ ekran }: { ekran: Ekran }) {
  const kullaniciAdi = ekran.kullaniciAdi!;

  switch (ekran.ad) {
    case "giris":
      return <Giris />;
    case "sifre":
      return <SifreSifirla />;
    case "kesfet":
      return <Kesfet ilkSekme={ekran.sekme} />;
    case "yaz":
      return <GunlukYaz gunluk={ekran.gunluk} />;
    case "detay":
      return <GunlukDetay gunlukId={ekran.gunlukId!} />;
    case "profil":
      return <ProfilEkrani kullaniciAdi={kullaniciAdi} />;
    case "takipciler":
    case "takip-edilenler":
      return <TakipListesi kullaniciAdi={kullaniciAdi} ilkSekme={ekran.ad} />;
    case "profil-duzenle":
      return <ProfilDuzenle />;
    case "bildirimler":
      return <Bildirimler />;
    case "mesajlar":
      return <Mesajlar />;
    case "sohbet":
      return <Sohbet kullaniciAdi={kullaniciAdi} />;
    case "kaydedilenler":
      return <Kaydedilenler />;
    case "taslaklar":
      return <Taslaklar />;
    case "ayarlar":
      return <Ayarlar sekme={ekran.sekme} />;
    case "gizlilik":
      return <Gizlilik />;
    case "premium":
      return <Premium />;
    default:
      return <AnaSayfa />;
  }
}

function Uygulama({ koyu, temaDegistir }: { koyu: boolean; temaDegistir: () => void }) {
  const { renk, stil } = useTema();
  const [hazir, setHazir] = useState(false);
  const [baglantiHatasi, setBaglantiHatasi] = useState("");
  const [ben, setBen] = useState<Profil | null>(null);
  const [ekranlar, setEkranlar] = useState<Ekran[]>([{ ad: "giris" }]);
  const [menuAcik, setMenuAcik] = useState(false);
  const [okunmamis, setOkunmamis] = useState({ bildirim: 0, mesaj: 0 });
  const [uyari, setUyari] = useState("");
  const [paylasilan, setPaylasilan] = useState<Gunluk | null>(null);
  const [buyukFoto, setBuyukFoto] = useState("");
  const uyariZamani = useRef<ReturnType<typeof setTimeout>>(undefined);

  const ekran = ekranlar[ekranlar.length - 1];

  function git(yeniEkran: Ekran) {
    setEkranlar((eskiler) => [...eskiler, yeniEkran]);
  }

  function geri() {
    setEkranlar((eskiler) => (eskiler.length > 1 ? eskiler.slice(0, -1) : eskiler));
  }

  function anaEkranaGit(yeniEkran: Ekran) {
    const ilk = { ad: ben ? "anasayfa" : "giris" };
    setEkranlar(yeniEkran.ad === ilk.ad ? [ilk] : [ilk, yeniEkran]);
  }

  function uyar(mesaj: string) {
    clearTimeout(uyariZamani.current);
    setUyari(mesaj);
    uyariZamani.current = setTimeout(() => setUyari(""), 3500);
  }

  async function sayilariYenile() {
    try {
      const bildirim = await istek("/bildirimler/okunmamis-sayisi");
      const mesaj = await istek("/sohbetler/okunmamis-sayisi");
      setOkunmamis({ bildirim: bildirim.sayi, mesaj: mesaj.sayi });
    } catch {
      setOkunmamis({ bildirim: 0, mesaj: 0 });
    }
  }

  async function beniYenile() {
    const profil: Profil = await istek("/profil");
    setBen(profil);
    return profil;
  }

  function cikis() {
    oturumAyarla("", () => {});
    soketDurdur();
    SecureStore.deleteItemAsync("token");
    setMenuAcik(false);
    setBen(null);
    setEkranlar([{ ad: "giris" }]);
  }

  async function oturumAc(token: string) {
    oturumAyarla(token, cikis);
    await beniYenile();
    setEkranlar([{ ad: "anasayfa" }]);
    soketBaslat(token, sayilariYenile);
    sayilariYenile();
  }

  async function girisYapildi(token: string) {
    await SecureStore.setItemAsync("token", token);
    await oturumAc(token);
  }

  async function basla() {
    setBaglantiHatasi("");
    await saatFarkiniOgren();
    const token = await SecureStore.getItemAsync("token");
    try {
      if (token) await oturumAc(token);
      setHazir(true);
    } catch (hata: any) {
      if (await SecureStore.getItemAsync("token")) setBaglantiHatasi(hata.message);
      else setHazir(true);
    }
  }

  useEffect(() => {
    basla();
  }, []);

  useEffect(() => {
    if (!ben) return;
    const dinleyici = AppState.addEventListener("change", (durum) => {
      if (durum === "active") sayilariYenile();
    });
    return () => dinleyici.remove();
  }, [ben]);

  useEffect(() => {
    return mesajDinle((mesaj) => {
      const { adSoyad, kullaniciAdi } = mesaj.gonderen;
      const sohbetAcik = ekran.ad === "sohbet" && ekran.kullaniciAdi === kullaniciAdi;
      if (mesaj.benden || sohbetAcik) return;
      sayilariYenile();
      if (mesaj.bildirimGoster) uyar(`${adSoyad}: ${mesajOzeti(mesaj.icerik)}`);
    });
  }, [ekran]);

  useEffect(() => {
    const dinleyici = BackHandler.addEventListener("hardwareBackPress", () => {
      if (menuAcik) setMenuAcik(false);
      else if (ekran.ad !== "yaz" && ekranlar.length > 1) geri();
      else return false;
      return true;
    });
    return () => dinleyici.remove();
  }, [ekranlar, menuAcik]);

  if (!hazir) {
    return (
      <SafeAreaView
        style={[stil.sayfa, { alignItems: "center", justifyContent: "center", gap: 24 }]}
      >
        <Logo />
        <Text style={stil.soluk}>{baglantiHatasi || "Yükleniyor..."}</Text>
        {baglantiHatasi !== "" && <Buton yazi="Tekrar dene" onPress={basla} />}
      </SafeAreaView>
    );
  }

  const { ad, kullaniciAdi, gunlukId, gunluk, sekme } = ekran;
  const ekranAnahtari = [ekranlar.length, ad, kullaniciAdi, gunlukId, gunluk?.id, sekme];
  const ustCubukVar = !["giris", "sifre", "yaz"].includes(ekran.ad);

  return (
    <UygulamaBaglami.Provider
      value={{
        ben,
        koyu,
        okunmamis,
        git,
        geri,
        anaEkranaGit,
        uyar,
        girisYapildi,
        cikis,
        beniYenile,
        sayilariYenile,
        temaDegistir,
        paylas: setPaylasilan,
        fotoGoster: setBuyukFoto,
      }}
    >
      <StatusBar style={koyu ? "light" : "dark"} />
      <SafeAreaView style={stil.sayfa}>
        <KeyboardAvoidingView style={stil.sayfa} behavior="padding">
          {ustCubukVar && <UstCubuk menuAc={() => setMenuAcik(true)} />}
          <View style={stil.sayfa}>
            <EkranGoster key={ekranAnahtari.join("-")} ekran={ekran} />
          </View>
          {uyari !== "" && (
            <View
              style={[uygulamaStil.uyari, { backgroundColor: renk.metin }]}
              pointerEvents="none"
            >
              <Text style={{ color: renk.zemin, fontSize: 14 }}>{uyari}</Text>
            </View>
          )}
          {menuAcik && <Menu acikEkran={ekran.ad} kapat={() => setMenuAcik(false)} />}
        </KeyboardAvoidingView>
      </SafeAreaView>

      {paylasilan && <PaylasPenceresi gunluk={paylasilan} kapat={() => setPaylasilan(null)} />}

      {buyukFoto !== "" && (
        <Modal transparent animationType="fade" onRequestClose={() => setBuyukFoto("")}>
          <Pressable
            style={uygulamaStil.foto}
            onPress={() => setBuyukFoto("")}
            accessibilityLabel="Fotoğrafı kapat"
          >
            <Image
              source={{ uri: SUNUCU_ADRESI + buyukFoto }}
              style={{ flex: 1 }}
              resizeMode="contain"
            />
          </Pressable>
        </Modal>
      )}
    </UygulamaBaglami.Provider>
  );
}

export default function App() {
  const [koyu, setKoyu] = useState(false);

  useEffect(() => {
    SecureStore.getItemAsync("tema").then((tema) => setKoyu(tema === "koyu"));
  }, []);

  function temaDegistir() {
    SecureStore.setItemAsync("tema", koyu ? "acik" : "koyu");
    setKoyu(!koyu);
  }

  return (
    <SafeAreaProvider>
      <KoyuTema.Provider value={koyu}>
        <Uygulama koyu={koyu} temaDegistir={temaDegistir} />
      </KoyuTema.Provider>
    </SafeAreaProvider>
  );
}

const uygulamaStil = StyleSheet.create({
  uyari: {
    position: "absolute",
    left: 24,
    right: 24,
    top: 64,
    padding: 16,
    borderRadius: 16,
  },
  foto: { flex: 1, padding: 12, backgroundColor: "rgba(0, 0, 0, 0.92)" },
});
