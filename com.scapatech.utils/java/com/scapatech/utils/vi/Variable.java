package com.scapatech.utils.vi;

public class Variable 
{
	// READ_ACCESS AND WRITE_ACCESS CONSTANTS
	public static final int ACCESS_PRECONNECTION = 0;
	public static final int ACCESS_POSTCONNECTION = 1;
	public static final int ACCESS_NEVER = 2;	
	public static final int ACCESS_ALWAYS = 3;
	
	public static final int TYPE_STRING = 0;
	public static final int TYPE_LONG = 1;	
	public static final int TYPE_DOUBLE = 2;	
	public static final int TYPE_BOOLEAN = 3;	
	public static final int TYPE_INTEGER = 4;
	public static final int TYPE_XSD = 5;
	
	private String variableId;
	private String parentGroupId;
 
	private String name;
    private String description;

    //type: int, long, double, boolean, String, xsd etc.
    private int type;
    
    // secure if the variable's value should be blacked out when displayed to a user
    private boolean isSecure 	= 	false;
    
    //pre-run-only, during-run-only, paused-only, no-restrictions, never
    private int readAccess		=	ACCESS_ALWAYS;
    private int writeAccess		=	ACCESS_ALWAYS;
    
    //normal (not event based), single-state, value based
    private int eventBased;

    //xsd information – null for non-xsd variables
    private String xsdTypeNamespace;
    private String xsdTypeNCName;

    //variable value – must be one of
    //Integer, Long, Double, String, Boolean
    //intially set to null, populated by getVariableValue method
    private String value;

    public Variable() {
    }
    
    public Variable(String name, String desc, int type, String value) {
    	this.name = name;
    	this.description = desc;
    	this.type = type;
    	this.value = value;
    }

    public Variable(String name, String desc, String parentGroupId, String varId, int type, String value) {
    	this.name = name;
    	this.description = desc;
    	this.parentGroupId = parentGroupId;
    	this.variableId = varId;
    	this.type = type;
    	this.value = value;
    }
    
	public String getDescription() 
	{
		return description;
	}

	public void setDescription(String description) 
	{
		this.description = description;
	}

	public int getEventBased() 
	{
		return eventBased;
	}

	public void setEventBased(int event_based) 
	{
		this.eventBased = event_based;
	}

	public boolean getIsSecure() 
	{
		return isSecure;
	}

	public void setIsSecure(boolean isSecure) 
	{
		this.isSecure = isSecure;
	}

	public String getName() 
	{
		return name;
	}

	public void setName(String name) 
	{
		this.name = name;
	}

	public String getParentGroupId() 
	{
		return parentGroupId;
	}

	public void setParentGroupId(String parentGroupId) 
	{
		this.parentGroupId = parentGroupId;
	}

	public int getReadAccess() 
	{
		return readAccess;
	}

	public void setReadAccess(int read_access) 
	{
		this.readAccess = read_access;
	}

	public int getType() 
	{
		return type;
	}

	public void setType(int type) 
	{
		this.type = type;
	}

	public String getValue() 
	{
		return value;
	}

	public void setValue(String value) 
	{
		this.value = value;		
	}

	public String getVariableId() 
	{
		return variableId;
	}

	public void setVariableId(String variableId) 
	{
		this.variableId = variableId;
	}

	public int getWriteAccess() 
	{
		return writeAccess;
	}

	public void setWriteAccess(int write_access) 
	{
		this.writeAccess = write_access;
	}

	public String getXsdTypeNamespace() 
	{
		return xsdTypeNamespace;
	}

	public void setXsdTypeNamespace(String xsdTypeNamespace) 
	{
		this.xsdTypeNamespace = xsdTypeNamespace;
	}

	public String getXsdTypeNCName() 
	{
		return xsdTypeNCName;
	}

	public void setXsdTypeNCName(String xsdTypeNCName) 
	{
		this.xsdTypeNCName = xsdTypeNCName;
	}
	
	public String getTypeAsString()
	{
		switch(type)
		{
			case Variable.TYPE_BOOLEAN:	return Boolean.class.getName();
			case Variable.TYPE_INTEGER: return Integer.class.getName();
			case Variable.TYPE_LONG: return Long.class.getName();
			case Variable.TYPE_DOUBLE: return Double.class.getName();
			case Variable.TYPE_STRING: return String.class.getName();
			case Variable.TYPE_XSD: return this.getXsdTypeNamespace()+"/"+this.getXsdTypeNCName();
		}
		return "Unknown Type";
	}
	
	public String toString()
	{
		StringBuffer buffer = new StringBuffer();		
		buffer.append(name+" ("+description+") type: "+type+" (variableId: "+variableId+" parentGroupId: "+parentGroupId+")");
		buffer.append(" [");
		
		int len = buffer.length();
		buffer.append(value);
		if (buffer.length()-len > 17) {
			buffer.setLength(buffer.length()-len+17);
			buffer.append("...");
		}
		buffer.append("]");
		
		return buffer.toString();
	}
	
	public Object clone()
	{
	    Variable var = new Variable();
	    var.variableId = variableId;
	    var.parentGroupId = parentGroupId;
	    var.name = name;
	    var.description = description;
	    var.type = type;
	    var.isSecure = isSecure;
	    var.readAccess = readAccess;
	    var.writeAccess = writeAccess;
	    var.eventBased = eventBased;
	    var.xsdTypeNamespace = xsdTypeNamespace;
	    var.xsdTypeNCName = xsdTypeNCName;
	    var.value = value;
	    return var;
	}
	
	public boolean equivalent(Variable v)
	{
		return getEventBased() == v.getEventBased()
			&& getIsSecure() == v.getIsSecure()
			&& getName().equals(v.getName())
			&& getType() == v.getType();
	}
}
