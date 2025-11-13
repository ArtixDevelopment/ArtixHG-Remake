package artix.artixhg.api;

import org.bukkit.entity.Player;
import artix.artixhg.principal.Main;
import com.github.retrooper.packetevents.PacketEvents;

public class PacketAPI {
    private static PacketAPI instance = new PacketAPI();
    private boolean packetEventsAvailable = false;
    
    public static PacketAPI getInstance() {
        return instance;
    }
    
    private PacketAPI() {
        checkPacketEvents();
    }
    
    private void checkPacketEvents() {
        try {
            Class.forName("com.github.retrooper.packetevents.PacketEvents");
            packetEventsAvailable = true;
            Main.getPlugin().getLogger().info(" [OK] PacketEvents detectado! Recursos melhorados habilitados.");
        } catch (ClassNotFoundException e) {
            packetEventsAvailable = false;
            Main.getPlugin().getLogger().info(" [INFO] PacketEvents nao encontrado. Usando implementacao padrao.");
        }
    }
    
    public boolean isPacketEventsAvailable() {
        return packetEventsAvailable;
    }
    
    public void sendActionBar(Player player, String message) {
        if (packetEventsAvailable) {
            sendActionBarPacketEvents(player, message);
        } else {
            sendActionBarLegacy(player, message);
        }
    }
    
    private void sendActionBarPacketEvents(Player player, String message) {
        try {
            Class<?> chatWrapperClass = Class.forName("com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChat");
            Class<?> chatPositionEnum = Class.forName("com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChat$ChatPosition");
            Class<?> messageTransformerClass = Class.forName("com.github.retrooper.packetevents.util.chat.MessageTransformer");
            
            @SuppressWarnings({"unchecked", "rawtypes"})
            Enum actionBarPosition = Enum.valueOf((Class<Enum>) chatPositionEnum, "ACTION_BAR");
            Object transformedMessage = messageTransformerClass.getMethod("transformLegacy", String.class).invoke(null, message);
            
            Object chatBuilder = chatWrapperClass.getMethod("builder").invoke(null);
            Object builder = chatBuilder.getClass().getMethod("message", Object.class).invoke(chatBuilder, transformedMessage);
            builder = builder.getClass().getMethod("position", chatPositionEnum).invoke(builder, actionBarPosition);
            Object packet = builder.getClass().getMethod("build").invoke(builder);
            
            PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
        } catch (Exception e) {
            sendActionBarLegacy(player, message);
        }
    }
    
    private void sendActionBarLegacy(Player player, String message) {
        try {
            org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer craftPlayer = (org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer) player;
            net.minecraft.server.v1_8_R3.IChatBaseComponent chatComponent = net.minecraft.server.v1_8_R3.IChatBaseComponent.ChatSerializer.a("{\"text\":\"" + message.replace("\"", "\\\"") + "\"}");
            net.minecraft.server.v1_8_R3.PacketPlayOutChat packet = new net.minecraft.server.v1_8_R3.PacketPlayOutChat(chatComponent, (byte) 2);
            craftPlayer.getHandle().playerConnection.sendPacket(packet);
        } catch (Exception e) {
            player.sendMessage(message);
        }
    }
    
    public void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        sendTitleLegacy(player, title, subtitle, fadeIn, stay, fadeOut);
    }
    
    private void sendTitleLegacy(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        try {
            org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer craftPlayer = (org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer) player;
            
            if (title != null && !title.isEmpty()) {
                net.minecraft.server.v1_8_R3.IChatBaseComponent titleComponent = net.minecraft.server.v1_8_R3.IChatBaseComponent.ChatSerializer.a("{\"text\":\"" + title.replace("\"", "\\\"") + "\"}");
                net.minecraft.server.v1_8_R3.PacketPlayOutTitle titlePacket = new net.minecraft.server.v1_8_R3.PacketPlayOutTitle(net.minecraft.server.v1_8_R3.PacketPlayOutTitle.EnumTitleAction.TITLE, titleComponent);
                craftPlayer.getHandle().playerConnection.sendPacket(titlePacket);
            }
            
            if (subtitle != null && !subtitle.isEmpty()) {
                net.minecraft.server.v1_8_R3.IChatBaseComponent subtitleComponent = net.minecraft.server.v1_8_R3.IChatBaseComponent.ChatSerializer.a("{\"text\":\"" + subtitle.replace("\"", "\\\"") + "\"}");
                net.minecraft.server.v1_8_R3.PacketPlayOutTitle subtitlePacket = new net.minecraft.server.v1_8_R3.PacketPlayOutTitle(net.minecraft.server.v1_8_R3.PacketPlayOutTitle.EnumTitleAction.SUBTITLE, subtitleComponent);
                craftPlayer.getHandle().playerConnection.sendPacket(subtitlePacket);
            }
            
            net.minecraft.server.v1_8_R3.PacketPlayOutTitle timesPacket = new net.minecraft.server.v1_8_R3.PacketPlayOutTitle(fadeIn, stay, fadeOut);
            craftPlayer.getHandle().playerConnection.sendPacket(timesPacket);
        } catch (Exception e) {
            if (title != null) player.sendMessage(title);
            if (subtitle != null) player.sendMessage(subtitle);
        }
    }
    
    public void sendTabList(Player player, String header, String footer) {
        if (packetEventsAvailable) {
            sendTabListPacketEvents(player, header, footer);
        } else {
            sendTabListLegacy(player, header, footer);
        }
    }
    
    private void sendTabListPacketEvents(Player player, String header, String footer) {
        try {
            Class<?> headerFooterWrapperClass = Class.forName("com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerListHeaderAndFooter");
            Class<?> messageTransformerClass = Class.forName("com.github.retrooper.packetevents.util.chat.MessageTransformer");
            
            Object transformedHeader = messageTransformerClass.getMethod("transformLegacy", String.class).invoke(null, header);
            Object transformedFooter = messageTransformerClass.getMethod("transformLegacy", String.class).invoke(null, footer);
            
            Object builder = headerFooterWrapperClass.getMethod("builder").invoke(null);
            builder = builder.getClass().getMethod("header", Object.class).invoke(builder, transformedHeader);
            builder = builder.getClass().getMethod("footer", Object.class).invoke(builder, transformedFooter);
            Object packet = builder.getClass().getMethod("build").invoke(builder);
            
            PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
        } catch (Exception e) {
            sendTabListLegacy(player, header, footer);
        }
    }
    
    private void sendTabListLegacy(Player player, String header, String footer) {
        try {
            org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer craftPlayer = (org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer) player;
            net.minecraft.server.v1_8_R3.IChatBaseComponent headerComponent = net.minecraft.server.v1_8_R3.IChatBaseComponent.ChatSerializer.a("{\"text\":\"" + header.replace("\"", "\\\"") + "\"}");
            net.minecraft.server.v1_8_R3.IChatBaseComponent footerComponent = net.minecraft.server.v1_8_R3.IChatBaseComponent.ChatSerializer.a("{\"text\":\"" + footer.replace("\"", "\\\"") + "\"}");
            net.minecraft.server.v1_8_R3.PacketPlayOutPlayerListHeaderFooter packet = new net.minecraft.server.v1_8_R3.PacketPlayOutPlayerListHeaderFooter(headerComponent);
            
            java.lang.reflect.Field footerField = packet.getClass().getDeclaredField("b");
            footerField.setAccessible(true);
            footerField.set(packet, footerComponent);
            
            craftPlayer.getHandle().playerConnection.sendPacket(packet);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to send tab list: " + e.getMessage());
        }
    }
}

