package com.scapatech.ui.properties.source;

import com.scapatech.choreography.dataservice.api.Descriptor;

public interface IPropertiesCallback
{	
	public void updateDescriptor(Descriptor descriptor);
	public void update(IPropertiesView sourceView);
}
