import { Pressable, StyleSheet, Text } from "react-native";
import { useTema } from "../tema";

type ButonProps = {
  yazi: string;
  onPress: () => void;
  pasif?: boolean;
  hap?: boolean;
  bos?: boolean;
};

export default function Buton({ yazi, onPress, pasif, hap, bos }: ButonProps) {
  const { renk } = useTema();

  return (
    <Pressable
      style={[
        butonStil.buton,
        { backgroundColor: renk.ana, borderColor: renk.ana },
        bos && { backgroundColor: renk.zeminDusuk, borderColor: renk.cizgi },
        hap && butonStil.hap,
        pasif && { opacity: 0.5 },
      ]}
      onPress={onPress}
      disabled={pasif}
    >
      <Text style={[butonStil.yazi, { color: bos ? renk.metin : "#FFFFFF" }]}>{yazi}</Text>
    </Pressable>
  );
}

const butonStil = StyleSheet.create({
  buton: { borderRadius: 12, padding: 14, alignItems: "center", borderWidth: 1 },
  hap: { borderRadius: 24, paddingVertical: 9, paddingHorizontal: 18, alignSelf: "flex-start" },
  yazi: { fontSize: 15, fontWeight: "600" },
});
