/*
 * Created on 22-Sep-2011
 */
package com.scapatech.engine.connector;

import com.scapatech.engine.program.Program;
import com.scapatech.utils.ScapaProgressListener;

/**
 * @author Neil Sanderson
 */
public interface EngineInterface 
{
	public void setProject(String project) throws EngineException;
	
    public void setLassie(String lassie) throws EngineException;
    
    public void setLassieString(String lassie) throws EngineException;
    
    public void setTheProgram(Program program) throws EngineException;
    
    public void setHostName(String hostName) throws EngineException;

    public void setListenerPortNumber(int portNumber) throws EngineException;
    
    public void addNotificationListener(NotificationListener listener) throws EngineException;

    public void createEngineInstance() throws ListenerException, EngineException;
    
    public void requestConfigure() throws EngineException;
    
    public void programStart() throws EngineException;
    
    public void spawnAttach(int id) throws EngineException;

    public void spawnDetach(int id) throws EngineException;
    
    public void agentAttach(int id) throws EngineException;
    
    public void agentDetach(int id) throws EngineException;

    public void variableAttach(int id) throws EngineException;
    
    public void variableDetach(int id) throws EngineException;

    public void semaphoreAttach(int id) throws EngineException;

    public void semaphoreDetach(int id) throws EngineException;

    public void variableStore(int id, byte value) throws EngineException;
    
    public void variableStore(int id, short value) throws EngineException;
    
    public void variableStore(int id, int value) throws EngineException;
    
    public void variableStore(int id, long value) throws EngineException;
    
    public void variableStore(int id, float value) throws EngineException;
    
    public void variableStore(int id, double value) throws EngineException;
    
    public void variableStore(int id, String value) throws EngineException;
    
    public void programAbort() throws EngineException;

    public void programExits() throws EngineException;

    public void programFinish(ScapaProgressListener listener) throws EngineException;
    
    public void destroyEngineInstance() throws EngineException;
    
    public void abort() throws EngineException;
    
    public void disconnect() throws EngineException;
    
    public void autoTerminate(boolean abort, long delay) throws EngineException;
    
    public void reconnect(NotificationListener listener) throws EngineException;
    
    public void cleanup();
}
