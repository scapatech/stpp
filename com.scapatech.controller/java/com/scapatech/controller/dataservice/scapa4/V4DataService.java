package com.scapatech.controller.dataservice.scapa4;

import org.eclipse.stp.b2j.core.jengine.internal.core.bpel.WSEndpointReference;

import com.scapatech.choreography.dataservice.api.DataPoint;
import com.scapatech.choreography.dataservice.api.DataPoints;
import com.scapatech.choreography.dataservice.api.DataServiceUtils;
import com.scapatech.choreography.dataservice.api.ReadableDataService;
import com.scapatech.choreography.dataservice.api.WriteableDataService;
import com.scapatech.choreography.impl.soap.SoapDataService;

public class V4DataService
{
	ReadableDataService reader;
	WriteableDataService writer;

	public V4DataService(String address)
	{
		reader = new SoapDataService(new WSEndpointReference(address));
		writer = reader;
	}
	
	public void write(String descriptor, long timeStamp, double value)
	{
		DataPoints dps = new DataPoints();
		dps.dataPoint = new DataPoint[]{DataServiceUtils.newDataPoint(descriptor, timeStamp, value)};
		try
		{
			writer.writeDataPoints(dps);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
}