import { Image } from "react-native";

export default function MaviTik({ boyut = 16 }: { boyut?: number }) {
  return (
    <Image
      source={require("../assets/simgeler/mavi_tik.png")}
      style={{ width: boyut, height: boyut }}
    />
  );
}
