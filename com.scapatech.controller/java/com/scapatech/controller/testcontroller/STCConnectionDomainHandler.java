package com.scapatech.controller.testcontroller;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import com.scapatech.controller.SCException;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.utils.logger.Logger;

public abstract class STCConnectionDomainHandler
{
	STCConnection connection;
	
	public STCConnectionDomainHandler(STCConnection connection)
	{
		this.connection = connection;
	}
	
	public abstract boolean processClientRequest(String methodDesc, short requestId) throws IOException, SCException;
	
    public STCEventCoordinator eventCoordinator()
    {
    	return connection.eventCoordinator();
    }
    
    public STCTest test()
    {
    	return eventCoordinator().getTest();
    }
    
    public EngineConnector engineConnector()
    {
    	return eventCoordinator().getEngineConnector();
    }
    
    public Logger logger()
    {
    	return connection.logger();
    }
    
    public Socket socket()
    {
    	return connection.socket();
    }
    public DataInputStream in()
    {
    	return connection.in();
    }
    
    public DataOutputStream out()
    {
    	return connection.out();
    }

    public void stop()
    {
    	connection.stop();
    }
}
