package artix.artixhg.security;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import artix.artixhg.principal.Main;

public class AntiForceSource {
    private static AntiForceSource instance = new AntiForceSource();
    private List<String> sourceExtractorSignatures = new ArrayList<>();
    private boolean initialized = false;
    
    static {
        instance.initialize();
    }
    
    public static AntiForceSource getInstance() {
        return instance;
    }
    
    private void initialize() {
        if (initialized) {
            return;
        }
        
        sourceExtractorSignatures.add("source");
        sourceExtractorSignatures.add("extract");
        sourceExtractorSignatures.add("dump");
        sourceExtractorSignatures.add("export");
        sourceExtractorSignatures.add("decompile");
        sourceExtractorSignatures.add("reverse");
        sourceExtractorSignatures.add("unpack");
        sourceExtractorSignatures.add("unzip");
        
        initialized = true;
    }
    
    public boolean performSourceProtectionChecks() {
        try {
            if (!checkClassProtection()) {
                return false;
            }
            
            if (!checkResourceProtection()) {
                return false;
            }
            
            if (!checkFileSystemAccess()) {
                return false;
            }
            
            if (!checkNetworkAccess()) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean checkClassProtection() {
        try {
            Class<?> mainClass = Main.class;
            URL classUrl = mainClass.getResource("/" + 
                mainClass.getName().replace('.', '/') + ".class");
            
            if (classUrl == null) {
                return false;
            }
            
            String protocol = classUrl.getProtocol();
            if (!protocol.equals("jar") && !protocol.equals("file")) {
                return false;
            }
            
            try (InputStream is = classUrl.openStream()) {
                byte[] header = new byte[4];
                is.read(header);
                
                int magic = ((header[0] & 0xFF) << 24) | 
                           ((header[1] & 0xFF) << 16) | 
                           ((header[2] & 0xFF) << 8) | 
                           (header[3] & 0xFF);
                
                if (magic != 0xCAFEBABE) {
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean checkResourceProtection() {
        try {
            java.net.URL url = Main.class.getProtectionDomain().getCodeSource().getLocation();
            File pluginFile = new File(url.toURI());
            if (pluginFile == null || !pluginFile.exists()) {
                return true;
            }
            
            try (JarFile jar = new JarFile(pluginFile)) {
                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String name = entry.getName();
                    
                    if (name.endsWith(".java")) {
                        return false;
                    }
                    
                    if (name.contains("src/main/java")) {
                        return false;
                    }
                    
                    for (String signature : sourceExtractorSignatures) {
                        if (name.toLowerCase().contains(signature)) {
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
    
    private boolean checkFileSystemAccess() {
        try {
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            for (StackTraceElement element : stack) {
                String className = element.getClassName();
                String methodName = element.getMethodName();
                
                if (className.startsWith("artix.artixhg")) {
                    if (methodName.equals("getResource") || 
                        methodName.equals("getResourceAsStream")) {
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
    
    private boolean checkNetworkAccess() {
        try {
            java.net.URL url = Main.class.getProtectionDomain().getCodeSource().getLocation();
            File pluginFile = new File(url.toURI());
            if (!pluginFile.exists()) {
                return true;
            }
            
            File parentDir = pluginFile.getParentFile();
            
            if (parentDir != null) {
                File[] files = parentDir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        String name = file.getName().toLowerCase();
                        for (String signature : sourceExtractorSignatures) {
                            if (name.contains(signature) && 
                                (name.endsWith(".jar") || name.endsWith(".zip"))) {
                                return false;
                            }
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
        if (stack.length > 4) {
            return stack[4].getClassName();
        }
        return null;
    }
    
    public boolean verifyJarIntegrity() {
        try {
            java.net.URL url = Main.class.getProtectionDomain().getCodeSource().getLocation();
            File pluginFile = new File(url.toURI());
            if (pluginFile == null || !pluginFile.exists()) {
                return false;
            }
            
            String expectedHash = getExpectedJarHash();
            String currentHash = calculateJarHash(pluginFile);
            
            return expectedHash.equals(currentHash);
        } catch (Exception e) {
            return false;
        }
    }
    
    private String calculateJarHash(File file) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    md.update(buffer, 0, bytesRead);
                }
            }
            
            byte[] hash = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
    
    private String getExpectedJarHash() {
        return "0000000000000000000000000000000000000000000000000000000000000000";
    }
}

