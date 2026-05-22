package com.scapatech.utils.license;
import java.util.ArrayList;
import java.io.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.*;

/** The License class is used to hold license information for an application. 
 * This class is used both when a license is being prepared for encoding by the
 * license helper and when a license has been decoded by the license helper.
 */
public class License
{
    /** 
     * This method checks whether a particular invoker is licensed
     */
    public boolean isLicensedForInvoker(String invoker) {
        if (invokers.size() > 0)
        {
	    	for (int i = 0; i < invokers.size(); i++) {
	            try {
	                if (invoker.equalsIgnoreCase((String)invokers.get(i))) {
	                    return true;
	                }//end if
	            } catch (Exception e) {}
	        }//end for
	        return false;
        }
        return true;
    }//end method
    
    /**
     * This method checks whether the TestAnalysis is licensed
     */
    public boolean isTestAnalysisAllowed() {
        if (num_testanalysis >= 0) return true;
        return false;
    }//end method

    /**
     * This method checks whether the license allows creation of
     * SDK connector CRCs
     */
	public boolean canSDKCreate() {
		if (sdk_create) return true;
		return false;
	}//end method

	public boolean isInDate(boolean start_date, boolean finish_date) {
	    Calendar calendar = new GregorianCalendar();

        //
        // if we are to check the start date at all, and this license
        // has a non-infinite start date (any of the start numbers == 0)
        //
        if (start_date && 
               (start_date_day != 0 ||
                start_date_month != 0 ||
                start_date_year !=0)
           ) {

	        if (calendar.get(Calendar.YEAR) == start_date_year)
	        {
	            if ((calendar.get(Calendar.MONTH)+1) == start_date_month)
	            {
    		        if (calendar.get(Calendar.DAY_OF_MONTH) == start_date_day)
		            {
		                // okay license starts today
		            } else if (calendar.get(Calendar.DAY_OF_MONTH) < start_date_day) {
		                return false;
		            }//end if
	            } else if ((calendar.get(Calendar.MONTH)+1) < start_date_month) {
		            return false;
	            }//end if
	        } else if (calendar.get(Calendar.YEAR) < start_date_year) {
	            return false;
	        }//end if

        }//end if

        //
        // if we are to check the finish date at all, and this license
        // has a non-infinite finish date (any of the finish numbers == 0)
        //
        if (finish_date && 
               (finish_date_day != 0 ||
                finish_date_month != 0 ||
                finish_date_year !=0)
           ) {

	        if (calendar.get(Calendar.YEAR) == finish_date_year)
	        {
	            if ((calendar.get(Calendar.MONTH)+1) == finish_date_month)
	            {
    		        if (calendar.get(Calendar.DAY_OF_MONTH) == finish_date_day)
		            {
		                // okay last day for this license ...
		            } else if (calendar.get(Calendar.DAY_OF_MONTH) > finish_date_day) {
		                return false;
		            }//end if
	            } else if ((calendar.get(Calendar.MONTH)+1) > finish_date_month) {
		            return false;
	            }//end if
	        } else if (calendar.get(Calendar.YEAR) > finish_date_year) {
	            return false;
	        }//end if

        }//end if
        
        return true;
	}//end method

    /**
     * This method checks for a licenses validity under certain conditions
     */
    public boolean isValidUnder(boolean start_date,
                                boolean finish_date,
                                int max_engines,
                                int user_limit,
                                String application_name,
                                int testanalysis) {
        if (num_testanalysis == 0) {
            return ( true && isValidUnder(start_date,finish_date,max_engines,user_limit,application_name));
        } else { 
            return ((num_testanalysis >= testanalysis) && isValidUnder(start_date,finish_date,max_engines,user_limit,application_name));
        }//end if
    }//end method

    /**
     * This method checks for a licenses validity under certain conditions
     */
    public boolean isValidUnder(boolean start_date,
                                boolean finish_date,
                                int max_engines,
                                int user_limit,
                                String application_name)
    {
	    if (!isInDate(start_date, finish_date))
	    	return false;

        if (num_engine != 0) {
            if (max_engines > num_engine) return false;
        }//end if
        if (num_simulated != 0) {
            if (user_limit > num_simulated) return false;
        }//end if
        if (connector.equals("") == false) {
// CHANGE MADE IN VERSION 5 - connector is set of connectors beginning with
//            if (application_name.equals(connector) == false) return false;
			if (application_name != null) {
	            if (application_name.startsWith(connector) == false) return false;
			}//end if
        }//end if
        	
      	return true;

    }//end method
      
	/**
     * This method checks a license's validity with respect to a set of unique server names
     */
    public boolean areServerNamesLicensed(boolean start_date, boolean finish_date, ArrayList requestedServerNames, boolean resolveServerNames)
    {
	    if (!isInDate(start_date, finish_date))
	    	return false;

	    if (getServerLimit() > 0 && getServerLimit() < requestedServerNames.size())
	    	return false;

	    if (getServers().size() > 0)
	    {
		    ArrayList uniqueLicensedServerNames = new ArrayList();
			
	        for (int i=0; i<getServers().size(); i++)
			{
				String licensedServerName = (String)getServers().get(i);
	
				if (resolveServerNames)
				{
					try
					{
						licensedServerName = InetAddress.getByName(licensedServerName).getHostAddress();
					}
					catch (UnknownHostException e){}
				}
	
				if (!uniqueLicensedServerNames.contains(licensedServerName))
					uniqueLicensedServerNames.add(licensedServerName);
			}
	
		    for (int i=0; i<requestedServerNames.size(); i++)
		    	if (!uniqueLicensedServerNames.contains(requestedServerNames.get(i)))
		    		return false;
	    }
	    
	    return true;
    }
    

    public boolean equals(License license) {
        if ( serial_number != license.getSerialNumber()) return false;

        if ( start_date_day != license.getStartDay()) return false;
        if ( start_date_month != license.getStartMonth()) return false;
        if ( start_date_year != license.getStartYear()) return false;
        if ( finish_date_day != license.getFinishDay()) return false;
        if ( finish_date_month != license.getFinishMonth()) return false;
        if ( finish_date_year != license.getFinishYear()) return false;

        if ( eval_scapa != license.getEvaluateScapa()) return false;
        if ( demonstrate != license.getDemonstrateScapa()) return false;
        if ( eval_own != license.getEvaluateOwned()) return false;
        if ( eval_others != license.getEvaluateOwnedOthers()) return false;
        if ( publish != license.getPublishEvaluation()) return false;

        if ( !user_names.equals(license.getUserNames())) return false;
        if ( num_TaskBench != license.getTaskBenchLimit()) return false;
        if ( num_TestBench != license.getTestBenchLimit()) return false;
        if ( num_engine != license.getEngineLimit()) return false;
        if ( num_simulated != license.getUserLimit()) return false;
        if ( min_waittime != license.getMinWaitTime()) return false;
        if ( !connector.equals(license.getConnector())) return false;

        if ( !servers.equals(license.getServers())) return false;
        if ( num_servers != license.getServerLimit()) return false;

        if ( !firstname.equals(license.getFirstName())) return false;
        if ( !lastname.equals(license.getLastName())) return false;
        if ( !organisation.equals(license.getOrganisation())) return false;
        if ( !address.equals(license.getAddress())) return false;
        if ( !email.equals(license.getEmail())) return false;

        // VERSION 2 ADDITION
        if ( num_testanalysis != license.getTestAnalysis()) return false;
        
        //VERSION 3 ADDITIONS
        if ( !customer_ref.equals(license.getCustomerRef())) return false;
        if ( perfmon != license.getPerfmon()) return false;
        
        //VERSION 4 ADDITIONS
        if ( !invokers.equals(license.getInvokers())) return false;
        
        //VERSION 5 ADDITIONS
        if ( sdk_create != license.getSDKCreate()) return false;

        //VERSION 6 ADDITIONS
        if ( !mac_address.equalsIgnoreCase(license.getMACAddress())) return false;
        if ( !system_name.equalsIgnoreCase(license.getSystemName())) return false;
        if ( !scapa_version.equalsIgnoreCase(license.getScapaVersion())) return false;
        if ( !system_info.equalsIgnoreCase(license.getSystemInfo())) return false;
	return true;
    }//end method

    //
    // This is all the information that needs to be stored in the license
    //
    
    private int serial_number = 0;

    private short start_date_day = 0;
    private short start_date_month = 0;
    private short start_date_year = 0;
    private short finish_date_day = 0;
    private short finish_date_month = 0;
    private short finish_date_year = 0;

    private boolean eval_scapa = false;
    private boolean demonstrate = false;
    private boolean eval_own = false;
    private boolean eval_others = false;
    private boolean publish = false;

    private ArrayList user_names = new ArrayList();
    private int num_TaskBench = 0;
    private int num_TestBench = 0;
    private int num_engine = 0;
    private int num_simulated = 0;
    private int min_waittime = 0;
    private String connector = "";

    //
    // NB: one or both of these will always be null
    // null "num_servers" = list of specific servers
    // null "servers" = max number of servers
    // both null = no server limit at all or any kind
    //
    private ArrayList servers = new ArrayList();
    private int num_servers = 0;

    private String firstname = null;
    private String lastname = null;
    private String organisation = null;
    private String address = null;
    private String email = null;

    //
    // ADDED IN VERSION 2
    //
    private int num_testanalysis = -1;
    //
    // END VERSION 2 ADDITIONS
    //

    //
    // ADDED IN VERSION 3
    //
    private String customer_ref = "UNKNOWN";
    private boolean perfmon = false;
    //
    // END VERSION 3 ADDITIONS
    //

    //
    // ADDED IN VERSION 4
    //
    private ArrayList invokers = new ArrayList();
    //
    // END VERSION 4 ADDITIONS
    //

    //
    // ADDED IN VERSION 5
    //
    private boolean sdk_create = false;
    //
    // END VERSION 5 ADDITIONS
    //
    
    //
    // ADDED IN VERSION 6
    //
    private String mac_address = "";
    private String system_name = "";
    private String scapa_version = "";
    private String system_info = "";
    //
    // END VERSION 6 ADDITIONS
    //


    public License()
    {
	    //
    }

    private File file;
    public File getFile() {
        return file;   
    }
    public void setFile(File f) {
        file = f;   
    }

    public short getStartDay() {
        return start_date_day;   
    }
    public void setStartDay(short s) {
        start_date_day = s;   
    }
    
    public short getStartMonth() {
        return start_date_month;   
    }
    public void setStartMonth(short s) {
        start_date_month = s;   
    }

    public short getStartYear() {
        return start_date_year;   
    }
    public void setStartYear(short s) {
        start_date_year = s;   
    }

    public short getFinishDay() {
        return finish_date_day;   
    }
    public void setFinishDay(short s) {
        finish_date_day = s;   
    }
    
    public short getFinishMonth() {
        return finish_date_month;   
    }
    public void setFinishMonth(short s) {
        finish_date_month = s;   
    }

    public short getFinishYear() {
        return finish_date_year;   
    }
    public void setFinishYear(short s) {
        finish_date_year = s;   
    }

    public int getSerialNumber() {
        return serial_number;   
    }
    public void setSerialNumber(int i) {
        serial_number = i;
    }

///////////////
// BUILD 3 HARD-CODED - AS REQUESTED BY DAVE
// EVALUATE SCAPA AND EVALUATE OWNED ARE ALWAYS TRUE IN BUILD 3
///////////////
    public boolean getEvaluateScapa() {
//        return eval_scapa;
		return true;   
    }
    public void setEvaluateScapa(boolean b) {
//        eval_scapa = b;
		eval_scapa = true;   
    }

    public boolean getEvaluateOwned() {
		return true;   
//        return eval_own;   
    }
    public void setEvaluateOwned(boolean b) {
//        eval_own = b;
        eval_own = true;   
    }

    public boolean getDemonstrateScapa() {
        return demonstrate;   
    }
    public void setDemonstrateScapa(boolean b) {
        demonstrate = b;   
    }

    public boolean getEvaluateOwnedOthers() {
        return eval_others;   
    }
    public void setEvaluateOwnedOthers(boolean b) {
        eval_others = b;   
    }

    public boolean getPublishEvaluation() {
        return publish;   
    }
    public void setPublishEvaluation(boolean b) {
        publish = b;   
    }

    public ArrayList getUserNames() {
        return user_names;   
    }
    public void setUserNames(ArrayList a) {
        user_names = a;   
    }
    public void addUserName(String s) {
        user_names.add(s);   
    }

    public int getTaskBenchLimit() {
        return num_TaskBench;   
    }
    public void setTaskBenchLimit(int i) {
        num_TaskBench = i;   
    }

    public int getTestBenchLimit() {
        return num_TestBench;   
    }
    public void setTestBenchLimit(int i) {
        num_TestBench = i;   
    }

    public int getEngineLimit() {
        return num_engine;   
    }
    public void setEngineLimit(int i) {
        num_engine = i;   
    }
    
    public int getUserLimit() {
        return num_simulated;
    }
    public void setUserLimit(int i) {
        num_simulated = i;   
    }

    public int getMinWaitTime() {
        return min_waittime;
    }
    public void setMinWaitTime(int i) {
        min_waittime = i;   
    }

    public String getConnector() {
        return connector;   
    }
    public void setConnector(String i) {
        connector = i;   
    }

    public ArrayList getServers() {
        return servers;   
    }
    public void setServers(ArrayList a) {
        servers = a;   
    }
    public void addServer(String s) {
        servers.add(s);   
    }

    public int getServerLimit() {
        return num_servers;   
    }
    public void setServerLimit(int i) {
        num_servers = i;   
    }

    public String getFirstName() {
        return firstname;   
    }
    public void setFirstName(String s) {
        firstname = s;   
    }

    public String getLastName() {
        return lastname;   
    }
    public void setLastName(String s) {
        lastname = s;   
    }

    public String getOrganisation() {
        return organisation;   
    }
    public void setOrganisation(String s) {
        organisation = s;   
    }

    public String getAddress() {
        return address;   
    }
    public void setAddress(String s) {
        address = s;   
    }

    public String getEmail() {
        return email;   
    }
    public void setEmail(String s) {
        email = s;   
    }

    public int getTestAnalysis() {
        return num_testanalysis;   
    }
    public void setTestAnalysis(int i) {
        num_testanalysis = i;   
    }

    public String getCustomerRef() {
        return customer_ref;
    }
    public void setCustomerRef(String s) {
        customer_ref = s;   
    }

    public boolean getPerfmon() {
        return perfmon;
    }
    public void setPerfmon(boolean s) {
        perfmon = s;   
    }

    //
    // ADDED IN VERSION 4
    //
    public ArrayList getInvokers() {
        return invokers;   
    }
    public void setInvokers(ArrayList a) {
        invokers = a;   
    }
    public void addInvoker(String s) {
        invokers.add(s);   
    }
    //
    // ADDED IN VERSION 4
    //

    //
    // ADDED IN VERSION 5
    //
	public boolean getSDKCreate() {
		return sdk_create;	
	}
	public void setSDKCreate(boolean b) {
		sdk_create = b;	
	}
    //
    // ADDED IN VERSION 5
    //

    //
    // ADDED IN VERSION 6
    //
	public String getMACAddress() {
		return mac_address;	
	}
	public void setMACAddress(String mac) {
		mac_address = mac;	
	}

	public String getSystemName() {
		return system_name;	
	}
	public void setSystemName(String n) {
		system_name = n;	
	}

	public String getScapaVersion() {
		return scapa_version;	
	}
	public void setScapaVersion(String s) {
		scapa_version = s;	
	}

	public String getSystemInfo() {
		return system_info;	
	}
	public void setSystemInfo(String s) {
		system_info = s;	
	}
    //
    // ADDED IN VERSION 6
    //


    public String getLicenseTerms() {
        //
        //
        //
        StringBuffer terms = new StringBuffer();
        StringBuffer licenseeName = new StringBuffer();
        
        if (organisation != null && !organisation.trim().equals(""))
        	licenseeName.append(organisation);
        else if (firstname != null && !firstname.trim().equals("") && lastname != null && !lastname.trim().equals(""))
        	licenseeName.append(firstname + " " + lastname);
        
        terms.append("By introducing this licence key into the Software you");
        if (licenseeName.length() > 0)
        	terms.append(", on behalf of and with the authority of " + licenseeName + " (the Licensee),");
        else
        	terms.append(" (the Licensee)");
        terms.append(" agree to use the Software in accordance with the undernoted provisions of use, which provisions shall be in addition to the provisions of use notified to the Licensee with previous licence keys and to the provisions contained within the Scapa Software License Agreement.\n\n");

        //terms.append("The software may only be installed on 1 workstation at any time.\n\n");

        if (start_date_day == 0 &&
            start_date_month == 0 && 
            start_date_year == 0) {
            //unlimited            
        } else {
            terms.append("The Software must not be used before ");
            terms.append(start_date_day);
            terms.append("/");
            terms.append(start_date_month);
            terms.append("/");
            terms.append(start_date_year);
            terms.append("\n");
        }//end if

        if (finish_date_day == 0 &&
            finish_date_month == 0 &&
            finish_date_year == 0) {
            //unlimited                
        } else {
            terms.append("The Software must not be used after ");
            terms.append(finish_date_day);
            terms.append("/");
            terms.append(finish_date_month);
            terms.append("/");
            terms.append(finish_date_year);
            terms.append("\n\n");
        }//end if

        terms.append("The Software may");
        if (!eval_scapa) terms.append(" not");
        terms.append(" be evaluated\n");
        
        terms.append("The Software may");
        if (!demonstrate) terms.append(" not");
        terms.append(" be demonstrated 3rd Parties\n");
        
        terms.append("The Software may");
        if (!eval_own) terms.append(" not");
        terms.append(" be used to evaluate other software licenced to or owned by you\n"); 
        
        terms.append("The Software may");
        if (!eval_others) terms.append(" not");
        terms.append(" be used to evaluate other software licenced to or owned by 3rd parties\n");

        terms.append("The results of evaluation of other software may");
        if (!publish) terms.append(" not");
        terms.append(" be published\n\n");
        
        if (perfmon) {
            terms.append("The Software is able to export runtime metrics\n\n");
        }//end if

        if (invokers.size() > 0) {
            terms.append("The Software may be used with the following plug-ins: ");
            for (int i = 0; i < invokers.size(); i++) {
                if (i > 0) {
                    terms.append(",");
                }//end if
                terms.append(invokers.get(i));
            }//end for
            terms.append("\n\n");
        }//end if

        if (sdk_create) {
            terms.append("The Software is able to generate connector CRCs\n\n");
        }//end if
        
        if (user_names == null) {
            terms.append("Any individual may use the Software\n");
        } else if (user_names.size() == 0) {
            terms.append("Any individual may use the Software\n");
        } else if (user_names.size() == 1) {
            terms.append("The following individual may use the Software: ");
            terms.append("\"");
            terms.append((String)user_names.get(0));
            terms.append("\"");
            terms.append("\n");
        } else {
            terms.append("The following individuals may use the Software: ");
            for (int i = 0; i < user_names.size(); i++) {
                if (i == (user_names.size()-1)) terms.append(" and ");
                if (i > 0 && i < (user_names.size()-1)) terms.append(", ");
                terms.append("\"");
                terms.append((String)user_names.get(i));
                terms.append("\"");
            }//end for
            terms.append("\n");
        }//end if

/*
        terms.append("The number of concurrently active copies of the \"Taskbench\" component of the Software ");
        if (num_TaskBench == 0) {
            terms.append("is unlimited\n");            
        } else {
            terms.append("must not exceed ");
            terms.append(num_TaskBench);
            terms.append("\n");
        }//end if


        terms.append("The number of concurrently active copies of the \"Testbench\" component of the Software ");
        if (num_TestBench == 0) {
            terms.append("is unlimited\n");            
        } else {
            terms.append("must not exceed ");
            terms.append(num_TestBench);
            terms.append("\n");
        }//end if

        if (num_testanalysis >= 0) {
            terms.append("The number of concurrently active copies of the \"Testanalysis\" component of the Software ");
            if (num_testanalysis == 0) {
                terms.append("is unlimited\n");            
            } else {
                terms.append("must not exceed ");
                terms.append(num_testanalysis);
                terms.append("\n");
            }//end if
        }//end if
*/        
        terms.append("The number of concurrently active copies of the \"Engine\" component of the Software ");
        if (num_engine == 0) {
            terms.append("is unlimited\n");            
        } else {
            terms.append("must not exceed ");
            terms.append(num_engine);
            terms.append("\n");
        }//end if


        terms.append("The combined total number of users concurrently simulated by the \"Engine\" component(s) controlled by each StatCon component ");
        if (num_simulated == 0) {
            terms.append("is unlimited\n");            
        } else {
            terms.append("must not exceed ");
            terms.append(num_simulated);
            terms.append("\n");
        }//end if

        terms.append("The minimum runtime, simulated, client-side, wait-time for any given TestComponent ");
        if (min_waittime == 0) {
            terms.append("is unlimited\n");            
        } else {
            terms.append("cannot be less than ");
            terms.append(min_waittime);
            terms.append(" milliseconds\n");
        }//end if

        if (connector.equals("")) {
            terms.append("The Software may be used to generate load against any third-party software\n");
        } else {
            terms.append("The Software may be used to generate load against the following third-party software technology: ");
            terms.append("\"");
            terms.append(connector);
            terms.append("\"");
            terms.append("\n");
        }//end if


        if (num_servers == 0) {
            if (servers == null) {
                terms.append("The Software may be used to generate load against third-party software running on any server\n\n");    
            } else if (servers.size() == 0) {
                terms.append("The Software may be used to generate load against third-party software running on any server\n\n");    
            } else {
                terms.append("The Software may be used to generate load against third-party software running on servers called ");
                for (int i = 0; i < servers.size(); i++) {
                    if (i == (servers.size()-1)) terms.append(" and ");
                    if (i > 0 && i < (servers.size()-1)) terms.append(", ");
                    terms.append("\"");
                    terms.append((String)servers.get(i));
                    terms.append("\"");
                }//end for
                terms.append("\n\n");
            }//end if
        } else {
            terms.append("The Software may be used to generate load against third-party software running on ");
            terms.append(num_servers);
            terms.append(" servers\n\n");
        }//end if

		// ADDED IN VERSION 6
		// We are not using these features yet so we wont display them
//		if (mac_address.length() > 0) {
//	        terms.append("The Software may only be used on a machine with the MAC Address:");    
//    	    terms.append(mac_address);    
//			terms.append("\n");
//		}
//		if (system_name.length() > 0) {
//	        terms.append("The Software may only be used on a machine with the System Name:");    
//			terms.append(system_name);    
//			terms.append("\n");
//		}
//		if (scapa_version.length() > 0) {
//	        terms.append("The Software may only be used with Scapa version:");    
//    	    terms.append(scapa_version);    
//			terms.append("\n");
//		}
//		if (system_info.length() > 0) {
//	        terms.append("The Software may only be used on a machine with the System Info:");    
//    	    terms.append(system_info);    
//			terms.append("\n");
//		}
//        terms.append("\n");
		

        terms.append("BY CLICKING ON THE ICON BELOW YOU WILL SIGNIFY YOUR ACCEPTANCE OF THE ");
        terms.append("FOREGOING PROVISIONS REGARDING YOUR USE OF THE SOFTWARE.");
        
        return terms.toString();
    }//end method

}


