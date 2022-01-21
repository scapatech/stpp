package com.scapatech.testeditor.widgets.controllers;

import java.util.Hashtable;

import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;

public class MediatorsCache
{
	Hashtable<String, ConnectorMediators> connectors = new Hashtable<String, ConnectorMediators>();
	
	private ConnectorMediators getConnectorMediators(String connectorId)
	{
		ConnectorMediators connectorMediators = connectors.get(connectorId);
		
		if (connectorMediators == null)
			connectorMediators = new ConnectorMediators();	// Create an empty one (should never be necessary)

		return connectorMediators;
	}
	
	private ConnectorMediators getConnectorMediators(ScapaJapiController controller, String connectorId) throws ScapaJapiException
	{
		ConnectorMediators connectorMediators = connectors.get(connectorId);
		
		if (connectorMediators == null)
			connectors.put(connectorId, connectorMediators = new ConnectorMediators(controller, connectorId));

		return connectorMediators;
	}
	
	public void populate(ScapaJapiController controller) throws ScapaJapiException
	{
		String [] connectors = controller.getConnectors();
		
		for (int i=0; i<connectors.length; i++)
			add(controller, connectors[i]);
	}
	
	public void add(ScapaJapiController controller, String connectorId) throws ScapaJapiException
	{
		getConnectorMediators(controller, connectorId);
	}
	
	public String[] getCollators(String connectorId)
	{
		return getConnectorMediators(connectorId).getCollators();
	}
	
	public String[] getMediators(String connectorId)
	{
		return getConnectorMediators(connectorId).getMediators();
	}
	
	public String getCollatorName(String connectorId, String collatorId) throws ScapaJapiException
	{
		return getConnectorMediators(connectorId).getCollatorName(collatorId);
	}

	public String getCollatorDesc(String connectorId, String collatorId) throws ScapaJapiException
	{
		return getConnectorMediators(connectorId).getCollatorDesc(collatorId);
	}

	public String getMediatorName(String connectorId, String mediatorId) throws ScapaJapiException
	{
		return getConnectorMediators(connectorId).getMediatorName(mediatorId);
	}

	public String getMediatorDesc(String connectorId, String mediatorId) throws ScapaJapiException
	{
		return getConnectorMediators(connectorId).getMediatorDesc(mediatorId);
	}
	
	public void clear()
	{
		connectors.clear();
	}

	class ConnectorMediators
	{
		Hashtable<String, Mediator> collators = new Hashtable<String, Mediator>();
		Hashtable<String, Mediator> mediators = new Hashtable<String, Mediator>();
		
		public ConnectorMediators(ScapaJapiController controller, String connectorId) throws ScapaJapiException
		{
			String mediatorId;
			String [] mediatorIds = controller.getCollators(connectorId);
			
			for (int i=0; i<mediatorIds.length; i++)
				collators.put(mediatorId = mediatorIds[i], new Mediator(controller.getMediatorName(connectorId, mediatorId), controller.getMediatorDescription(connectorId, mediatorId)));
			
			mediatorIds = controller.getMediators(connectorId);

			for (int i=0; i<mediatorIds.length; i++)
				mediators.put(mediatorId = mediatorIds[i], new Mediator(controller.getMediatorName(connectorId, mediatorId), controller.getMediatorDescription(connectorId, mediatorId)));
		}
		
		public ConnectorMediators()
		{
			// Constructs an empty one
		}
		
		class Mediator
		{
			String name, desc;
			public Mediator(String name, String desc)
			{
				this.name = name;
				this.desc = desc;
			}
		}

		public String [] getCollators()
		{
			return collators.keySet().toArray(new String[collators.size()]);
		}
		
		public String [] getMediators()
		{
			return mediators.keySet().toArray(new String[mediators.size()]);
		}

		public String getCollatorName(String collatorId) throws ScapaJapiException
		{
			if (collators.containsKey(collatorId))
				return collators.get(collatorId).name;
			else
				throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Cannot find name for Collator '" + collatorId + "'");
		}

		public String getCollatorDesc(String collatorId) throws ScapaJapiException
		{
			if (collators.containsKey(collatorId))
				return collators.get(collatorId).desc;
			else
				throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Cannot find description for Collator '" + collatorId + "'");
		}

		public String getMediatorName(String mediatorId) throws ScapaJapiException
		{
			if (mediators.containsKey(mediatorId))
				return mediators.get(mediatorId).name;
			else
				throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Cannot find name for Mediator '" + mediatorId + "'");
		}

		public String getMediatorDesc(String mediatorId) throws ScapaJapiException
		{
			if (mediators.containsKey(mediatorId))
				return mediators.get(mediatorId).desc;
			else
				throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Cannot find description for Mediator '" + mediatorId + "'");
		}
	}
}
