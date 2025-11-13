package artix.artixhg.security;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class AntiDecompiler {
    private static AntiDecompiler instance = new AntiDecompiler();
    private List<String> decompilerSignatures = new ArrayList<>();
    private boolean initialized = false;
    
    static {
        instance.initialize();
    }
    
    public static AntiDecompiler getInstance() {
        return instance;
    }
    
    private void initialize() {
        if (initialized) {
            return;
        }
        
        decompilerSignatures.add("jd.ide.eclipse");
        decompilerSignatures.add("jd.gui");
        decompilerSignatures.add("org.jd");
        decompilerSignatures.add("com.strobel");
        decompilerSignatures.add("org.benf");
        decompilerSignatures.add("org.javadecompiler");
        decompilerSignatures.add("fernflower");
        decompilerSignatures.add("quiltflower");
        decompilerSignatures.add("cfr");
        decompilerSignatures.add("procyon");
        decompilerSignatures.add("jadx");
        decompilerSignatures.add("recaf");
        
        initialized = true;
    }
    
    public boolean checkDecompiler() {
        try {
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            for (StackTraceElement element : stack) {
                String className = element.getClassName().toLowerCase();
                for (String signature : decompilerSignatures) {
                    if (className.contains(signature.toLowerCase())) {
                        return false;
                    }
                }
            }
            
            ClassLoader cl = this.getClass().getClassLoader();
            if (cl != null) {
                Package[] packages = Package.getPackages();
                for (Package pkg : packages) {
                    String name = pkg.getName().toLowerCase();
                    for (String signature : decompilerSignatures) {
                        if (name.contains(signature.toLowerCase())) {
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
    
    public void obfuscateStrings() {
        try {
            String[] criticalStrings = {
                "Main",
                "Manager",
                "Security",
                "API",
                "Config",
                "Database"
            };
            
            for (String str : criticalStrings) {
                obfuscate(str);
            }
        } catch (Exception e) {
        }
    }
    
    private String obfuscate(String input) {
        char[] chars = input.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            chars[i] = (char) (chars[i] ^ 0x42);
        }
        return new String(chars);
    }
    
    public boolean verifyClassIntegrity(Class<?> clazz) {
        try {
            String className = clazz.getName();
            InputStream is = clazz.getResourceAsStream("/" + className.replace('.', '/') + ".class");
            if (is == null) {
                return false;
            }
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            is.close();
            
            byte[] classBytes = baos.toByteArray();
            
            if (classBytes.length < 100) {
                return false;
            }
            
            int magic = ((classBytes[0] & 0xFF) << 24) | 
                       ((classBytes[1] & 0xFF) << 16) | 
                       ((classBytes[2] & 0xFF) << 8) | 
                       (classBytes[3] & 0xFF);
            
            if (magic != 0xCAFEBABE) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

