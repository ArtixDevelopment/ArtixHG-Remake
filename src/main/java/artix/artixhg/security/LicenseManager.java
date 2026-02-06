package artix.artixhg.security;

/**
 * License verification has been removed.
 * This class is kept for compatibility; checkLicense() always returns true.
 */
public class LicenseManager {
    private static LicenseManager instance = new LicenseManager();

    private LicenseManager() {
    }

    public static LicenseManager getInstance() {
        return instance;
    }

    /** No-op: always returns true. License check was removed. */
    public boolean checkLicense() {
        return true;
    }

    public boolean isLicenseValid() {
        return true;
    }
}
