package artix.artixhg.security;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarFile;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class AntiCracker {
    private static AntiCracker instance = new AntiCracker();
    private List<String> crackerSignatures = new ArrayList<>();
    private boolean initialized = false;
    
    static {
        instance.initialize();
    }
    
    public static AntiCracker getInstance() {
        return instance;
    }
    
    private void initialize() {
        if (initialized) {
            return;
        }
        
        crackerSignatures.add("crack");
        crackerSignatures.add("hack");
        crackerSignatures.add("bypass");
        crackerSignatures.add("nolicense");
        crackerSignatures.add("cracked");
        crackerSignatures.add("pirate");
        crackerSignatures.add("nulled");
        crackerSignatures.add("leaked");
        
        initialized = true;
    }
    
    public boolean performCrackerChecks() {
        try {
            if (!checkPluginNames()) {
                return false;
            }
            
            if (!checkClassNames()) {
                return false;
            }
            
            if (!checkJarContents()) {
                return false;
            }
            
            if (!checkReflectionAccess()) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean checkPluginNames() {
        try {
            Plugin[] plugins = Bukkit.getPluginManager().getPlugins();
            for (Plugin plugin : plugins) {
                String name = plugin.getName().toLowerCase();
                for (String signature : crackerSignatures) {
                    if (name.contains(signature)) {
                        return false;
                    }
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean checkClassNames() {
        try {
            ClassLoader cl = this.getClass().getClassLoader();
            if (cl == null) {
                return true;
            }
            
            Enumeration<URL> resources = cl.getResources("");
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                String path = url.getPath().toLowerCase();
                for (String signature : crackerSignatures) {
                    if (path.contains(signature)) {
                        return false;
                    }
                }
            }
            
            return true;
        } catch (Exception e) {
            return true;
        }
    }
    
    private boolean checkJarContents() {
        try {
            java.net.URL url = Main.class.getProtectionDomain().getCodeSource().getLocation();
            File pluginFile = new File(url.toURI());
            if (pluginFile == null || !pluginFile.exists()) {
                return true;
            }
            
            try (JarFile jar = new JarFile(pluginFile)) {
                Enumeration<java.util.jar.JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    java.util.jar.JarEntry entry = entries.nextElement();
                    String name = entry.getName().toLowerCase();
                    for (String signature : crackerSignatures) {
                        if (name.contains(signature)) {
                            return false;
                        }
                    }
                }
            }
            
            return true;
        } catch (Exception e) {
            return true;
        }
    }
    
    private boolean checkReflectionAccess() {
        try {
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            for (StackTraceElement element : stack) {
                String className = element.getClassName();
                String methodName = element.getMethodName();
                
                if (className.contains("artix.artixhg")) {
                    if (methodName.equals("setAccessible") || 
                        methodName.equals("getDeclaredField") ||
                        methodName.equals("getDeclaredMethod")) {
                        String caller = getCallerClassName();
                        if (caller != null && !caller.startsWith("artix.artixhg")) {
                            return false;
                        }
                    }
                }
            }
            
            return true;
        } catch (Exception e) {
            return true;
        }
    }
    
    private String getCallerClassName() {
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        if (stack.length > 3) {
            return stack[3].getClassName();
        }
        return null;
    }
    
    public boolean verifyLicense() {
        try {
            String expectedHash = getLicenseHash();
            String currentHash = calculateLicenseHash();
            
            return expectedHash.equals(currentHash);
        } catch (Exception e) {
            return false;
        }
    }
    
    private String getLicenseHash() {
        return "a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6";
    }
    
    private String calculateLicenseHash() {
        try {
            String data = Main.class.getName() + 
                         Main.class.getPackage().getName() +
                         Main.getPlugin().getDescription().getVersion();
            
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            md.update(data.getBytes());
            byte[] hash = md.digest();
            
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            
            return sb.toString().substring(0, 32);
        } catch (Exception e) {
            return "";
        }
    }
}

