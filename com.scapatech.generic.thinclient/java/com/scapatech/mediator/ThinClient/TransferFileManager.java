package com.scapatech.mediator.ThinClient;

import java.util.ArrayList;

public class TransferFileManager
{
	boolean isUsingClientObject;

	String clientObjectPath = "";
	String protocolType = "ICA";
	String scapaPath = "c:\\program files\\scapa platform";
	String user = "";
	String password = "";
	String domain = "";
	boolean isUsingExtraKeystrokes;
	String extraKeystrokes = "";
	String keystrokesDelay = "10000";
/*manualClient* /
	boolean isUsingManualClient = false;
	String manualClient = "";
*/
	ArrayList transferFiles = new ArrayList();
	ArrayList machines = new ArrayList();

	public void readTask(ThinClientTaskCreator task)
	{
		setUsingParametersFile(task.isFileTransferUsingParametersFile());
		setParametersFile(task.getFileTransferParametersFile());
		setProtocol(task.getFileTransferProtocol());
		setServerInstallation(task.getFileTransferServerInstallation());
		setUsername(task.getFileTransferUsername());
		setPassword(task.getFileTransferPassword());
		setDomain(task.getFileTransferDomain());
		//setUsingExtraKeystrokes(task.getFileTransferUsingExtraKeystrokes());
		setExtraKeystrokes(task.getFileTransferExtraKeystrokes());
		setKeystrokesDelay(task.getFileTransferKeystrokesDelay());
/*manualClient*/
//		setManualClient(task.getFileTransferManualClient());

		// Files for Transfer
		String[] remotefiles = task.getFileTransferRemoteFileNameArray();
		String[] pushfiles = task.getFileTransferPushArray();
		String[] pullfiles = task.getFileTransferPullArray();
		String[] localfiles = task.getFileTransferLocalFileNameArray();

		for (int i = 0; i < remotefiles.length; i++)
		{
			addTransferFile(remotefiles[i], pullfiles[i].equals("true"), pushfiles[i].equals("true"), localfiles[i]);
		}

		addFile(task.getExecutablePath());
		addFile(task.getScriptPath());
		addFile(task.getInitializePath());

		for (int i = 0; i < task.getSupportFilePaths().length; i++)
		{
			addFile(task.getSupportFilePaths()[i]);
		}

		// SDM and SUT Machines
		String[] machineNames = task.getFileTransferMachinesArray();
		String[] suts = task.getFileTransferSUTArray();
		String[] sdms = task.getFileTransferSDMArray();

		for (int i = 0; i < machineNames.length; i++)
		{
			machines.add(new TransferMachine(machineNames[i], (new Boolean(suts[i])).booleanValue(), (new Boolean(sdms[i])).booleanValue()));
		}
	}

	public void writeTask(ThinClientTaskCreator task)
	{
		task.setFileTransferUsingParametersFile(isUsingClientObject);
		task.setFileTransferParametersFile(clientObjectPath);
		task.setFileTransferProtocol(protocolType);
		task.setFileTransferServerInstallation(scapaPath);
		task.setFileTransferUsername(user);
		task.setFileTransferPassword(password);
		task.setFileTransferDomain(domain);
		//task.setFileTransferUsingExtraKeystrokes(isUsingExtraKeystrokes);
		task.setFileTransferExtraKeystrokes(extraKeystrokes);
		task.setFileTransferKeystrokesDelay(keystrokesDelay);
/*manualClient*/
//		task.setFileTransferManualClient(manualClient);

		task.getFileTransferMachinesArray();
		task.getFileTransferSDMArray();
		task.getFileTransferSUTArray();

		task.setFileTransferRemoteFileNameArray(getRemotePaths());
		task.setFileTransferPushArray(getPushes());
		task.setFileTransferPullArray(getPulls());
		task.setFileTransferLocalFileNameArray(getLocalPaths());
		
		String[] machineNames = new String[machines.size()];
		String[] suts = new String[machines.size()];
		String[] sdms = new String[machines.size()];

		for (int i = 0; i < machineNames.length; i++)
		{
			TransferMachine machine = (TransferMachine)machines.get(i);
			machineNames[i] = machine.name;
			suts[i] = Boolean.toString(machine.sut);
			sdms[i] = Boolean.toString(machine.sdm);
		}
		
		task.setFileTransferMachinesArray(machineNames);
		task.setFileTransferSUTArray(suts);
		task.setFileTransferSDMArray(sdms);
	}
	
	public ArrayList getTransferFiles()
	{
		return transferFiles;
	}
	
	public boolean addFile(String file)
	{
		return addTransferFile(file, false, false, file);
	}

	public void addTransferFile(String name)
	{
		addTransferFile(name, false, false, name);
	}
	
	public void addTransferFile(TransferFile tf)
	{
		addTransferFile(tf.remotePath, tf.pull, tf.push, tf.localPath);
	}

	public boolean addTransferFile(String remoteFile, boolean pull,
			boolean push, String localFile)
	{
		if (remoteFile.compareTo("") == 0 && localFile.compareTo("") == 0)
				return false;

		for (int i = 0; i < transferFiles.size(); i++)
			if (remoteFile
					.equals(((TransferFile) transferFiles.get(i)).remotePath))
					return false;

		transferFiles.add(new TransferFile(remoteFile, pull, push, localFile));
		return true;
	}

	public void removeTransferFile(TransferFile tf)
	{
		if (transferFiles.indexOf(tf) >= 0) transferFiles.remove(tf);
	}

	public String[] getRemotePaths()
	{
		String[] remotePaths = new String[transferFiles.size()];

		for (int i = 0; i < remotePaths.length; i++)
		{
			remotePaths[i] = ((TransferFile) transferFiles.get(i)).remotePath;
		}

		return remotePaths;
	}

	public String[] getLocalPaths()
	{
		String[] localPaths = new String[transferFiles.size()];

		for (int i = 0; i < localPaths.length; i++)
		{
			localPaths[i] = ((TransferFile) transferFiles.get(i)).localPath;
		}

		return localPaths;
	}

	public String[] getPulls()
	{
		String[] pulls = new String[transferFiles.size()];

		for (int i = 0; i < pulls.length; i++)
		{
			pulls[i] = (new Boolean(((TransferFile) transferFiles.get(i)).pull)).toString();
		}

		return pulls;
	}
	
	public String[] getPushes()
	{
		String[] pushes = new String[transferFiles.size()];

		for (int i = 0; i < pushes.length; i++)
		{
			pushes[i] = (new Boolean(((TransferFile) transferFiles.get(i)).push)).toString();
		}

		return pushes;
	}
	
	public ArrayList getPullFiles()
	{		
		ArrayList pullFiles = new ArrayList();
		
		for (int i = 0; i < transferFiles.size(); i++)
		{
			if(((TransferFile) transferFiles.get(i)).pull)
			{
				pullFiles.add(((TransferFile) transferFiles.get(i)).remotePath);
				pullFiles.add(((TransferFile) transferFiles.get(i)).localPath);
			}
		}

		return pullFiles;
	}
	
	public ArrayList getPushFiles()
	{
		ArrayList pushFiles = new ArrayList();
		
		for (int i = 0; i < transferFiles.size(); i++)
		{
			if(((TransferFile) transferFiles.get(i)).push)
			{
				pushFiles.add(((TransferFile) transferFiles.get(i)).remotePath);
				pushFiles.add(((TransferFile) transferFiles.get(i)).localPath);
			}
		}
		
		return pushFiles;
	}
	
	public boolean isMachineNameUsed(String name, TransferMachine exempt)
	{
		for (int i=0; i<getMachines().size(); i++)
		{
			if (getMachines().get(i) != exempt)
			{
				if (((TransferMachine)getMachines().get(i)).name.equals(name)) return true;
			}
		}
		return false;
	}

	public boolean isRemoteFilePathUsed(String path, TransferFile exempt)
	{
		for (int i=0; i<this.getTransferFiles().size(); i++)
		{
			if (getTransferFiles().get(i) != exempt)
			{
				if (((TransferFile)getTransferFiles().get(i)).remotePath.equals(path)) return true;
			}
		}
		return false;
	}

	public ArrayList getMachines()
	{
		return machines;
	}
	
	public void addTransferMachine(String name)
	{
		machines.add(new TransferMachine(name));
	}
	
	public void addTransferMachine(TransferMachine tm)
	{
		machines.add(tm);
	}

	public void removeTransferMachine(TransferMachine tm)
	{
		if (machines.indexOf(tm) >= 0) machines.remove(tm);
	}
	
	public void setSDM(TransferMachine machine)
	{
		for (int i=0; i<machines.size(); i++)
		{
			TransferMachine tm = (TransferMachine)machines.get(i);
			
			tm.sdm = (tm == machine);
		}
	}
	
	public String getSDM()
	{
		for (int i=0; i<machines.size(); i++)
		{
			TransferMachine tm = (TransferMachine)machines.get(i);
			if (tm.sdm)
				return tm.name;
		}
		return "";
	}
	
	public ArrayList getSUTmachines()
	{
		ArrayList SUTmachines = new ArrayList();
		
		for (int i = 0; i < machines.size(); i++)
		{
			TransferMachine tm = (TransferMachine)machines.get(i);
		
			if(tm.sut)
			{
				SUTmachines.add(tm.name);
			}
		}
		return SUTmachines;
	}
	
	public void setUsingParametersFile(boolean b)
	{
		isUsingClientObject = b;
	}

	public boolean isUsingParametersFile()
	{
		return isUsingClientObject;
	}

	public void setParametersFile(String file)
	{
		clientObjectPath = file;
	}

	public String getParametersFile()
	{
		return clientObjectPath;
	}

	public void setProtocol(String protocol)
	{
		protocolType = protocol;
	}

	public String getProtocol()
	{
		return protocolType;
	}

	public void setServerInstallation(String serverInstall)
	{
		scapaPath = serverInstall;
	}

	public String getServerInstallation()
	{
		return scapaPath;
	}

	public void setUsername(String username)
	{
		user = username;
	}

	public String getUsername()
	{
		return user;
	}

	public void setPassword(String password)
	{
		this.password = password;
	}

	public String getPassword()
	{
		return password;
	}

	public void setDomain(String domain)
	{
		this.domain = domain;
	}

	public String getDomain()
	{
		return domain;
	}

	public void setUsingExtraKeystrokes(boolean b)
	{
		isUsingExtraKeystrokes = b;
	}

	public boolean isUsingExtraKeystrokes()
	{
		return isUsingExtraKeystrokes;
	}

	public void setExtraKeystrokes(String extraKeystrokes)
	{
		this.extraKeystrokes = extraKeystrokes;
	}

	public String getExtraKeystrokes()
	{
		return extraKeystrokes;
	}

	public void setKeystrokesDelay(String delay)
	{
		this.keystrokesDelay = delay;
	}

	public String getKeystrokesDelay()
	{
		return keystrokesDelay;
	}
	
	/*manualClient* /
	public void setUsingManualClient(boolean b)
	{
	    isUsingManualClient = b;
	}
	
	public boolean isUsingManualClient()
	{
	    return isUsingManualClient;
	}
	
	public void setManualClient(String manualClient)
	{
	    this.manualClient = manualClient;
	}
	
	public String getManualClient()
	{
	    return manualClient;
	}
*/
}