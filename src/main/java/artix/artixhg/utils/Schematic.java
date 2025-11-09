package artix.artixhg.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import artix.artixhg.jnbt.ByteArrayTag;
import artix.artixhg.jnbt.CompoundTag;
import artix.artixhg.jnbt.DataException;
import artix.artixhg.jnbt.NBTInputStream;
import artix.artixhg.jnbt.ShortTag;
import artix.artixhg.jnbt.Tag;
import artix.artixhg.manager.Manager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

public class Schematic {
   private short[] blocks;
   private byte[] data;
   private short width;
   private short lenght;
   private short height;
   public ArrayList<Block> border = new ArrayList();
   private static Schematic instance = new Schematic();

   public static Schematic getInstance() {
      return instance;
   }

   private Schematic() {
   }

   private Schematic(short[] blocks2, byte[] data, short width, short lenght, short height) {
      this.blocks = blocks2;
      this.data = data;
      this.width = width;
      this.lenght = lenght;
      this.height = height;
   }

   private short[] getBlocks() {
      return this.blocks;
   }

   private byte[] getData() {
      return this.data;
   }

   private short getWidth() {
      return this.width;
   }

   private short getLenght() {
      return this.lenght;
   }

   private short getHeight() {
      return this.height;
   }

   public void removeColiseu() {
      Iterator var2 = Manager.getInstance().coliseu.iterator();

      while(var2.hasNext()) {
         Block blocks = (Block)var2.next();
         blocks.setType(Material.AIR);
         blocks.getDrops().clear();
      }

   }

   public void generateSchematic(World world, Location loc, Schematic schematic, ArrayList<Block> array) {
      short[] blocks = schematic.getBlocks();
      byte[] blockData = schematic.getData();
      short length = schematic.getLenght();
      short width = schematic.getWidth();
      short height = schematic.getHeight();

      for(int x = 0; x < width; ++x) {
         for(int y = 0; y < height; ++y) {
            for(int z = 0; z < length; ++z) {
               int index = y * width * length + z * width + x;
               Block block = (new Location(world, (double)x + loc.getX(), (double)y + loc.getY(), (double)z + loc.getZ())).getBlock();
               array.add(block);
               block.setTypeIdAndData(blocks[index], blockData[index], true);
            }
         }
      }

   }

   public void generateBord(ArrayList<Block> array) {
      int z;
      int x;
      int y;
      Location loc;
      Block b;
      for(z = -500; z <= 500; ++z) {
         if (z == -500 || z == 500) {
            for(x = -500; x <= 500; ++x) {
               for(y = 0; y <= 250; ++y) {
                  loc = new Location(Bukkit.getWorld("world"), (double)z, (double)y, (double)x);
                  if (!loc.getChunk().isLoaded()) {
                     loc.getChunk().load();
                  }

                  b = loc.getBlock();
                  this.border.add(b);
                  if ((new Random()).nextBoolean()) {
                     loc.getBlock().setType(Material.BEDROCK);
                  } else {
                     loc.getBlock().setType(Material.BEDROCK);
                  }
               }
            }
         }
      }

      for(z = -500; z <= 500; ++z) {
         if (z == -500 || z == 500) {
            for(x = -500; x <= 500; ++x) {
               for(y = 0; y <= 250; ++y) {
                  loc = new Location(Bukkit.getWorld("world"), (double)x, (double)y, (double)z);
                  if (!loc.getChunk().isLoaded()) {
                     loc.getChunk().load();
                  }

                  b = loc.getBlock();
                  this.border.add(b);
                  if ((new Random()).nextBoolean()) {
                     loc.getBlock().setType(Material.BEDROCK);
                  } else {
                     loc.getBlock().setType(Material.BEDROCK);
                  }
               }
            }
         }
      }

   }

   public Schematic carregarSchematics(File file) throws IOException, DataException {
      FileInputStream stream = new FileInputStream(file);
      NBTInputStream nbtStream = new NBTInputStream(stream);
      CompoundTag schematicTag = (CompoundTag)nbtStream.readTag();
      nbtStream.close();
      if (!schematicTag.getName().equalsIgnoreCase("Schematic")) {
         throw new IllegalArgumentException("Tag \"Schematic\" does not exist or is not first");
      } else {
         Map schematic;
         if (!(schematic = schematicTag.getValue()).containsKey("Blocks")) {
            throw new IllegalArgumentException("Schematic file is missing a \"Blocks\" tag");
         } else {
            short width = ((ShortTag)this.getChildTag(schematic, "Width", ShortTag.class)).getValue();
            short length = ((ShortTag)this.getChildTag(schematic, "Length", ShortTag.class)).getValue();
            short height = ((ShortTag)this.getChildTag(schematic, "Height", ShortTag.class)).getValue();
            byte[] blockId = ((ByteArrayTag)this.getChildTag(schematic, "Blocks", ByteArrayTag.class)).getValue();
            byte[] blockData = ((ByteArrayTag)this.getChildTag(schematic, "Data", ByteArrayTag.class)).getValue();
            byte[] addId = new byte[0];
            short[] blocks = new short[blockId.length];
            if (schematic.containsKey("AddBlocks")) {
               addId = ((ByteArrayTag)this.getChildTag(schematic, "AddBlocks", ByteArrayTag.class)).getValue();
            }

            for(int index = 0; index < blockId.length; ++index) {
               if (index >> 1 >= addId.length) {
                  blocks[index] = (short)(blockId[index] & 255);
               } else if ((index & 1) == 0) {
                  blocks[index] = (short)(((addId[index >> 1] & 15) << 8) + (blockId[index] & 255));
               } else {
                  blocks[index] = (short)(((addId[index >> 1] & 240) << 4) + (blockId[index] & 255));
               }
            }

            return new Schematic(blocks, blockData, width, length, height);
         }
      }
   }

   private <T extends Tag> Tag getChildTag(Map<String, Tag> items, String key, Class<T> expected) throws DataException {
      if (!items.containsKey(key)) {
         throw new DataException("Schematic file is missing a \"" + key + "\" tag");
      } else {
         Tag tag = (Tag)items.get(key);
         if (!expected.isInstance(tag)) {
            throw new DataException(key + " tag is not of tag type " + expected.getName());
         } else {
            return (Tag)expected.cast(tag);
         }
      }
   }
}
