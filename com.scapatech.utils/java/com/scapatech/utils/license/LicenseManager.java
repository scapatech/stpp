package com.scapatech.utils.license;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;

import com.scapatech.utils.Utilities;

public class LicenseManager
{
    public static final boolean DEBUG = false;
    public static final boolean DEBUG_DIR = false;

    LicenseStreamHelper helper = null;

    String licenses_directory = null;

    public LicenseManager()
    {
        licenses_directory = Utilities.stdPath("etc/licenses/");
        helper = new LicenseStreamHelper();
    }

    protected ArrayList<License> getAllValidLicenses(String dir) throws LicenseHelperException
	{
        File license_dir = new File(dir);
        
        if (DEBUG_DIR) System.out.println(""+license_dir.getAbsolutePath());
        
        if (license_dir.exists() == false) {
            throw new LicenseHelperException("licenses directory not found");
        }//end if
        if (license_dir.isDirectory() == false) {
            throw new LicenseHelperException("invalid license directory");
        }//end if
        
        File[] license_files = license_dir.listFiles(new DotTextOnlyFilter());
        
        ArrayList<License> valid_licenses = new ArrayList<License>();
        
        LicenseStreamHelper help = new LicenseStreamHelper();
        
        //
        // Hard-code in an unrestricted license as part of the move to open-source.
        //
        License unrestrictedLicense = new License();
        unrestrictedLicense.setOrganisation("");
        unrestrictedLicense.setFirstName("");
        unrestrictedLicense.setLastName("");
        unrestrictedLicense.setAddress("");
        unrestrictedLicense.setEmail("");
        unrestrictedLicense.setDemonstrateScapa(true);
        unrestrictedLicense.setEvaluateOwned(true);
        unrestrictedLicense.setEvaluateOwnedOthers(true);
        unrestrictedLicense.setEvaluateScapa(true);
        unrestrictedLicense.setPerfmon(true);
        unrestrictedLicense.setPublishEvaluation(true);
        unrestrictedLicense.setSDKCreate(true);
        valid_licenses.add(unrestrictedLicense);
        
        //
        // decode all the licenses in the license directory
        //
        for (int i = 0; i < license_files.length; i++) {
            try {
                String hex = help.fileToHexString(license_files[i]);
                License l = help.decodeLicense(hex,false);
                l.setFile(new File(license_files[i].getAbsolutePath()));
                valid_licenses.add(l);
            } catch (Throwable e) {
                if (DEBUG) System.out.println("invalid license found "+license_files[i]);
            }//end try catch
        }//end for
        
        return valid_licenses;
    }//end method

    public ArrayList<License> getAllValidLicenses() throws LicenseHelperException {
        return getAllValidLicenses(licenses_directory);
    }//end method

    public void addLicense(License license) throws LicenseManagerException {
        try {
            LicenseStreamHelper help = new LicenseStreamHelper();
            String hexLicense = help.encodeLicense(license,false);
            File lic_file = new File(licenses_directory+File.separator+license.getSerialNumber()+".txt");
            lic_file.mkdirs();
            lic_file.delete();
            help.hexStringToFile( lic_file , hexLicense);
            license.setFile(lic_file);
        } catch (Throwable t) {
            throw new LicenseManagerException("Could not add license :"+t.getMessage());
        }//end try catch
    }//end method

    class DotTextOnlyFilter implements FilenameFilter {
        public boolean accept(File f, String name) {
            if (!name.endsWith(".txt")) {
                return false;
            }//end 
            return true;
        }//end method
    }//end class

}//end class

