package artix.artixhg.security;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class SecurityManager {
    private static SecurityManager instance = new SecurityManager();
    private boolean securityEnabled = true;
    private List<String> suspiciousPlugins = new ArrayList<>();
    
    private SecurityManager() {
        suspiciousPlugins.add("Decompiler");
        suspiciousPlugins.add("JD-GUI");
        suspiciousPlugins.add("BytecodeViewer");
        suspiciousPlugins.add("Recaf");
        suspiciousPlugins.add("JAD");
        suspiciousPlugins.add("JADX");
        suspiciousPlugins.add("Fernflower");
        suspiciousPlugins.add("CFR");
        suspiciousPlugins.add("Procyon");
    }
    
    public static SecurityManager getInstance() {
        return instance;
    }
    
    public boolean performSecurityChecks() {
        if (!securityEnabled) {
            return true;
        }
        
        try {
            Main.getPlugin().getLogger().info(" [INFO] Verificando integridade do JAR...");
            if (!checkJarIntegrity()) {
                Main.getPlugin().getLogger().severe("Security check failed: JAR integrity violation");
                return false;
            }
            Main.getPlugin().getLogger().info(" [OK] Integridade do JAR verificada");
            
            Main.getPlugin().getLogger().info(" [INFO] Verificando modificacoes de classe...");
            if (!checkClassModification()) {
                Main.getPlugin().getLogger().severe("Security check failed: Class modification detected");
                return false;
            }
            Main.getPlugin().getLogger().info(" [OK] Classes verificadas");
            
            Main.getPlugin().getLogger().info(" [INFO] Verificando plugins suspeitos...");
            if (!checkSuspiciousPlugins()) {
                Main.getPlugin().getLogger().severe("Security check failed: Suspicious plugins detected");
                return false;
            }
            Main.getPlugin().getLogger().info(" [OK] Nenhum plugin suspeito detectado");
            
            Main.getPlugin().getLogger().info(" [INFO] Verificando ambiente de debug...");
            if (!checkDebugging()) {
                Main.getPlugin().getLogger().warning("Security check warning: Debugging detected (permitido em desenvolvimento)");
            }
            Main.getPlugin().getLogger().info(" [OK] Ambiente verificado");
            
            Main.getPlugin().getLogger().info(" [INFO] Verificando reflexao...");
            if (!checkReflection()) {
                Main.getPlugin().getLogger().warning("Security check warning: Reflection detected (permitido em desenvolvimento)");
            }
            Main.getPlugin().getLogger().info(" [OK] Reflexao verificada");
            
            Main.getPlugin().getLogger().info(" [INFO] Verificando ambiente do servidor...");
            if (!checkEnvironment()) {
                Main.getPlugin().getLogger().severe("Security check failed: Environment check failed");
                return false;
            }
            Main.getPlugin().getLogger().info(" [OK] Ambiente do servidor verificado");
            
            return true;
        } catch (Exception e) {
            Main.getPlugin().getLogger().severe("Security check error: " + e.getMessage());
            Main.getPlugin().getLogger().log(java.util.logging.Level.SEVERE, "Security check exception", e);
            return true;
        }
    }
    
    private boolean checkJarIntegrity() {
        try {
            java.net.URL url = Main.class.getProtectionDomain().getCodeSource().getLocation();
            File pluginFile = new File(url.toURI());
            if (pluginFile == null || !pluginFile.exists()) {
                Main.getPlugin().getLogger().warning("Could not verify JAR file: file not found");
                return true;
            }
            
            if (pluginFile.length() < 1000) {
                Main.getPlugin().getLogger().warning("JAR file seems too small, possible corruption");
                return false;
            }
            
            try (JarFile jar = new JarFile(pluginFile)) {
                JarEntry mainClass = jar.getJarEntry("artix/artixhg/principal/Main.class");
                if (mainClass == null) {
                    Main.getPlugin().getLogger().warning("Main class not found in JAR");
                    return false;
                }
                
                if (mainClass.getSize() < 100) {
                    Main.getPlugin().getLogger().warning("Main class seems corrupted");
                    return false;
                }
                
                InputStream is = jar.getInputStream(mainClass);
                byte[] header = new byte[4];
                int bytesRead = is.read(header);
                is.close();
                
                if (bytesRead != 4) {
                    return false;
                }
                
                int magic = ((header[0] & 0xFF) << 24) | 
                           ((header[1] & 0xFF) << 16) | 
                           ((header[2] & 0xFF) << 8) | 
                           (header[3] & 0xFF);
                
                if (magic != 0xCAFEBABE) {
                    Main.getPlugin().getLogger().warning("Invalid class file magic number");
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("JAR integrity check error: " + e.getMessage());
            return true;
        }
    }
    
    private boolean checkClassModification() {
        try {
            Class<?> mainClass = Main.class;
            String className = mainClass.getName().replace('.', '/') + ".class";
            
            URL classUrl = mainClass.getResource("/" + className);
            if (classUrl == null) {
                Main.getPlugin().getLogger().warning("Could not locate Main class resource");
                return true;
            }
            
            try (InputStream is = classUrl.openStream()) {
                byte[] header = new byte[4];
                int bytesRead = is.read(header);
                
                if (bytesRead != 4) {
                    return false;
                }
                
                int magic = ((header[0] & 0xFF) << 24) | 
                           ((header[1] & 0xFF) << 16) | 
                           ((header[2] & 0xFF) << 8) | 
                           (header[3] & 0xFF);
                
                return magic == 0xCAFEBABE;
            }
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Class modification check error: " + e.getMessage());
            return true;
        }
    }
    
    private boolean checkSuspiciousPlugins() {
        try {
            Plugin[] plugins = Bukkit.getPluginManager().getPlugins();
            for (Plugin plugin : plugins) {
                String name = plugin.getName().toLowerCase();
                for (String suspicious : suspiciousPlugins) {
                    if (name.contains(suspicious.toLowerCase())) {
                        Main.getPlugin().getLogger().warning("Suspicious plugin detected: " + plugin.getName());
                        return false;
                    }
                }
            }
            return true;
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Suspicious plugins check error: " + e.getMessage());
            return true;
        }
    }
    
    private boolean checkDebugging() {
        try {
            String javaHome = System.getProperty("java.home");
            if (javaHome == null) {
                Main.getPlugin().getLogger().warning("Java home not found");
                return true;
            }
            
            String javaCmd = System.getProperty("sun.java.command", "");
            if (javaCmd.contains("-agentlib:jdwp") || javaCmd.contains("-Xdebug")) {
                Main.getPlugin().getLogger().info("Debug mode detected (permitido em desenvolvimento)");
                return true;
            }
            
            try {
                Class.forName("com.sun.tools.attach.VirtualMachine");
                Main.getPlugin().getLogger().info("Attach API detected (permitido em desenvolvimento)");
                return true;
            } catch (ClassNotFoundException e) {
            }
            
            return true;
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Debugging check error: " + e.getMessage());
            return true;
        }
    }
    
    private boolean checkReflection() {
        try {
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            for (StackTraceElement element : stack) {
                String className = element.getClassName();
                if (className.contains("javassist") || 
                    className.contains("org.objectweb.asm") ||
                    className.contains("org.spongepowered.asm") ||
                    className.contains("net.minecraftforge") ||
                    className.contains("org.bukkit.craftbukkit")) {
                    String method = element.getMethodName();
                    if (method.contains("defineClass") || 
                        method.contains("loadClass") ||
                        method.contains("transform")) {
                        Main.getPlugin().getLogger().info("Reflection detected from " + className + " (permitido em desenvolvimento)");
                        return true;
                    }
                }
            }
            return true;
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Reflection check error: " + e.getMessage());
            return true;
        }
    }
    
    private boolean checkEnvironment() {
        try {
            String serverVersion = Bukkit.getVersion();
            if (serverVersion == null || serverVersion.isEmpty()) {
                Main.getPlugin().getLogger().warning("Server version not available");
                return true;
            }
            
            String bukkitVersion = Bukkit.getBukkitVersion();
            if (bukkitVersion == null || bukkitVersion.isEmpty()) {
                Main.getPlugin().getLogger().warning("Bukkit version not available");
                return true;
            }
            
            Main.getPlugin().getLogger().info("Server: " + serverVersion + " | Bukkit: " + bukkitVersion);
            return true;
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Environment check error: " + e.getMessage());
            return true;
        }
    }
    
    
    
    public void disableSecurity() {
        this.securityEnabled = false;
    }
    
    public boolean isSecurityEnabled() {
        return securityEnabled;
    }
}

