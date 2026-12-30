import { Text, TextInput, TextInputProps, View } from "react-native";
import { useTema } from "../tema";

type GirdiProps = TextInputProps & {
  etiket?: string;
};

export default function Girdi({ etiket, style, ...ozellikler }: GirdiProps) {
  const { renk, stil } = useTema();

  return (
    <View style={[{ gap: 6 }, style]}>
      {etiket && <Text style={stil.soluk}>{etiket}</Text>}
      <TextInput
        style={[stil.girdi, ozellikler.multiline && { minHeight: 96, textAlignVertical: "top" }]}
        placeholderTextColor={renk.soluk}
        {...ozellikler}
      />
    </View>
  );
}
