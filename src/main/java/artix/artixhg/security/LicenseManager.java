package artix.artixhg.security;

public class LicenseManager {
    private static LicenseManager instance = new LicenseManager();

    private LicenseManager() {
    }

    public static LicenseManager getInstance() {
        return instance;
    }

    public boolean checkLicense() {
        return true;
    }

    public boolean isLicenseValid() {
        return true;
    }
}
