package com.scapatech.testbench.views.testbench;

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

import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.japi.ScapaJapiTestControllerComponent;
import com.scapatech.testbench.TestbenchPlugin;
import com.scapatech.testbench.model.TestbenchFileProvider;
import com.scapatech.utils.HexData;
import com.scapatech.utils.document.DocumentHelper;

public 	class RunTestJob extends Job
{
	TestbenchFileProvider provider;
	
	public RunTestJob(TestbenchFileProvider provider)
	{
		super("Run Test - " + provider.getDescription());
		
		this.provider = provider;
		
		setUser(true);
	}

	protected IStatus run(IProgressMonitor monitor)
	{
		IStatus status = Status.OK_STATUS;
		//long startTime = System.currentTimeMillis();
		String msg = "Running";
		
		monitor = SubMonitor.convert(monitor);
		
		String testName = provider.getShortDescription();
		if (testName.indexOf(".")>0)
			testName = testName.substring(0, testName.lastIndexOf("."));
		
		try
		{
			int work = 0;
			
			monitor.beginTask(msg, 100);
			
			msg = testName + " - Open Test model";
 			monitor.setTaskName(msg);
			
			//TestbenchTask task = provider.getModel();
			
			monitor.worked(1);
			work++;
			
			String host = "localhost";	//task.getUIProperty(TestbenchTask.CONTROLLER_HOST_STDPROP).getValueAsString();
			int port = SCProtocol.SC_DEFAULT_PORT; //((UIIntegerProperty)task.getUIProperty(TestbenchTask.CONTROLLER_PORT_STDPROP)).getValue();
			
			msg = testName + " - Connect to Scapa Controller on " + host + ":" + port;
 			monitor.setTaskName(msg);

			ScapaJapi japi = new ScapaJapi();
			//japi.setLogLevel(4);
			ScapaJapiController controller = japi.controllerConnect(host, port);
			
			monitor.worked(1);
			work++;
			
			msg = testName + " - Create TestController on " + host;
 			monitor.setTaskName(msg);

			ScapaJapiTestController test = controller.testControllerCreate();
			
			monitor.worked(1);
			work++;
			
			//test.configureDistribution("badger", "localhost");
			
			/*
			String name = provider.getFile().getName();
			if (name.indexOf(".") > 0)
				name = name.substring(0, name.lastIndexOf("."));
			*/
			
			msg = testName + " - Create TestComponent";
 			monitor.setTaskName(msg);

 			String tcStr = HexData.stringToHexString(new DocumentHelper().convertDocumentToStringNoDTD(provider.getModel().getDomElement().getOwnerDocument()));
 			
 			//TestComponent tc = test.configureAddTestComponent(name, provider.getFile().getAbsolutePath());
 			ScapaJapiTestControllerComponent tc = test.configureAddTestComponent(testName, tcStr);
			tc.configureSimulatedWaitTime(provider.getModel().getExecute().getTotalWaitTime());
			
			monitor.worked(1);
			work++;
			
			msg = testName + " - Initialise Test";
 			monitor.setTaskName(msg);

			test.startTest();
			
			monitor.worked(1);
			work++;
			
			test.waitForTestInitialisation();
			
			monitor.worked(10);
			work+= 10;
			
			msg = testName + " - Run Test";
 			monitor.setTaskName(msg);

			tc.setConcurrencyUserRampPeriod(5000);
			tc.setDrivingConcurrency(1);
			
			Thread.sleep(1000);
			
			monitor.worked(20);
			work+=20;
			
			msg = testName + " - Wait for Test completion";
 			monitor.setTaskName(msg);

			test.stopTest();
			
			// Problem here - need to fix api so that waitForTestFinalisation can be called immediately after stopTest.
			//Thread.sleep(5000);
			
			//monitor.worked(5);
			//work+=5;
			
			test.waitForTestFinalisation();
			
			monitor.worked(10);
			work+=10;
			
			msg = testName + " - Clean up";
 			monitor.setTaskName(msg);

			test.destroy();
			
			monitor.worked(100 - work);
			
			controller.disconnect();
		}
		catch (Throwable t)
		{
			StringWriter stringWriter = new StringWriter();
			t.printStackTrace(new PrintWriter(stringWriter, true));
			
			LineNumberReader reader = new LineNumberReader(new StringReader(stringWriter.getBuffer().toString()));
			
			try
			{
				String statusMsg = msg;
				if (t.getMessage() != null)
					if (t.getMessage().trim().length() > 0)
						statusMsg += " (" + t.getMessage() + ")";
				status = new MultiStatus(TestbenchPlugin.getDefault().getBundle().getSymbolicName(), Status.ERROR, "Problem: " + statusMsg, null);
				((MultiStatus)status).add(new Status(Status.ERROR, TestbenchPlugin.getDefault().getBundle().getSymbolicName(), Status.ERROR, "", null));
				String line = reader.readLine();
				while (line != null)
				{
					((MultiStatus)status).add(new Status(Status.ERROR, TestbenchPlugin.getDefault().getBundle().getSymbolicName(), Status.ERROR, line, null));
					line = reader.readLine();
				}
				((MultiStatus)status).add(new Status(Status.ERROR, TestbenchPlugin.getDefault().getBundle().getSymbolicName(), Status.ERROR, "", null));
				
			}
			catch (IOException ioe){}
		}
		
		monitor.done();
		
		return status;
	}
}
