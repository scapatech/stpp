package com.scapatech.japi;


public class ScapaJapiControllerCommandExecution 
{
	private static final int DEFAULT_EXIT_CODE_VALIDATOR = -1;
	
	private ScapaJapiController controller;
	private String command = "";
	private String workingDir = "";
	private String output = "";
	private int exitCodeValidator = DEFAULT_EXIT_CODE_VALIDATOR;
	private int exitCode;
	
	private native int jniControllerSynchExecCommand() throws ScapaJapiException;
	
	protected ScapaJapiControllerCommandExecution(ScapaJapiController controller, String command) throws ScapaJapiException
	{
		this(controller, command, "");
	}
	
	protected ScapaJapiControllerCommandExecution(ScapaJapiController controller, String command, int exitCodeValidator) throws ScapaJapiException
	{
		this(controller, command, "", exitCodeValidator);
	}
	
	protected ScapaJapiControllerCommandExecution(ScapaJapiController controller, String command, String workingDir) throws ScapaJapiException
	{
		this(controller, command, workingDir, DEFAULT_EXIT_CODE_VALIDATOR);
	}
	
	protected ScapaJapiControllerCommandExecution(ScapaJapiController controller, String command, String workingDir, int exitCodeValidator) throws ScapaJapiException
	{
		this.controller = controller;
		
		this.command = command;
		this.workingDir = workingDir;
		this.exitCodeValidator = exitCodeValidator;
		
		jniControllerSynchExecCommand();
	}
	
	private int getControllerID()
	{
		return controller.getID();
	}
	
	private void setCommandExitCode(int exitCode)
	{
		this.exitCode = exitCode;
	}
	
	private void setCommandOutput(String output)
	{
		this.output = output;
	}
	

	
	public String getCommand()
	{
		return command != null ? command : "";
	}
	
	public String getCommandWorkingDir()
	{
		return workingDir != null ? workingDir : "";
	}
	
	public int getCommandExitCodeValidator()
	{
		return exitCodeValidator;
	}
	
	public int getCommandExitCode()
	{
		return exitCode;
	}
	
	public String getCommandOutput()
	{
		return output;
	}
}
