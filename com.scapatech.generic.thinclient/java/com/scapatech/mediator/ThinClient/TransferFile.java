package com.scapatech.mediator.ThinClient;

public class TransferFile
{
	public String remotePath;

	public boolean pull, push;

	public String localPath;

	public TransferFile(String remotePath)
	{
		this.remotePath = remotePath;
		localPath = remotePath;
	}

	public TransferFile(String remotePath, boolean pull, boolean push,
			String localPath)
	{
		this.remotePath = remotePath;
		this.localPath = localPath;
		this.pull = pull;
		this.push = push;
	}
}
