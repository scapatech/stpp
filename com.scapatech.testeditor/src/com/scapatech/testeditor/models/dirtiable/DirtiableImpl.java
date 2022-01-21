package com.scapatech.testeditor.models.dirtiable;

public class DirtiableImpl implements IDirtiable
{
	boolean dirty = false;
	
	public void markDirty() 
	{
		dirty = true;
	}

	public void clearDirty() 
	{
		dirty = false;
	}

	public boolean isDirty() 
	{
		return dirty;
	}
}
