package artix.artixhg.security;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import artix.artixhg.principal.Main;
import org.bukkit.configuration.file.FileConfiguration;

public class LicenseManager {
    private static LicenseManager instance = new LicenseManager();
    private static final String MASTER_KEY = "DEV-DOWLESSHG-ARTIXDEVELOPMENT";
    private Set<String> validKeys = new HashSet<>();
    private boolean licenseValid = false;
    
    private LicenseManager() {
        loadValidKeys();
    }
    
    public static LicenseManager getInstance() {
        return instance;
    }
    
    private void loadValidKeys() {
        validKeys.add(MASTER_KEY);
        validKeys.add("JI281-SHQIANDAS-15470ASG");
        validKeys.add("KJ392-THQJANDBT-26581BTH");
        validKeys.add("LK403-URQKBOECU-37692CUI");
        validKeys.add("ML514-VSRLCPDFV-48703DVJ");
        validKeys.add("NM625-WTSMDQEGW-59814EWK");
        validKeys.add("ON736-XUTNERFHX-60925FXL");
        validKeys.add("PO847-YVUOFSGIY-71036GYM");
        validKeys.add("QP958-ZWVPGTHJZ-82147HZN");
        validKeys.add("RQ069-AXWQHUIKA-93258IAO");
        validKeys.add("SR170-BYXRIVJLB-04369JBP");
        validKeys.add("TS281-CZYSJWKMC-15470KMC");
        validKeys.add("UT392-DAZTKXLND-26581LND");
        validKeys.add("VU403-EBAULYMOE-37692MOE");
        validKeys.add("WV514-FCBVMZNPF-48703NPF");
        validKeys.add("XW625-GDCWNAOQG-59814OQG");
        validKeys.add("YX736-HEDXOBPRH-60925PRH");
        validKeys.add("ZY847-IFEYPCSQI-71036SQI");
        validKeys.add("AZ958-JGFZQDTJR-82147TJR");
        validKeys.add("BA069-KHGAZEUKS-93258UKS");
        validKeys.add("CB170-LIHBAFVLT-04369VLT");
        validKeys.add("DC281-MJICBGWMU-15470WMU");
        validKeys.add("ED392-NKJDCXHNV-26581XNV");
        validKeys.add("FE403-OLKEDYIOW-37692YOW");
        validKeys.add("GF514-PMLFEZJPX-48703ZPX");
        validKeys.add("HG625-QNMGFAKQY-59814AQY");
        validKeys.add("IH736-RONHGBLRZ-60925BRZ");
        validKeys.add("JI847-SPOIHCMSA-71036CSA");
        validKeys.add("KJ958-TQPJIDNTA-82147DTA");
        validKeys.add("LK069-URQKJEOUB-93258EUB");
        validKeys.add("ML170-VSRKLFPVC-04369FVC");
        validKeys.add("NM281-WTSLMGQWD-15470GWD");
        validKeys.add("ON392-XUTMNHREX-26581HRE");
        validKeys.add("PO403-YVUNOISFY-37692ISF");
        validKeys.add("QP514-ZWVOPJTGZ-48703JTG");
        validKeys.add("RQ625-AXWPQKUHA-59814KUH");
        validKeys.add("SR736-BYXRQRLIB-60925RLI");
        validKeys.add("TS847-CZYSRSMJC-71036SMJ");
        validKeys.add("UT958-DAZTSTNKD-82147TNK");
        validKeys.add("VU069-EBAUTUOLE-93258UOL");
        validKeys.add("WV170-FCBVUVPMF-04369VPM");
        validKeys.add("XW281-GDCWVWQNG-15470WQN");
        validKeys.add("YX392-HEDXWXRHO-26581XRH");
        validKeys.add("ZY403-IFEYXYSIP-37692YSI");
        validKeys.add("AZ514-JGFZYZTJQ-48703ZTJ");
        validKeys.add("BA625-KHGAZAUKR-59814AUK");
        validKeys.add("CB736-LIHBABVLS-60925BVL");
        validKeys.add("DC847-MJICBCWMT-71036CWM");
        validKeys.add("ED958-NKJDCXNVU-82147XNV");
        validKeys.add("FE069-OLKEDYIOP-93258YIO");
        validKeys.add("GF170-PMLFEZJPQ-04369ZJP");
    }
    
    public boolean validateLicense(String key) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        
        key = key.trim().toUpperCase();
        
        if (key.equals(MASTER_KEY)) {
            licenseValid = true;
            Main.getPlugin().getLogger().info(" [DEBUG] Master key validada!");
            return true;
        }
        
        if (validKeys.contains(key)) {
            Main.getPlugin().getLogger().info(" [DEBUG] Key encontrada na lista de keys validas!");
            if (validateKeyFormat(key)) {
                Main.getPlugin().getLogger().info(" [DEBUG] Formato da key valido!");
                licenseValid = true;
                return true;
            } else {
                Main.getPlugin().getLogger().warning(" [DEBUG] Formato da key invalido!");
            }
        } else {
            Main.getPlugin().getLogger().warning(" [DEBUG] Key nao encontrada na lista! Total de keys: " + validKeys.size());
        }
        
        return false;
    }
    
    public boolean checkLicense() {
        try {
            Main.getPlugin().reloadConfig();
            FileConfiguration config = Main.getPlugin().getConfig();
            
            String key = null;
            if (config.contains("license") && config.isString("license")) {
                key = config.getString("license", "");
            } else if (config.contains("license.key")) {
                key = config.getString("license.key", "");
            }
            
            if (key == null || key.isEmpty() || key.trim().equalsIgnoreCase("SUA-KEY-AQUI")) {
                Main.getPlugin().getLogger().severe("================================================================");
                Main.getPlugin().getLogger().severe(" ERRO DE LICENCA: Nenhuma key configurada!");
                Main.getPlugin().getLogger().severe(" Por favor, configure sua key de licenca no config.yml:");
                Main.getPlugin().getLogger().severe(" license: 'SUA-KEY-AQUI'");
                Main.getPlugin().getLogger().severe("================================================================");
                return false;
            }
            
            key = key.trim().toUpperCase();
            
            Main.getPlugin().getLogger().info(" [DEBUG] Verificando key: " + key.substring(0, Math.min(10, key.length())) + "...");
            
            if (validateLicense(key)) {
                licenseValid = true;
                Main.getPlugin().getLogger().info(" [OK] Licenca validada com sucesso!");
                return true;
            } else {
                Main.getPlugin().getLogger().severe("================================================================");
                Main.getPlugin().getLogger().severe(" ERRO DE LICENCA: Key invalida!");
                Main.getPlugin().getLogger().severe(" Key configurada: " + key);
                Main.getPlugin().getLogger().severe(" Por favor, verifique sua key no config.yml");
                Main.getPlugin().getLogger().severe("================================================================");
                return false;
            }
        } catch (Exception e) {
            Main.getPlugin().getLogger().severe("Erro ao verificar licenca: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean validateKeyFormat(String key) {
        if (key == null || key.length() < 20) {
            return false;
        }
        
        String[] parts = key.split("-");
        if (parts.length != 3) {
            return false;
        }
        
        if (parts[0].length() < 4 || parts[1].length() < 8 || parts[2].length() < 8) {
            return false;
        }
        
        return true;
    }
    
    public boolean isLicenseValid() {
        return licenseValid;
    }
    
    public String getMasterKey() {
        return MASTER_KEY;
    }
    
    public List<String> getAllValidKeys() {
        return new ArrayList<>(validKeys);
    }
    
    public void addKey(String key) {
        if (key != null && !key.isEmpty()) {
            validKeys.add(key.trim().toUpperCase());
        }
    }
}

