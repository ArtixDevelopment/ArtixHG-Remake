package artix.artixhg.inventorys;

import java.util.Arrays;
import java.util.List;
import artix.artixhg.api.MenusAPI;
import artix.artixhg.manager.HotbarManager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class InventoryKit implements Listener {
   private static InventoryKit instance = new InventoryKit();

   public static InventoryKit getInstance() {
      return instance;
   }

   public void kitSelector1(Player p) {
      String title = MenusAPI.getInstance().getTitle("kit_selector_1");
      int size = MenusAPI.getInstance().getSize("kit_selector_1");
      Inventory inv = Bukkit.createInventory(p, size, title);
      ItemStack a = new ItemStack(Material.getMaterial(102));
      ItemMeta am = a.getItemMeta();
      am.setDisplayName(" ");
      a.setItemMeta(am);
      ItemStack b = new ItemStack(Material.getMaterial(351), 1, (short)8);
      ItemMeta bm = b.getItemMeta();
      bm.setDisplayName("§cÚltima página");
      b.setItemMeta(bm);
      ItemStack d = new ItemStack(Material.getMaterial(351), 1, (short)10);
      ItemMeta dm = d.getItemMeta();
      dm.setDisplayName("§aPróxima página");
      d.setItemMeta(dm);
      inv.setItem(0, b);
      inv.setItem(1, a);
      inv.setItem(2, a);
      inv.setItem(3, a);
      inv.setItem(4, a);
      inv.setItem(5, a);
      inv.setItem(6, a);
      inv.setItem(7, a);
      inv.setItem(8, d);
      inv.setItem(9, a);
      inv.setItem(10, a);
      inv.setItem(11, a);
      inv.setItem(12, a);
      inv.setItem(13, a);
      inv.setItem(14, a);
      inv.setItem(15, a);
      inv.setItem(16, a);
      inv.setItem(17, a);
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "achilles", Material.WOOD_SWORD, "§fKit §aAchilles", Arrays.asList("", "§aHabilidade", "§fImune a tudo menos madeira", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "anchor", Material.ANVIL, "§fKit §aAnchor", Arrays.asList("", "§aHabilidade", "§fNão leve knockback", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "antitower", Material.GOLD_HELMET, "§fKit §aAntitower", Arrays.asList("", "§aHabilidade", "§fAnti-stomper", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "archer", Material.BOW, "§fKit §aArcher", Arrays.asList("", "§aHabilidade", "§fSeja um camper poderosissimo", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "blink", Material.NETHER_STAR, "§fKit §aBlink", Arrays.asList("", "§aHabilidade", "§fTeleporte e crie um bloco de folha", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "boxer", Material.STONE_SWORD, "§fKit §aBoxer", Arrays.asList("", "§aHabilidade", "§fTome menos 1 coração e dê mais um coração", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "copycat", Material.NAME_TAG, "§fKit §aCopycat", Arrays.asList("", "§aHabilidade", "§fAo matar jogadores copie o kit dos mesmos", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "cultivator", Material.SEEDS, "§fKit §aCultivator", Arrays.asList("", "§aHabilidade", "§fSeja um agricultor", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "deshfire", Material.REDSTONE_BLOCK, "§fKit §aDeshfire", Arrays.asList("", "§aHabilidade", "§fDomine o fogo e seja rapido", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "demoman", Material.GRAVEL, "§fKit §aDemoman", Arrays.asList("", "§aHabilidade", "§fPlaca de pressão mais gravel é igual à explosão", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "endermage", Material.PORTAL, "§fKit §aEndermage", Arrays.asList("", "§aHabilidade", "§fPuxe os players", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "fireman", Material.LAVA_BUCKET, "§fKit §aFireman", Arrays.asList("", "§aHabilidade", "§fSeja imune a lava e fogo", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "fisherman", Material.FISHING_ROD, "§fKit §aFisherman", Arrays.asList("", "§aHabilidade", "§fPuxe seus inimigos com a vara", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "flash", Material.REDSTONE_TORCH_ON, "§fKit §aFlash", Arrays.asList("", "§aHabilidade", "§fSeja muito rapido", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "forger", Material.COAL, "§fKit §aForger", Arrays.asList("", "§aHabilidade", "§fAsse ferros com um click", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "gladiator", Material.IRON_FENCE, "§fKit §aGladiator", Arrays.asList("", "§aHabilidade", "§fChame um jogador por x1", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "grappler", Material.LEASH, "§fKit §aGrappler", Arrays.asList("", "§aHabilidade", "§fUse seu laço para ir ate lugares", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "grandpa", Material.STICK, "§fKit §aGrandpa", Arrays.asList("", "§aHabilidade", "§fUse seu laço para ir ate lugares", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "launcher", Material.SPONGE, "§fKit §aLauncher", Arrays.asList("", "§aHabilidade", "§fTenha uma esponja voadora", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "lumberjack", Material.WOOD, "§fKit §aLumberjack", Arrays.asList("", "§aHabilidade", "§fQuebre madeira rapido", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "madman", Material.FERMENTED_SPIDER_EYE, "§fKit §aMadman", Arrays.asList("", "§aHabilidade", "§fDeixe os players fracos", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "magma", Material.FIRE, "§fKit §aMagma", Arrays.asList("", "§aHabilidade", "§fAo tomar um hit tenha chance de deixa-lo queimando", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "miner", Material.STONE_PICKAXE, "§fKit §aMiner", Arrays.asList("", "§aHabilidade", "§fMinere mais rápido que o normal", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "monk", Material.BLAZE_ROD, "§fKit §aMonk", Arrays.asList("", "§aHabilidade", "§fEmbaralhe o inventario do player", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "ninja", Material.EMERALD, "§fKit §aNinja", Arrays.asList("", "§aHabilidade", "§fUma dadiva dos ninjas!", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "reaper", Material.WOOD_HOE, "§fKit §aReaper", Arrays.asList("", "§aHabilidade", "§fDeixei os players em decomposição", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "stomper", Material.IRON_BOOTS, "§fKit §aStomper", Arrays.asList("", "§aHabilidade", "§fEsmague seus inimigos", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "phantom", Material.FEATHER, "§fKit §aPhantom", Arrays.asList("", "§aHabilidade", "§fVoe como um pássaro", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "poseidon", Material.WATER_BUCKET, "§fKit §aPoseidon", Arrays.asList("", "§aHabilidade", "§fGanhe força e speed na água", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "scout", Material.getMaterial(373), "§fKit §aScout", Arrays.asList("", "§aHabilidade", "§fTenha 3 poções de velocidade", ""), 8194, 2)});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "sonic", Material.LAPIS_BLOCK, "§fKit §aSonic", Arrays.asList("", "§aHabilidade", "§fVire o sonic e seja rapido", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "snail", Material.FERMENTED_SPIDER_EYE, "§fKit §aSnail", Arrays.asList("", "§aHabilidade", "§fDeixe os players lentos", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "specialist", Material.WRITTEN_BOOK, "§fKit §aSpecialist", Arrays.asList("", "§aHabilidade", "§fEncante seus itens", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "surprise", Material.CAKE, "§fKit §aSurprise", Arrays.asList("", "§aHabilidade", "§cMANUTENÇÃO", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "tank", Material.TNT, "§fKit §aTank", Arrays.asList("", "§aHabilidade", "§fNao leve dano de explosão", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "thor", Material.WOOD_AXE, "§fKit §aThor", Arrays.asList("", "§aHabilidade", "§fSolte raios com o machado", ""))});
      ItemStack[] var12;
      int var11 = (var12 = inv.getContents()).length;

      for(int var10 = 0; var10 < var11; ++var10) {
         ItemStack items = var12[var10];
         if (items == null) {
            inv.setItem(inv.firstEmpty(), a);
         }
      }

      p.openInventory(inv);
   }

   public void kitSelector1p2(Player p) {
      String title = MenusAPI.getInstance().getTitle("kit_selector_2");
      int size = MenusAPI.getInstance().getSize("kit_selector_2");
      Inventory inv = Bukkit.createInventory(p, size, title);
      ItemStack a = new ItemStack(Material.getMaterial(102));
      ItemMeta am = a.getItemMeta();
      am.setDisplayName(" ");
      a.setItemMeta(am);
      ItemStack b = new ItemStack(Material.getMaterial(351), 1, (short)8);
      ItemMeta bm = b.getItemMeta();
      bm.setDisplayName("§cÚltima página");
      b.setItemMeta(bm);
      ItemStack d = new ItemStack(Material.getMaterial(351), 1, (short)10);
      ItemMeta dm = d.getItemMeta();
      dm.setDisplayName("§aPróxima página");
      d.setItemMeta(dm);
      inv.setItem(0, b);
      inv.setItem(1, a);
      inv.setItem(2, a);
      inv.setItem(3, a);
      inv.setItem(4, a);
      inv.setItem(5, a);
      inv.setItem(6, a);
      inv.setItem(7, a);
      inv.setItem(8, d);
      inv.setItem(9, a);
      inv.setItem(10, a);
      inv.setItem(11, a);
      inv.setItem(12, a);
      inv.setItem(13, a);
      inv.setItem(14, a);
      inv.setItem(15, a);
      inv.setItem(16, a);
      inv.setItem(17, a);
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "timelord", Material.WATCH, "§fKit §aTimelord", Arrays.asList("", "§aHabilidade", "§fCongele os players ao redor", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "hulk", Material.SADDLE, "§fKit §aHulk", Arrays.asList("", "§aHabilidade", "§fPegue players no colo", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "jackhammer", Material.STONE_AXE, "§fKit §aJackhammer", Arrays.asList("", "§aHabilidade", "§cMANUTENÇÃO", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "kangaroo", Material.FIREWORK, "§fKit §aKangaroo", Arrays.asList("", "§aHabilidade", "§fTransforme-se em um canguru", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "urgal", Material.getMaterial(373), "§fKit §aUrgal", Arrays.asList("", "§aHabilidade", "§fTenha 3 poções de força", ""), 8201, 3)});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "vacuum", Material.EYE_OF_ENDER, "§fKit §aVacuum", Arrays.asList("", "§aHabilidade", "§fPuxe os players até você", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "viking", Material.IRON_AXE, "§fKit §aViking", Arrays.asList("", "§aHabilidade", "§fCausa mais dano com machados", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "viper", Material.SPIDER_EYE, "§fKit §aViper", Arrays.asList("", "§aHabilidade", "§fDeixe os players com veneno", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "worm", Material.DIRT, "§fKit §aWorm", Arrays.asList("", "§aHabilidade", "§fComa terra", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "ajnin", Material.NAME_TAG, "§fKit §aAjnin", Arrays.asList("", "§aHabilidade", "§fAperte shift e puxe jogadores", ""))});
      inv.addItem(new ItemStack[]{this.item(p, Permission.getInstance().KIT + "weakhand", Material.getMaterial(373), "§fKit §aWeakhand", Arrays.asList("", "§aHabilidade", "§fDe fraqueza e tontura nos jogadores", ""), 8200, 1)});
      ItemStack[] var12;
      int var11 = (var12 = inv.getContents()).length;

      for(int var10 = 0; var10 < var11; ++var10) {
         ItemStack items = var12[var10];
         if (items == null) {
            inv.setItem(inv.firstEmpty(), a);
         }
      }

      p.openInventory(inv);
   }

   public ItemStack item(Player p, String permissao, Material m, String display, List<String> lore) {
      ItemStack item = new ItemStack(m);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName(display);
      meta.setLore(lore);
      item.setItemMeta(meta);
      if (p.hasPermission(permissao)) {
         return item;
      } else {
         return permissao == "" ? item : new ItemStack(Material.AIR);
      }
   }

   public ItemStack item(Player p, String permissao, Material m, String display, List<String> lore, int id, int amount) {
      ItemStack item = new ItemStack(m, amount, (byte)id);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName(display);
      meta.setLore(lore);
      item.setItemMeta(meta);
      if (p.hasPermission(permissao)) {
         return item;
      } else {
         return permissao == "" ? item : new ItemStack(Material.AIR);
      }
   }

   public ItemStack item(Player p, String permissao, Material m, String display, List<String> lore, Enchantment enchant, int level) {
      ItemStack item = new ItemStack(m);
      ItemMeta meta = item.getItemMeta();
      meta.addEnchant(enchant, level, true);
      meta.setDisplayName(display);
      meta.setLore(lore);
      item.setItemMeta(meta);
      if (p.hasPermission(permissao)) {
         return item;
      } else {
         return permissao == "" ? item : new ItemStack(Material.AIR);
      }
   }

   @EventHandler
   protected void onClickInventory(InventoryClickEvent e) {
      if (e.getWhoClicked() instanceof Player) {
         Player p = (Player)e.getWhoClicked();
         ItemStack i = e.getCurrentItem();
         if (i != null && e.getInventory().getTitle().equals(MenusAPI.getInstance().getTitle("kit_selector_1")) && i.getTypeId() != 0) {
            e.setCancelled(true);
            if (!this.handle(p, i, "Achilles") && !this.handle(p, i, "Anchor") && !this.handle(p, i, "Fireman") && !this.handle(p, i, "Fisherman") && !this.handle(p, i, "Flash") && !this.handle(p, i, "Blink") && !this.handle(p, i, "Launcher") && !this.handle(p, i, "Grappler") && !this.handle(p, i, "Lumberjack") && !this.handle(p, i, "Endermage") && !this.handle(p, i, "Madman") && !this.handle(p, i, "Ninja") && !this.handle(p, i, "Phantom") && !this.handle(p, i, "Stomper") && !this.handle(p, i, "Deshfire") && !this.handle(p, i, "Sonic") && !this.handle(p, i, "Gladiator") && !this.handle(p, i, "Specialist") && !this.handle(p, i, "Snail") && !this.handle(p, i, "Poseidon") && !this.handle(p, i, "Tank") && !this.handle(p, i, "Thor") && !this.handle(p, i, "Hulk") && !this.handle(p, i, "Monk") && !this.handle(p, i, "Antitower") && !this.handle(p, i, "Boxer") && !this.handle(p, i, "Archer") && !this.handle(p, i, "Miner") && !this.handle(p, i, "Magma") && !this.handle(p, i, "Copycat") && !this.handle(p, i, "Forger") && !this.handle(p, i, "Cultivator") && !this.handle(p, i, "Reaper") && !this.handle(p, i, "Demoman") && !this.handle(p, i, "Scout") && !this.handle(p, i, "Grandpa")) {
               this.handle(p, i, "Surprise");
            }

            if (e.getCurrentItem().getItemMeta().getDisplayName().equalsIgnoreCase("§aPróxima página")) {
               e.setCancelled(true);
               this.kitSelector1p2(p);
            }
         }

         if (i != null && e.getInventory().getTitle().equals(MenusAPI.getInstance().getTitle("kit_selector_2")) && i.getTypeId() != 0) {
            e.setCancelled(true);
            if (!this.handle(p, i, "Timelord") && !this.handle(p, i, "Hulk") && !this.handle(p, i, "Jackhammer") && !this.handle(p, i, "Kangaroo") && !this.handle(p, i, "Urgal") && !this.handle(p, i, "Vacuum") && !this.handle(p, i, "Viking") && !this.handle(p, i, "Viper") && !this.handle(p, i, "Worm") && !this.handle(p, i, "Weakhand")) {
               this.handle(p, i, "Ajnin");
            }

            if (e.getCurrentItem().getItemMeta().getDisplayName().equalsIgnoreCase("§cÚltima página")) {
               e.setCancelled(true);
               this.kitSelector1(p);
            }
         }

      }
   }

   private boolean handle(Player player, ItemStack item, String kit) {
      if (item.hasItemMeta() && item.getItemMeta().getDisplayName().equalsIgnoreCase("§fKit §a" + kit)) {
         player.performCommand("kit " + kit);
         player.closeInventory();
         return true;
      } else {
         return false;
      }
   }

   @EventHandler
   protected void onPlayerInteract(PlayerInteractEvent e) {
      Player p = e.getPlayer();
      ItemStack item = p.getItemInHand();
      if (Main.state == StateEnum.STARTING) {
         e.setCancelled(true);
         if (!item.hasItemMeta() || item == null || e.getAction() == Action.PHYSICAL) {
            return;
         }

         String displayName = item.getItemMeta().getDisplayName();
         String kit1Display = HotbarManager.getInstance().getDisplayNameForAction(StateEnum.STARTING, "open_kit1");
         if (kit1Display != null && displayName.equals(kit1Display)) {
            this.kitSelector1(p);
            return;
         }
      }

   }
}
