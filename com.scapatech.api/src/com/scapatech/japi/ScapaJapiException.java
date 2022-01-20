package com.scapatech.japi;

public class ScapaJapiException extends Exception
{
	public static final int ERRTYPE_INTERNAL		= 1;
	public static final int ERRTYPE_USEAGE 			= 2;
	public static final int ERRTYPE_CONNECTIVITY	= 3;
	public static final int ERRTYPE_ENVIRONMENT 	= 4;
	public static final int ERRTYPE_VERSION 		= 5;
	public static final int ERRTYPE_CAPACITY 		= 6;
	public static final int ERRTYPE_USERDEF 		= 7;
	public static final int ERRTYPE_BOUNDS 			= 8;
	public static final int ERRTYPE_NULL 			= 9;
	public static final int ERRTYPE_TYPE 			= 10;
	public static final int ERRTYPE_TIMEOUT			= 11;
	public static final int ERRTYPE_DATA			= 12;

	public static final int ERRTYPE_TESTCONFIG		= 101;
	public static final int ERRTYPE_TESTCOMPILE		= 102;
	public static final int ERRTYPE_TESTDISTRIB		= 103;
	public static final int ERRTYPE_TESTINI			= 104;
	public static final int ERRTYPE_TESTEXE			= 105;
	public static final int ERRTYPE_TESTFIN			= 106;
	
	private static final long serialVersionUID = 6321304787855806993L;

	int type = 0;
	String typeName = null;
	
    public ScapaJapiException()
    {
        super();
    }

	public ScapaJapiException(int type)
    {
        super();
        this.type = type;
    }

	public ScapaJapiException(int type, String s)
    {
        super(s);
        this.type = type;
    }

    public ScapaJapiException(int type, Throwable t)
    {
        super(t);
        this.type = type;
    }
    
    public ScapaJapiException(int type, String s, Throwable t)
    {
    	super(s, t);
    	this.type = type;
    }
    
    public int getType()
    {
    	return type;
    }
    
    public String getTypeName()
    {
    	jniGetErrTypeName();
    	return typeName;
    }
    private native int jniGetErrTypeName();
    
    private final void setTypeName(String typeName)
    {
    	this.typeName = typeName;
    }
}