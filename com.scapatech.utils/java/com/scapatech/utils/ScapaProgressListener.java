package com.scapatech.utils;


public interface ScapaProgressListener {
    
    public void newSection(String newSectionText, int min, int max, String units);

    public void incrementLoading(int newvalue, long time_remaining) throws ScapaProgressQuitException;
    
    public void finishedAllSections() throws ScapaProgressQuitException;
    
    public void error(String errormessage);
    
}//end method