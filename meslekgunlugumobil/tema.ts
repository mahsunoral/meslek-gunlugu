import { createContext, useContext } from "react";
import { StyleSheet } from "react-native";

const acikRenkler = {
  ana: "#616A57",
  ikinci: "#C06C4C",
  zemin: "#FDFDFC",
  zeminDusuk: "#F6F6F4",
  metin: "#1D1E1B",
  soluk: "#5C5F58",
  cizgi: "#E8E8E4",
  vurgu: "#616A57",
  hata: "#BA1A1A",
};

const koyuRenkler = {
  ...acikRenkler,
  zemin: "#141513",
  zeminDusuk: "#1C1E1B",
  metin: "#F2F0EB",
  soluk: "#A3A69E",
  cizgi: "#2A2D28",
  vurgu: "#A9B59B",
  hata: "#FFB4AB",
};

function temaOlustur(renk: typeof acikRenkler) {
  const stil = StyleSheet.create({
    sayfa: { flex: 1, backgroundColor: renk.zemin },
    icerik: { padding: 24, gap: 16 },
    satir: { flexDirection: "row", alignItems: "center", gap: 12 },
    arali: { flexDirection: "row", alignItems: "center", justifyContent: "space-between", gap: 12 },
    ustBaslik: {
      paddingHorizontal: 24,
      paddingVertical: 14,
      gap: 12,
      borderBottomWidth: 1,
      borderColor: renk.cizgi,
    },
    kart: { padding: 24, gap: 14, borderBottomWidth: 1, borderColor: renk.cizgi },
    kutu: {
      padding: 16,
      gap: 12,
      borderRadius: 16,
      borderWidth: 1,
      borderColor: renk.cizgi,
      backgroundColor: renk.zeminDusuk,
    },
    logoYazi: { fontSize: 24, fontWeight: "500", color: renk.vurgu },
    baslik: { fontSize: 20, fontWeight: "600", color: renk.metin },
    ad: { fontSize: 16, fontWeight: "600", color: renk.metin },
    metin: { fontSize: 15, lineHeight: 24, color: renk.metin },
    kalin: { fontWeight: "700" },
    soluk: { fontSize: 14, lineHeight: 20, color: renk.soluk },
    kucuk: { fontSize: 12, fontWeight: "500", color: renk.vurgu },
    baglanti: { fontSize: 15, fontWeight: "600", color: renk.vurgu },
    hata: { fontSize: 14, color: renk.hata },
    girdi: {
      backgroundColor: renk.zeminDusuk,
      borderWidth: 1,
      borderColor: renk.cizgi,
      borderRadius: 12,
      paddingHorizontal: 16,
      paddingVertical: 14,
      fontSize: 15,
      color: renk.metin,
    },
    foto: { width: "100%", height: 256, borderRadius: 16 },
  });
  return { renk, stil };
}

const temalar = { acik: temaOlustur(acikRenkler), koyu: temaOlustur(koyuRenkler) };

export const KoyuTema = createContext(false);

export function useTema() {
  return useContext(KoyuTema) ? temalar.koyu : temalar.acik;
}
