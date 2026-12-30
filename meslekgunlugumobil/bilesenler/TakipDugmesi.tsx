import { useEffect, useState } from "react";
import { istek } from "../api";
import { useUygulama } from "../baglam";
import Buton from "./Buton";

type TakipDugmesiProps = {
  kullaniciAdi: string;
  takipDurumu: string;
  degisti?: () => void;
};

export default function TakipDugmesi({ kullaniciAdi, takipDurumu, degisti }: TakipDugmesiProps) {
  const { ben, git, uyar } = useUygulama();
  const [durum, setDurum] = useState(takipDurumu);
  const [bekliyor, setBekliyor] = useState(false);

  useEffect(() => {
    setDurum(takipDurumu);
  }, [takipDurumu]);

  async function degistir() {
    if (!ben) {
      git({ ad: "giris" });
      return;
    }
    setBekliyor(true);
    try {
      const yontem = durum === "YOK" ? "POST" : "DELETE";
      const sonuc = await istek(`/kullanicilar/${kullaniciAdi}/takip`, yontem);
      setDurum(sonuc.takipDurumu);
      degisti?.();
    } catch (hata: any) {
      uyar(hata.message);
    }
    setBekliyor(false);
  }

  let yazi = "Takip Et";
  if (durum === "ONAYLANDI") yazi = "Takip Ediliyor";
  if (durum === "BEKLIYOR") yazi = "İstek Gönderildi";

  return <Buton yazi={yazi} onPress={degistir} pasif={bekliyor} bos={durum !== "YOK"} hap />;
}
