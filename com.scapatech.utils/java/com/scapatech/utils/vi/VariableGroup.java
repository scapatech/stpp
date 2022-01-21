package com.scapatech.utils.vi;

public class VariableGroup
{
	private String name;
	private String description;
	
	private String groupId;
	private String parentGroupId;
	
	public VariableGroup()
	{
	}
	
	public VariableGroup(String name, String description, String parentGroupId, String groupId)
	{
		this.name = name;
		this.description = description;
		this.groupId = groupId;
		this.parentGroupId = parentGroupId;		
	}
		
	public String getDescription() 
	{
		return description;
	}
	
	public void setDescription(String description) 
	{
		this.description = description;
	}
	
	public String getParentGroupId()
	{
		return parentGroupId;
	}
	
	public void setParentGroupId(String parentGroupId)
	{
		this.parentGroupId = parentGroupId;
	}
	
	public String getGroupId() 
	{
		return groupId;
	}
	
	public void setGroupId(String groupId) 
	{
		this.groupId = groupId;
	}
	
	public String getName() 
	{
		return name;
	}
	
	public void setName(String name) 
	{
		this.name = name;
	}
	
	public String toString()
	{
		StringBuffer buffer = new StringBuffer();		
		buffer.append(name+" (groupId: "+groupId+" parentGroupId: "+parentGroupId+")");		
		return buffer.toString();
	}
	
	public Object clone()
	{
	    return new VariableGroup(getName(), getDescription(), getParentGroupId(), getGroupId());
	}
	
	public boolean equals(Object o)
	{
		if (o instanceof VariableGroup) {
			VariableGroup vg = (VariableGroup)o;
			if (groupId == null) {
				if (vg.getGroupId() == null) {
					return true;
				}
			} else {
				if (vg.getGroupId() != null) {
					return groupId.equals(vg.getGroupId());
				}
			}
		}
		return false;
	}
	
}
