package com.scapatech.testeditor.widgets.controllers;

import java.io.IOException;
import java.io.LineNumberReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.MultiStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.SubMonitor;
import org.eclipse.core.runtime.jobs.Job;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;

public 	class RunProjectJob extends Job
{
	CtmProject project;

	public RunProjectJob(CtmProject provider)
	{
		super("Run Test - " + provider.getDescription());
		
		this.project = provider;
		
		setUser(true);
	}

	protected IStatus run(IProgressMonitor monitor)
	{
		IStatus status = Status.OK_STATUS;
		String msg = "Running";
		
		monitor = SubMonitor.convert(monitor);
		
		String testName = project.getName();
		if (testName.indexOf(".") > 0)
			testName = testName.substring(0, testName.lastIndexOf("."));
		
		ScapaJapiTestController testController = null;		
		
		try
		{
			int work = 0;
			
			monitor.beginTask(msg, 100);
			
			//project.scapaapi().setLogLevel(4);
			
			int inc = 5;
			msg = testName + " - Create TestController";
 			monitor.setTaskName(msg);
 			testController = project.getScapaJapiController().testControllerCreateInProc();
			monitor.worked(inc);
			work += inc;
			
			inc = 5;
			msg = testName + " - Configure TestController";
 			monitor.setTaskName(msg);
 			testController.configureFromSTPPDB(project.getCTMRootFolder().getName() + "\\" + project.getSpecialFolderRelativePath(), false);
			monitor.worked(inc);
			work += inc;
			
			inc = 5;
			msg = testName + " - Start Test (Scapa5 stylee)";
 			monitor.setTaskName(msg);
			testController.startStppdbTest();
			monitor.worked(inc);
			work += inc;

			/*
			inc = 5;
			msg = testName + " - Start Test";
 			monitor.setTaskName(msg);
			testController.startTest();
			monitor.worked(inc);
			work += inc;
			
			inc = 5;
			msg = testName + " - Initialise Test";
 			monitor.setTaskName(msg);
			testController.waitForTestInitialisation();
			monitor.worked(inc);
			work += inc;

 			inc = 75;
			msg = testName + " - Run one user once";
 			monitor.setTaskName(msg);
 			TestComponent tc = testController.getTestComponent(project.getFileBaseName());
			tc.setConcurrencyUserRampPeriod(5000);
			tc.setSimulatedWaitTime(2500);
			tc.setDrivingConcurrency(1);
			Thread.sleep(1500);
			testController.stopTest();
			testController.waitForTestFinalisation();
			monitor.worked(inc);
			work += inc;
			*/
			
			inc = 5;
			msg = testName + " - Destroy TestController";
 			monitor.setTaskName(msg);
			testController.destroy();
			monitor.worked(inc);
			work += inc;
			
			monitor.worked(100 - work);
			
			//project.scapaapi().setLogLevel(0);
		}
		catch (Throwable t)
		{
			if (testController != null)
				try
				{
					testController.destroy();
					project.scapaapi().setLogLevel(0);
				}
				catch (ScapaJapiException ignore){}
			
			StringWriter stringWriter = new StringWriter();
			t.printStackTrace(new PrintWriter(stringWriter, true));
			
			LineNumberReader reader = new LineNumberReader(new StringReader(stringWriter.getBuffer().toString()));
			
			try
			{
				String statusMsg = msg;
				if (t.getMessage() != null)
					if (t.getMessage().trim().length() > 0)
						statusMsg += " (" + t.getMessage() + ")";
				status = new MultiStatus(TestEditorPlugin.getDefault().getBundle().getSymbolicName(), Status.ERROR, "Problem: " + statusMsg, null);
				((MultiStatus)status).add(new Status(Status.ERROR, TestEditorPlugin.getDefault().getBundle().getSymbolicName(), Status.ERROR, "", null));
				String line = reader.readLine();
				while (line != null)
				{
					((MultiStatus)status).add(new Status(Status.ERROR, TestEditorPlugin.getDefault().getBundle().getSymbolicName(), Status.ERROR, line, null));
					line = reader.readLine();
				}
				((MultiStatus)status).add(new Status(Status.ERROR, TestEditorPlugin.getDefault().getBundle().getSymbolicName(), Status.ERROR, "", null));
				
			}
			catch (IOException ioe){}
		}
		
		monitor.done();
		
		return status;
	}
}
