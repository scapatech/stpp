import java.io.File;

import javax.swing.JOptionPane;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.japi.ScapaJapiTestControllerComponent;
import com.scapatech.japi.ScapaJapiTestController;

public class ScapaJApi_Ex1
{
	public static final String DESCRIBE_ME = "Scapa JAPI (Ex1)";
	
	public static void main(String[] args)
	{
		boolean success = false;
		
		try
		{
			// Customise these variables to match your Scapa Controller environment and test definition (ptd) file, and TestComponent name
			String	controllerHost 	= "localhost";
			int 	controllerPort 	= 10232;
			String 	ptdFile 		= "c:\\temp\\exports\\simple.ptd";
			String 	taskName 		= "Empty";
			int logLevel 			= ScapaJapi.LOG_LEVEL_DEBUG;
			
			// Create a Scapa JAPI object
			ScapaJapi scapajapi = new ScapaJapi();
			
			// Set internal logging within the Scapa API 
			scapajapi.setLogLevel(logLevel);
			logMsg("Scapa API log level set to " + scapajapi.getLogLevel());
			
			// Create a new persistent connection to a Scapa Controller
			ScapaJapiController controller = scapajapi.controllerConnect(controllerHost, controllerPort);
			logMsg("Connected to Scapa Controller (ID:" + controller.getID() + ")");
			
			// Get and display the Scapa Controller's workspace directory
			String workspace = controller.getWorkspace();
			logMsg("Scapa Controller (ID:" + controller.getID() + ") - Workspace:'" + workspace + "'");

			try
			{
				// Create a persistent connection to a new TestController
				ScapaJapiTestController testController = controller.testControllerCreate();
				logMsg("Created a new Test Controller (ID:" + testController.getID() + ")");
	
				try
				{
					// Configure the TestController from a PTD file
					testController.configureFromPTD(new File(ptdFile));
					logMsg("Configured Test Controller (ID:" + testController.getID() + ") from ptd file: '" + ptdFile + "'");
					
					// Create a persistent connection to a named Test Component within the configured Test Controller
					ScapaJapiTestControllerComponent testComponent = testController.getTestComponent(taskName);
					logMsg("Connected to Test Component '" + taskName + "' (ID:" + testComponent.getID() + ")");
		
					// Start Test
					testController.startTest();
					logMsg("Test Controller (ID:" + testController.getID() + ") - Test Started! Waiting for test initialisation to complete...");
					
					// Wait for test initialisation to finish
					testController.waitForTestInitialisation();
					logMsg("Test Controller (ID:" + testController.getID() + ") - Test Initalised!");
					
					// Get the path to the results database for this test execution
					String resultsDB = testController.getResultsDatabasePath();
					logMsg("TestController ID:" + testController.getID() + " - Results Database Path is \"" + resultsDB + "\"");
					
					try
					{
						int simulatedWaitTime = 3000;
						testComponent.setSimulatedWaitTime(simulatedWaitTime);
						logMsg("Test Component '" + testComponent.getName() + "' (ID:" + testComponent.getID() + ") - Set simulated wait time to " + simulatedWaitTime + " milliseconds");
			
						int drivingConcurrency = 1;
						testComponent.setDrivingConcurrency(drivingConcurrency);
						logMsg("Test Component '" + testComponent.getName() + "' (ID:" + testComponent.getID() + ") - Set driving concurrency to " + drivingConcurrency + " active user(s)");
						
						success = true;
						
						String msg = "The Scapa Test, defined in local ptd file...\n\n        " + ptdFile + "\n\n...is now up-and-running on host: " + controllerHost + "\n\nDriving concurrency is " + drivingConcurrency + " active user(s) with a simulated user wait time of " + simulatedWaitTime + " milliseconds.\n\nResults data is being stored in dedicated Sqlite Database file...\n\n        //" + controllerHost + "/" + resultsDB + "\n\n\nPress OK to stop test";
						JOptionPane.showMessageDialog(null, msg, DESCRIBE_ME, JOptionPane.INFORMATION_MESSAGE);
					}
					catch (Exception e){logException(e);}
		
					// Stop Test
					testController.stopTest();
					logMsg("Test Controller (ID:" + testController.getID() + ") - Test Stopped! Waiting for test finalisation to complete...");
					
					// Wait for test finalisation to finish
					testController.waitForTestFinalisation();
					logMsg("Test Controller (ID:" + testController.getID() + ") - Test Finalised!");
					
					if (success)
					{
						// Run a report
						String report = "RespTimeSumm.rptdesign";
						String birtExporterCommand = "\"C:\\Program Files\\Scapa Platform\\eclipse\\jre\\bin\\java.exe\" -Xms512m -Xmx1024m -jar BirtExporter.jar -db \"" + resultsDB + "\" -reports " + report + " -seg 60 -sectionid 1 -agentid 1 -loglevel \"Info\"";
						String birtExporterWorkdir = "C:\\Program Files\\Scapa Platform\\scapatools\\BirtExporter";
	
						try
						{
							logMsg("Running BirtExporter Report - '" + report + "' - Waiting for report to finish...");
							controller.executeCommand(birtExporterCommand, birtExporterWorkdir);
							
							logMsg("Run BirtExporter Report - '" + report + "' succeeded!");
						}
						catch (Exception e)
						{
							success = false;
							logException(e);
							logMsg("Run BirtExporter Report - '" + report + "' failed!");
						}
					}
				}
				catch (Exception e){logException(e);}
				
				// Destroy Test Controller
				testController.destroy();
				logMsg("Destroyed Test Controller (ID:" + testController.getID() + ")");
			}
			catch (Exception e){logException(e);}
			
			// Disconnect
			controller.disconnect();
			logMsg("Disconnected from Scapa Controller (ID:" + controller.getID() + ")");
		}
		catch (Exception e){logException(e);}
		
		if (success)
			logMsg("Completed successfully!");
		else
			logMsg("Completed, but failed!");
	}
	
	static void logMsg(String msg)
	{
		System.out.println(msg);
	}

	static void logException(Exception e)
	{
		System.err.println("*** Unexpected " + e.getClass().getName() + " ***");
		
		try
		{
			System.err.println(((ScapaJapiException)e).getTypeName() + " - " + e.getMessage());
		}
		catch (ClassCastException cce)
		{
			e.printStackTrace(System.err);
		}
	}
}
