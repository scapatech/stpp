package com.scapatech.mediator.ThinClient;

public class TransferMachine
{
	public String name;

	public boolean sut, sdm, verified;

	public TransferMachine(String name)
	{
		this.name = name;
	}
	
	public TransferMachine(String name, boolean sut, boolean sdm)
	{
		this.name = name;
		this.sut = sut;
		this.sdm = sdm;
	}
}
