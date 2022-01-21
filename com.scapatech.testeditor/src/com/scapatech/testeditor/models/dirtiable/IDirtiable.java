package com.scapatech.testeditor.models.dirtiable;

public interface IDirtiable
{
	public void markDirty();
	
	public void clearDirty();
	
	public boolean isDirty();
}
