package com.scapatech.utils;


/**
 * Facilitates the execution of an external process from within java land
 */
public class ScapaAsyncProcess extends java.lang.Thread {
	
	static ThreadGroup group = new ThreadGroup("Scapa Async Processes");
	
	ScapaProcess process;
	public ScapaAsyncProcess(ScapaProcess process) {
		super(group,"ScapaAsyncProcess:process");
		this.process = process;

//		setName("ScapaAsyncProcess:process");
	}
	
	public void run() {
		try {
			process.run(ScapaProcess.SYNC_MODE_LAUNCH);
			
			if (process.getReturnCode() != 0)
			{
				System.err.println(process.getArgsString() + " returned non-zero exit code: " + process.getReturnCode());
				System.err.println(process.getOutput());
				System.err.println(process.getError());
			}
		} catch (ScapaProcessException e) {
			e.printStackTrace();
			System.err.println(process.getOutput());
			System.err.println(process.getError());
		} catch (Throwable t) {
			t.printStackTrace();
			System.err.println(process.getOutput());
			System.err.println(process.getError());
		}
	}
}