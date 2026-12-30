import { ScrollView } from "react-native";
import Buton from "./Buton";

type SekmelerProps = {
  sekmeler: string[][];
  secili: string;
  sec: (sekme: string) => void;
};

export default function Sekmeler({ sekmeler, secili, sec }: SekmelerProps) {
  return (
    <ScrollView
      horizontal
      showsHorizontalScrollIndicator={false}
      contentContainerStyle={{ gap: 8 }}
    >
      {sekmeler.map(([ad, yazi]) => (
        <Buton key={ad} yazi={yazi} onPress={() => sec(ad)} bos={ad !== secili} hap />
      ))}
    </ScrollView>
  );
}
