package artix.artixhg.utils;

public class Permission {
   private static Permission instance = new Permission();
   public String SETIP = "artixhg.cmd.setip";
   public String ADMIN = "artixhg.cmd.admin";
   public String PRISION = "artixhg.cmd.prision";
   public String PERMISSION = "artixhg.cmd.permission";
   public String CHAT = "artixhg.cmd.chat";
   public String COINS = "artixhg.cmd.coins";
   public String FORCEFEAST = "artixhg.cmd.forcefeast";
   public String GROUPSET = "artixhg.cmd.groupset";
   public String GM = "artixhg.cmd.gm";
   public String REPORT = "artixhg.cmd.reports";
   public String SKIT = "artixhg.cmd.skit";
   public String SC = "artixhg.cmd.sc";
   public String FLY = "artixhg.cmd.fly";
   public String INVSEE = "artixhg.cmd.invsee";
   public String FINALBATTLE = "artixhg.cmd.finalbattle";
   public String MANUTENCAO = "artixhg.cmd.manutencao";
   public String START = "artixhg.cmd.start";
   public String TP = "artixhg.cmd.tp";
   public String TIME = "artixhg.cmd.time";
   public String FORCEKIT = "artixhg.cmd.forcekit";
   public String TOGGLEKIT = "artixhg.cmd.togglekit";
   public String FAKE = "artixhg.cmd.fake";
   public String ARENAS = "artixhg.cmd.createarena";
   public String DANO = "artixhg.cmd.dano";
   public String PVP = "artixhg.cmd.pvp";
   public String GIVEITEMKIT = "artixhg.cmd.giveitemkit";
   public String CLEARDROPS = "artixhg.cmd.cleardrops";
   public String KIT = "artixhg.kit.";
   public String KIT2 = "artixhg.kit2.";
   public String TAG = "beta.tag.";
   public String SPECT = "artixhg.spectate";
   public String RESPAWN = "artixhg.respawn";
   public String ACCOUNT = "artixhg.cmd.account";
   public String BUILD = "artixhg.cmd.build";
   public String PICKUP = "artixhg.cmd.pickup";
   public String KITREADY = "artixhg.cmd.kitready";
   public String EVENT = "artixhg.cmd.event";

   public static Permission getInstance() {
      return instance;
   }
}
