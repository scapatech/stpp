package com.scapatech.ui.iui;

public class IUIException extends java.lang.Exception
{
	static final long serialVersionUID = 829102842;
	
    public IUIException()
    {
        super();
    }

    public IUIException(String s)
    {
        super(s);
    }
    
    public IUIException(Throwable t)
    {
        super(t);
    }

    public IUIException(String s, Throwable t)
    {
        super(s, t);
    }
}