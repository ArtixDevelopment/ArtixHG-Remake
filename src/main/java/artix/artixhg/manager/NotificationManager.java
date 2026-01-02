package artix.artixhg.manager;

import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

public class NotificationManager {
    private static NotificationManager instance = new NotificationManager();
    private Map<UUID, Queue<Notification>> playerNotifications = new HashMap<>();
    private Map<UUID, Long> lastNotificationTime = new HashMap<>();
    
    public static NotificationManager getInstance() {
        return instance;
    }
    
    public static class Notification {
        private String title;
        private String message;
        private NotificationType type;
        private long duration;
        private String sound;
        private float volume;
        private float pitch;
        
        public Notification(String title, String message, NotificationType type, 
                          long duration, String sound, float volume, float pitch) {
            this.title = title;
            this.message = message;
            this.type = type;
            this.duration = duration;
            this.sound = sound;
            this.volume = volume;
            this.pitch = pitch;
        }
        
        public String getTitle() { return title; }
        public String getMessage() { return message; }
        public NotificationType getType() { return type; }
        public long getDuration() { return duration; }
        public String getSound() { return sound; }
        public float getVolume() { return volume; }
        public float getPitch() { return pitch; }
    }
    
    public enum NotificationType {
        INFO,
        SUCCESS,
        WARNING,
        ERROR,
        ACHIEVEMENT,
        REWARD,
        EVENT
    }
    
    public void sendNotification(Player player, Notification notification) {
        UUID uuid = player.getUniqueId();
        if (!playerNotifications.containsKey(uuid)) {
            playerNotifications.put(uuid, new LinkedList<>());
        }
        
        playerNotifications.get(uuid).offer(notification);
        processNotifications(player);
    }
    
    public void sendNotification(Player player, String title, String message, NotificationType type) {
        FileConfiguration config = Main.getPlugin().getConfig();
        long duration = config.getLong("notifications.default-duration", 3000);
        String sound = config.getString("notifications.default-sound", "NOTE_PLING");
        float volume = (float) config.getDouble("notifications.default-volume", 1.0);
        float pitch = (float) config.getDouble("notifications.default-pitch", 1.0);
        
        Notification notification = new Notification(title, message, type, duration, sound, volume, pitch);
        sendNotification(player, notification);
    }
    
    private void processNotifications(Player player) {
        UUID uuid = player.getUniqueId();
        Queue<Notification> queue = playerNotifications.get(uuid);
        if (queue == null || queue.isEmpty()) {
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        Long lastTime = lastNotificationTime.get(uuid);
        
        if (lastTime != null && currentTime - lastTime < 500) {
            return; // Rate limit
        }
        
        Notification notification = queue.poll();
        if (notification == null) {
            return;
        }
        
        displayNotification(player, notification);
        lastNotificationTime.put(uuid, currentTime);
        
        // Schedule next notification
        if (!queue.isEmpty()) {
            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
                processNotifications(player);
            }, notification.getDuration() / 50);
        }
    }
    
    private void displayNotification(Player player, Notification notification) {
        // Send title and subtitle
        String title = ChatColor.translateAlternateColorCodes('&', notification.getTitle());
        String message = ChatColor.translateAlternateColorCodes('&', notification.getMessage());
        
        // Use reflection or packets to send title
        try {
            Object titlePacket = createTitlePacket(title, message, notification.getDuration());
            sendPacket(player, titlePacket);
        } catch (Exception e) {
            // Fallback to chat
            player.sendMessage(title);
            player.sendMessage(message);
        }
        
        // Play sound
        if (notification.getSound() != null && !notification.getSound().isEmpty()) {
            try {
                org.bukkit.Sound sound = org.bukkit.Sound.valueOf(notification.getSound());
                player.playSound(player.getLocation(), sound, notification.getVolume(), notification.getPitch());
            } catch (Exception e) {
                // Invalid sound
            }
        }
        
        // Send action bar
        sendActionBar(player, message);
    }
    
    private void sendActionBar(Player player, String message) {
        // Use reflection or packets to send action bar
        try {
            Object actionBarPacket = createActionBarPacket(message);
            sendPacket(player, actionBarPacket);
        } catch (Exception e) {
            // Fallback - action bar not available
        }
    }
    
    private Object createTitlePacket(String title, String subtitle, long duration) throws Exception {
        // Reflection code for 1.8.8
        Class<?> packetClass = Class.forName("net.minecraft.server.v1_8_R3.PacketPlayOutTitle");
        Class<?> titleActionClass = Class.forName("net.minecraft.server.v1_8_R3.PacketPlayOutTitle$EnumTitleAction");
        Class<?> chatComponentClass = Class.forName("net.minecraft.server.v1_8_R3.IChatBaseComponent");
        Class<?> chatSerializerClass = Class.forName("net.minecraft.server.v1_8_R3.IChatBaseComponent$ChatSerializer");
        
        Object titleComponent = chatSerializerClass.getMethod("a", String.class)
            .invoke(null, "{\"text\":\"" + title + "\"}");
        Object subtitleComponent = chatSerializerClass.getMethod("a", String.class)
            .invoke(null, "{\"text\":\"" + subtitle + "\"}");
        
        Object titlePacket = packetClass.getConstructor(titleActionClass, chatComponentClass, int.class, int.class, int.class)
            .newInstance(titleActionClass.getEnumConstants()[0], titleComponent, 0, (int)(duration / 50), 0);
        
        return titlePacket;
    }
    
    private Object createActionBarPacket(String message) throws Exception {
        // Reflection code for action bar
        Class<?> packetClass = Class.forName("net.minecraft.server.v1_8_R3.PacketPlayOutChat");
        Class<?> chatComponentClass = Class.forName("net.minecraft.server.v1_8_R3.IChatBaseComponent");
        Class<?> chatSerializerClass = Class.forName("net.minecraft.server.v1_8_R3.IChatBaseComponent$ChatSerializer");
        
        Object chatComponent = chatSerializerClass.getMethod("a", String.class)
            .invoke(null, "{\"text\":\"" + message + "\"}");
        
        Object packet = packetClass.getConstructor(chatComponentClass, byte.class)
            .newInstance(chatComponent, (byte) 2);
        
        return packet;
    }
    
    private void sendPacket(Player player, Object packet) throws Exception {
        Object handle = player.getClass().getMethod("getHandle").invoke(player);
        Object connection = handle.getClass().getField("playerConnection").get(handle);
        connection.getClass().getMethod("sendPacket", 
            Class.forName("net.minecraft.server.v1_8_R3.Packet")).invoke(connection, packet);
    }
    
    public void broadcastNotification(String title, String message, NotificationType type) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            sendNotification(player, title, message, type);
        }
    }
}

