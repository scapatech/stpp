package com.scapatech.controller.testruntimemodel.messages;

import com.scapatech.controller.testruntimemodel.Modality;

public class AgentMessage extends Message
{
	Modality modality;
	Integer id;
    
    public AgentMessage (Modality modality, Integer ident, String errorMessage, long timestamp) 
    {
        this.modality = modality;
    	this.id = ident;
        this.errorMessage = errorMessage;
        this.time = timestamp;
    }

    public Integer getID() 
    {
        return id;   
    }
    
    public Modality getModality() 
    {
        return modality;   
    }
    
    public String getAgentDescription()
    {
    	if (modality == null)
    		return "Test Agent";
    	else if (id == null)
    		return "Group Agent for " + modality.getNiceName();
    	else
    		return "User Agent " + modality.getAgentId(id) + " of " + modality.getNiceName();
    }
}    