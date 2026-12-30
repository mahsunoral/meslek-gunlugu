import { Image } from "react-native";
import { useTema } from "../tema";

const simgeler = {
  add_a_photo: require("../assets/simgeler/add_a_photo.png"),
  alternate_email: require("../assets/simgeler/alternate_email.png"),
  arrow_back: require("../assets/simgeler/arrow_back.png"),
  bookmark: require("../assets/simgeler/bookmark.png"),
  bookmark_dolu: require("../assets/simgeler/bookmark_dolu.png"),
  chat_bubble: require("../assets/simgeler/chat_bubble.png"),
  check: require("../assets/simgeler/check.png"),
  chevron_right: require("../assets/simgeler/chevron_right.png"),
  close: require("../assets/simgeler/close.png"),
  dark_mode: require("../assets/simgeler/dark_mode.png"),
  expand_more: require("../assets/simgeler/expand_more.png"),
  image: require("../assets/simgeler/image.png"),
  key: require("../assets/simgeler/key.png"),
  light_mode: require("../assets/simgeler/light_mode.png"),
  lock: require("../assets/simgeler/lock.png"),
  mail: require("../assets/simgeler/mail.png"),
  menu: require("../assets/simgeler/menu.png"),
  more_vert: require("../assets/simgeler/more_vert.png"),
  repeat: require("../assets/simgeler/repeat.png"),
  search: require("../assets/simgeler/search.png"),
  share: require("../assets/simgeler/share.png"),
  takdir: require("../assets/simgeler/takdir.png"),
  takdir_dolu: require("../assets/simgeler/takdir_dolu.png"),
};

export type SimgeAdi = keyof typeof simgeler;

type SimgeProps = {
  ad: SimgeAdi;
  boyut?: number;
  renkKodu?: string;
};

export default function Simge({ ad, boyut = 20, renkKodu }: SimgeProps) {
  const { renk } = useTema();

  return (
    <Image
      source={simgeler[ad]}
      tintColor={renkKodu ?? renk.soluk}
      style={{ width: boyut, height: boyut }}
    />
  );
}
