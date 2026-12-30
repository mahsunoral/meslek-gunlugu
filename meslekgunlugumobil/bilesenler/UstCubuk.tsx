import { Pressable, View } from "react-native";
import { useUygulama } from "../baglam";
import { useTema } from "../tema";
import Buton from "./Buton";
import Logo from "./Logo";
import Simge from "./Simge";

export default function UstCubuk({ menuAc }: { menuAc: () => void }) {
  const { ben, okunmamis, git } = useUygulama();
  const { renk, stil } = useTema();

  const cubuk = [
    stil.arali,
    { paddingHorizontal: 16, paddingVertical: 6, borderBottomWidth: 1, borderColor: renk.cizgi },
  ];

  if (!ben) {
    return (
      <View style={cubuk}>
        <Logo />
        <Buton yazi="Giriş Yap" onPress={() => git({ ad: "giris" })} hap />
      </View>
    );
  }

  return (
    <View style={cubuk}>
      <Pressable onPress={menuAc} hitSlop={12} accessibilityLabel="Menü">
        <Simge ad="menu" boyut={26} renkKodu={renk.metin} />
        {okunmamis.bildirim + okunmamis.mesaj > 0 && (
          <View
            style={{
              position: "absolute",
              top: 0,
              right: -4,
              width: 10,
              height: 10,
              borderRadius: 5,
              backgroundColor: renk.ikinci,
            }}
          />
        )}
      </Pressable>
      <Logo />
      <View style={{ width: 26 }} />
    </View>
  );
}
