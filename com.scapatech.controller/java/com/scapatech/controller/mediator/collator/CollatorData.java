package com.scapatech.controller.mediator.collator;

public class CollatorData
{
    private String ethernetAddress;
    private String  host;
    private int     processID;
    private int     port;
    
    public CollatorData()
    {
    }
    
    public String getEthernetAddress()
    {
        return ethernetAddress;
    }

    public String getHost()
    {
        return host;
    }
    
    public int getProcessID()
    {
        return processID;
    }
    
    public int getPort()
    {
        return port;
    }
    
    public void setEthernetAddress( String ea  )   
    {
        ethernetAddress = ea;
    }
    
    public void setHost( String ho )   
    {
        host = ho;
    }
    
    public void setProcessID( int pid  )   
    {
        processID = pid;
    }
    
    public void setPort( int po )   
    {
        port = po;
    }
    

}