package com.scapatech.ui.widgets.treeble;

public interface TreebleModelException
{
	public static final int ERROR = 0;
	public static final int WARNING = 1;
	public static final int INFO = 2;
	
	public int getNature();
	
	public String getMessage();
	
	public Throwable getThrowable();
}
