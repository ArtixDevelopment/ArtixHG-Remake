package artix.artixhg.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FakeUtils {
   private static FakeUtils c = new FakeUtils();
   private static List<String> Nick = new ArrayList();

   public static FakeUtils getInstance() {
      return c;
   }

   public void ListFakes() {
      Nick.add("FROZENADO");
      Nick.add("DiregoLAG");
      Nick.add("SpopinhoHG");
      Nick.add("Fake333");
      Nick.add("B223");
      Nick.add("b4b1");
      Nick.add("R4QU3R");
      Nick.add("LixOP");
      Nick.add("Zikaum23");
      Nick.add("Chapada");
      Nick.add("Lolo");
      Nick.add("LICVK55");
      Nick.add("Periculoso22");
      Nick.add("PVPZERO");
      Nick.add("HGAMEPLAY2");
      Nick.add("LISTFALE");
      Nick.add("CHA");
      Nick.add("Maconheiro");
      Nick.add("Loka1");
      Nick.add("GAB232");
      Nick.add("NOKEILag");
      Nick.add("RONY100KB");
      Nick.add("IgorKID");
      Nick.add("PedroLOSER");
      Nick.add("1KILU");
      Nick.add("SpopinhoHG");
      Nick.add("cuzinhu");
      Nick.add("dzz");
      Nick.add("kjuti");
      Nick.add("Prxdator");
      Nick.add("ReducerCruzzy");
      Nick.add("YoSoyBalaPerdida");
      Nick.add("zJoshueSenpai_");
      Nick.add("TheWenisher");
      Nick.add("bcby");
      Nick.add("YungDexterr");
      Nick.add("Hykeh");
      Nick.add("xE4gle");
      Nick.add("Resu");
      Nick.add("Unattractivness");
      Nick.add("AuxCord");
      Nick.add("xKenishi");
      Nick.add("TheSmodzo");
      Nick.add("iDelva");
      Nick.add("saltyegirl");
      Nick.add("ShxnJr");
      Nick.add("AbbyKuznetsov");
      Nick.add("Loneliy");
      Nick.add("piranga");
      Nick.add("LostChxild");
      Nick.add("Rober_SemiZeul");
      Nick.add("Hermack");
      Nick.add("Lefters");
      Nick.add("AyeItzColorx");
      Nick.add("576");
      Nick.add("DieHausaufgabe");
      Nick.add("B23042002B");
      Nick.add("krvkodil");
      Nick.add("Yes_Im_feles");
      Nick.add("Patetico_");
      Nick.add("Candy_Canes10");
      Nick.add("Mannerism");
      Nick.add("Rkted");
      Nick.add("Neoncb");
      Nick.add("itsegg");
      Nick.add("Alvada");
      Nick.add("Poxou");
      Nick.add("CactusSon");
      Nick.add("Grim3r");
      Nick.add("iGrow0KB");
      Nick.add("iprotiun");
      Nick.add("SxyVypex");
      Nick.add("Syxtie");
      Nick.add("sp00kyjav");
      Nick.add("1300");
      Nick.add("AbyssusFanBoy");
      Nick.add("OhhDove");
      Nick.add("DustinAndMax");
      Nick.add("TheMrLoL");
      Nick.add("Varnie");
      Nick.add("Uv4");
      Nick.add("ReggieMills");
      Nick.add("_notify");
      Nick.add("BlaaackoutZ");
      Nick.add("ItzButxiPvP");
      Nick.add("nk4");
      Nick.add("Lauravv");
      Nick.add("LempMeepyy");
      Nick.add("GuilyDraw");
      Nick.add("Rixocube");
      Nick.add("Kantucini");
      Nick.add("Azzurrina");
      Nick.add("crowley11");
      Nick.add("Hunkai");
      Nick.add("LaprasGX");
      Nick.add("ShortSoup");
      Nick.add("iR8x");
      Nick.add("Benchn");
      Nick.add("JoshuaRz");
      Nick.add("Pentyqs");
      Nick.add("pnq");
      Nick.add("xNicat_SP");
      Nick.add("Stephey");
      Nick.add("EinKleineLea");
      Nick.add("XxZedlingxX");
      Nick.add("412km");
      Nick.add("spoopydre");
      Nick.add("ClauFtAlan");
      Nick.add("Poexs");
      Nick.add("rg2006");
      Nick.add("FluffieBoo");
      Nick.add("05B");
      Nick.add("Vinsmxke");
      Nick.add("SpookyBeeme");
      Nick.add("ImQyqu");
   }

   public String getRandomNick() {
      return (String)Nick.get((new Random()).nextInt(Nick.size() - 1));
   }
}
