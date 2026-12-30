import { useEffect, useState } from "react";
import { FlatList, Modal, Pressable, Text } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { istek, Meslek } from "../api";
import { useUygulama } from "../baglam";
import { useTema } from "../tema";
import Girdi from "./Girdi";
import Simge from "./Simge";

type MeslekSeciciProps = {
  secili: Meslek | null;
  sec: (meslek: Meslek | null) => void;
  bosYazi: string;
  hepsiVar?: boolean;
};

export default function MeslekSecici({ secili, sec, bosYazi, hepsiVar }: MeslekSeciciProps) {
  const { uyar } = useUygulama();
  const { stil } = useTema();
  const [acik, setAcik] = useState(false);
  const [aranan, setAranan] = useState("");
  const [meslekler, setMeslekler] = useState<Meslek[]>([]);

  async function meslekleriGetir() {
    try {
      setMeslekler(await istek("/meslekler"));
    } catch (hata: any) {
      uyar(hata.message);
    }
  }

  useEffect(() => {
    if (acik) meslekleriGetir();
  }, [acik]);

  function secVeKapat(meslek: Meslek | null) {
    sec(meslek);
    setAranan("");
    setAcik(false);
  }

  const kucuk = (metin: string) => metin.toLocaleLowerCase("tr-TR");
  const bulunanlar = meslekler.filter((m) => kucuk(m.ad).includes(kucuk(aranan.trim())));

  return (
    <>
      <Pressable style={[stil.girdi, stil.arali]} onPress={() => setAcik(true)}>
        <Text style={secili ? stil.metin : stil.soluk}>{secili?.ad ?? bosYazi}</Text>
        <Simge ad="expand_more" />
      </Pressable>

      <Modal visible={acik} animationType="slide" onRequestClose={() => setAcik(false)}>
        <SafeAreaView style={[stil.sayfa, { padding: 24, gap: 16 }]}>
          <Pressable style={stil.arali} onPress={() => setAcik(false)} accessibilityLabel="Kapat">
            <Text style={stil.baslik}>Meslek Seç</Text>
            <Simge ad="close" />
          </Pressable>
          <Girdi
            placeholder="Meslek ara (örn. Mimar, Doktor, Öğretmen)..."
            value={aranan}
            onChangeText={setAranan}
          />
          <FlatList
            data={bulunanlar}
            keyExtractor={(m) => String(m.id)}
            keyboardShouldPersistTaps="handled"
            ListHeaderComponent={
              hepsiVar ? (
                <Pressable style={{ paddingVertical: 12 }} onPress={() => secVeKapat(null)}>
                  <Text style={secili ? stil.metin : stil.baglanti}>Tüm Meslekler</Text>
                </Pressable>
              ) : undefined
            }
            ListEmptyComponent={<Text style={stil.soluk}>Bu aramayla eşleşen meslek yok.</Text>}
            renderItem={({ item }) => (
              <Pressable style={{ paddingVertical: 12 }} onPress={() => secVeKapat(item)}>
                <Text style={item.id === secili?.id ? stil.baglanti : stil.metin}>{item.ad}</Text>
              </Pressable>
            )}
          />
        </SafeAreaView>
      </Modal>
    </>
  );
}
