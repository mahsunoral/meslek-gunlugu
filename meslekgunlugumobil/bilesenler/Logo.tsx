import { Image, Text, View } from "react-native";
import { useTema } from "../tema";

export default function Logo() {
  const { stil } = useTema();

  return (
    <View style={stil.satir}>
      <Image source={require("../assets/logo.png")} style={{ width: 44, height: 44 }} />
      <Text style={stil.logoYazi}>Günlük</Text>
    </View>
  );
}
