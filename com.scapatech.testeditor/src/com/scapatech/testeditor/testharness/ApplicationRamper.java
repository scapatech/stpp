package com.scapatech.testeditor.testharness;

import com.scapatech.controller.SCException;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.Ramper;

public class ApplicationRamper extends Ramper implements Runnable
{
	public ApplicationRamper(Modality modality)
	{
		super(modality);
	}
	
    public void rampComplete(String methodDesc) throws SCException
    {
    	super.rampComplete(methodDesc);
    	
    	ramping = false;
    }
    
    protected void newRampTargetSet(String methodDesc)
    {
        if (!ramping)
            ramping = true;
            
        modality.getEventCoordinator().synchronisedControl(methodDesc, modality.getCntlVariableID(), rampTarget, null);
    }
    
	protected void newRampModeSet(String methodDesc)
	{
		modality.getEventCoordinator().synchronisedControl(methodDesc, modality.getRampWaitVariableID(), (autoRamp ? -1 : 1) * userRampPeriod, null);
	}
    
    protected void newUserRampPeriodSet(String methodDesc)
    {
    	modality.getEventCoordinator().synchronisedControl(methodDesc, modality.getRampWaitVariableID(), userRampPeriod, null);
    }
    
    protected void newAutoRampMultiplierSet(String methodDesc)
    {
    	modality.getEventCoordinator().synchronisedControl(methodDesc, modality.getRampMultVariableID(), autoRampMultiplier, null);
    }
}
