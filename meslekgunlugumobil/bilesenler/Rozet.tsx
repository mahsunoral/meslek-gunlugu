import { Text, View } from "react-native";
import { useTema } from "../tema";

export default function Rozet({ sayi }: { sayi: number }) {
  const { renk } = useTema();

  if (sayi === 0) return null;

  return (
    <View
      style={{
        minWidth: 22,
        paddingHorizontal: 6,
        paddingVertical: 2,
        borderRadius: 11,
        alignItems: "center",
        backgroundColor: renk.ikinci,
      }}
    >
      <Text style={{ color: "#FFFFFF", fontSize: 12, fontWeight: "600" }}>
        {sayi > 99 ? "99+" : sayi}
      </Text>
    </View>
  );
}
