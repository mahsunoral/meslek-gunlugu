import { Pressable, ScrollView, StyleSheet, Text, View } from "react-native";
import { Ekran, useUygulama } from "../baglam";
import { useTema } from "../tema";
import Avatar from "./Avatar";
import Buton from "./Buton";
import Logo from "./Logo";
import MaviTik from "./MaviTik";
import Rozet from "./Rozet";
import Simge from "./Simge";

type MenuProps = {
  acikEkran: string;
  kapat: () => void;
};

export default function Menu({ acikEkran, kapat }: MenuProps) {
  const { ben, koyu, okunmamis, anaEkranaGit, temaDegistir } = useUygulama();
  const { renk, stil } = useTema();

  if (!ben) return null;

  const profilim = { ad: "profil", kullaniciAdi: ben.kullaniciAdi };
  const baglantilar = [
    { yazi: "Akış", ekran: { ad: "anasayfa" }, sayi: 0 },
    { yazi: "Keşfet", ekran: { ad: "kesfet" }, sayi: 0 },
    { yazi: "Bildirimler", ekran: { ad: "bildirimler" }, sayi: okunmamis.bildirim },
    { yazi: "Mesajlar", ekran: { ad: "mesajlar" }, sayi: okunmamis.mesaj },
    { yazi: "Profil", ekran: profilim, sayi: 0 },
    { yazi: "Kaydedilenler", ekran: { ad: "kaydedilenler" }, sayi: 0 },
    { yazi: "Taslaklar", ekran: { ad: "taslaklar" }, sayi: 0 },
    { yazi: "Ayarlar", ekran: { ad: "ayarlar" }, sayi: 0 },
  ];

  function sec(ekran: Ekran) {
    kapat();
    anaEkranaGit(ekran);
  }

  return (
    <View style={menuStil.ortu}>
      <View style={[menuStil.panel, { backgroundColor: renk.zemin }]}>
        <ScrollView contentContainerStyle={{ gap: 24, paddingBottom: 24 }}>
          <Logo />
          {baglantilar.map(({ yazi, ekran, sayi }) => (
            <Pressable key={yazi} style={stil.arali} onPress={() => sec(ekran)}>
              <Text
                style={[
                  menuStil.yazi,
                  { color: renk.soluk },
                  acikEkran === ekran.ad && { color: renk.vurgu, fontWeight: "800" },
                ]}
              >
                {yazi}
              </Text>
              <Rozet sayi={sayi} />
            </Pressable>
          ))}
          <Buton yazi="Günlük Yaz" onPress={() => sec({ ad: "yaz" })} />
          {!ben.premium && (
            <Buton yazi="Premium'a Geç" onPress={() => sec({ ad: "premium" })} bos />
          )}
        </ScrollView>
        <View style={stil.arali}>
          <Pressable style={[stil.satir, { flex: 1 }]} onPress={() => sec(profilim)}>
            <Avatar kisi={ben} />
            <View style={{ flex: 1 }}>
              <View style={[stil.satir, { gap: 6 }]}>
                <Text style={[stil.ad, { flexShrink: 1 }]} numberOfLines={1}>
                  {ben.adSoyad}
                </Text>
                {ben.premium && <MaviTik />}
              </View>
              <Text style={stil.kucuk}>{ben.meslek?.ad}</Text>
            </View>
          </Pressable>
          <Pressable onPress={temaDegistir} hitSlop={12} accessibilityLabel="Karanlık mod">
            <Simge ad={koyu ? "light_mode" : "dark_mode"} boyut={24} />
          </Pressable>
        </View>
      </View>
      <Pressable style={{ flex: 1 }} onPress={kapat} accessibilityLabel="Menüyü kapat" />
    </View>
  );
}

const menuStil = StyleSheet.create({
  ortu: {
    ...StyleSheet.absoluteFill,
    flexDirection: "row",
    backgroundColor: "rgba(0, 0, 0, 0.4)",
  },
  panel: { width: 296, padding: 24, gap: 16 },
  yazi: { fontSize: 20, fontWeight: "500" },
});
