package com.scapatech.testeditor.models.dirtiable;

public interface IEdit 
{
	public boolean enableDelete();
	
	public void doDelete();
	
	public boolean enableCut();
	
	public void doCut();

	public boolean enableCopy();
	
	public void doCopy();

	public boolean enablePaste();
	
	public void doPaste();
	
	public boolean enableFind();
	
	public void doFind();

	public boolean enableImport();
	
	public void doImport();

	public boolean enableExport();
	
	public void doExport();

}
