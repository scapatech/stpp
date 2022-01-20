package com.scapatech.controller.testcontroller;

import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.japi.ScapaJapiTestControllerComponent;
import com.scapatech.utils.logger.Logger;

public class OneUserOnceRunner implements Runnable
{
	Logger logger;
	ScapaJapiTestController testController;
	String testName;
	String methodDesc;
	
	public OneUserOnceRunner(Logger logger, String methodDesc, /*ScapaJapiController controller,*/ ScapaJapiTestController testController, String testName)
	{
		this.logger = logger;
		this.methodDesc = methodDesc;
		this.testController = testController;
		this.testName = testName;
	}
	
	public void run()
	{
		if (testController != null)
		{
    		try
    		{
    			testController.waitForTestInitialisation();

				//testController.setLogLevel(5);
				
    			ScapaJapiTestControllerComponent testComponent = testController.getTestComponent(testName);
				
				if (testComponent.getDriveByConcurrency())
					testComponent.setDriveByConcurrency(false);

				testComponent.setDrivingPeriod(600000);				// Set driving period to 10 mins (this should launch 1 user immediately, but not launch another for 10 mins)	
				Thread.sleep(1000);									// Little sleep to try to make sure the engine variable update takes
				testComponent.setDrivingPeriod(Integer.MAX_VALUE);	// Set driving period back to max int (off effectively)
			
				//testComponent.awaitMeasurement("", "iterations", "cnt", 0, 1, true, 0);
				
				while (testComponent.getLatestIterations("") == 0)	// Wait till our 1 user has completed before stopping the test
					Thread.sleep(1000);
				
				testController.stopTest();
				testController.waitForTestFinalisation();
    		}
    		catch(Exception e)
    		{
    			logger.error(methodDesc + "::" + getClass().getSimpleName(), "Unexpected " + e.getClass().getSimpleName() + " running 'run one user once' test", e);
    		}
    		
    		if (testController != null)
    			try{testController.destroy();testController=null;}catch(Throwable ignore){}
		}
	}
}
