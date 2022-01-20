#include <windows.h>
#include <bbexternal.h>

/*
  In this demo we'll create 7 perfmon-style metrics and, on each iteration, 'sample' new values for each of them.

  We'll use the 'ScapaWinPerf' family of API calls, which means the metrics will be 'Windows-perfmon-style' which means
  each is identified as a combination of a performance-object-name, an optional instance-name, and a counter-name.
  
  ScapaWinPerf metrics also have a data-type which is also inherited from Windows perfmon, and is defined in Windows file - 'winperf.h'.

  Our 7 metrics will be: 
	
	'Application(Hermes)/Operation Time'
	'Application(Hermes)/Footprint Bytes'
	'Application(Hermes)/% Cromulence'
	
	'Application(Osiris)/Operation Time'
	'Application(Osiris)/Footprint Bytes'
	'Application(Osiris)/% Cromulence'
	
	'Script/Iterations Count'
*/

// Declare constant integer values for the data-types of the counters we'll create.
// ScapaWinPerf data-types are entirely inherited from Microsoft WinPerf and are defined and documented in the Windows SDK file 'winperf.h'.
// We'll specify our required WinPerf data-types here as literal values, just to avoid a dependency on winperf.h.
// The values are shown in hexadecimal format to better illustrate their underlying construction which is based on a logical OR combination of various standard constants defined in winperf.h.
// Note: Winperf's sophisticated data-types can describe various techincal aspects of a counter's data-type (size, integer or floating-point, etc), but not very much useful information
// about the counter's essential 'meaning' or even it's units, or how to present it in general.
const int iterationsType	= 0x00000400;	// PERF_TYPE_COUNTER 
const int operationTimeType	= 0x30410400;	// PERF_DISPLAY_SECONDS | PERF_DELTA_COUNTER | PERF_NUMBER_DECIMAL | PERF_TYPE_COUNTER 
const int footprintType		= 0x00010100;	// PERF_SIZE_LARGE | PERF_NUMBER_DECIMAL;		
const int cromulenceType	= 0x20000000;	// PERF_DISPLAY_PERCENT

// Declare strings for the names of the performance objects, instances and counters we'll create.
char scriptObjectName[]			= "Script";
char iterationsCounterName[]	= "Iterations Count";
char appObjectName[]			= "Application";
char hermesInstanceName[]		= "Hermes";
char osirisInstanceName[]		= "Osiris";
char operationTimeCounterName[] = "Operation Time";
char footprintCounterName[]		= "Footprint Bytes";
char cromulenceCounterName[]	= "% Cromulence";
// Note: in addition to, and without overriding or contradicting the winperf data-types, the Scapa Console (GUI) parses counter names to
// help decide on which vertical scale to present any given metric. This is necessary because the inherited winperf data-types are not semantically very rich. 
// The following rules are applied, by the Scapa Console, to enhance the presentation of winperf-style counters...
// 1. First the counter's data-type is examimed. Semantically, it can only really tells us if the counter should be presented as 'Percentage', '/sec' or 'Seconds'.
//    It may not even tell us that, and if it doesn't, and if the data-type is integer or counter (not floating-poing), then we proceed to check the counter name...
// 2. Counters whose whole name is "Commit Limit" or "Working Set" are presented on the 'Bytes' scale.
// 3. Counters whose name includes; " Gigabytes", " GBytes", " Megabytes", " MBytes", " Kilobytes", " KBytes", or " Bytes", are presented on the appropriate bytes-based scale.
// 4. Counters whose name ends with "Queue Length" will be presented on the 'Queue Length' scale
// 5. Counters whose name ends with "Count" will be presented on the 'Count' scale
// 6. Finally, if a reasonable scale cannot be determined by any of the above rules then the counter will be presented on the '<untitled>' scale.

// Declare integer variables for the ids of our various counters and instances.
// We use these ids to keep references to the metrics we've created and so to set their values later in the script.
int iterationsId, operationTimeId, footprintId, cromulenceId, hermesId, osirisId;

int iterationsCount = 0;	// A variable to keep track of our iterations-count.

int APIENTRY WinMain(HINSTANCE hInstance, HINSTANCE hPrevInstance, LPSTR lpCmdLine, int nCmdShow)
{
	ScapaStart();	// Here we go...

	srand(GetCurrentProcessId());	// Seed random number generator

	while (ScapaAutoBeginLoop())
	{
		if (iterationsCount == 0)	// First iteration only - we create and register our counters
		{
			// Here's where we create and define our metrics, using ScapaWinPerfCreateCounter and ScapaWinPerfCreateInstance.
			// Note: ScapaWinPerfCreateCounter and ScapaWinPerfCreateInstance should have negligible performance cost since they only update a local registry (in bbexternal.dll).
			
			iterationsId	= ScapaWinPerfCreateCounter(scriptObjectName, iterationsCounterName, iterationsType);		// Creating a new counter requires an object-name, a counter-name, and a counter-type.
			operationTimeId = ScapaWinPerfCreateCounter(appObjectName, operationTimeCounterName, operationTimeType);
			footprintId		= ScapaWinPerfCreateCounter(appObjectName, footprintCounterName, footprintType);
			cromulenceId	= ScapaWinPerfCreateCounter(appObjectName, cromulenceCounterName, cromulenceType);
			hermesId		= ScapaWinPerfCreateInstance(hermesInstanceName);											// Creating a new instance just requires an instance-name.
			osirisId		= ScapaWinPerfCreateInstance(osirisInstanceName);

			// Newly created counters and instances only exist locally (in bbexternal) until we flush them with ScapaWinPerfUpdateCounters, which sends
			// the new counter and instance data to metagent which sends it on through the VC and engine to be registered with the TestContoller/STPPDB.
			// Note: ScapaWinPerfUpdateCounters has a small performance cost, typical of most Scapa Scripting API calls.
			
			ScapaWinPerfUpdateCounters();	// Flush the new counter and instance definitions to the TestController/STPPDB
		}

		// On each iteration we record new values for our registered counters using ScapaWinPerfSetCounterValue and ScapaWinPerfSetInstanceValue.
		// In this demo we're mostly just generating random numbers for the new metric values.
		// Note: ScapaWinPerfSetCounterValue and ScapaWinPerfSetInstanceValue should have negligible performance cost since they update only a local registry (in bbexternal.dll).

		ScapaWinPerfSetCounterValue(iterationsId, iterationsCount);													// Count of script iterations so far 
		ScapaWinPerfSetInstanceValue(operationTimeId, osirisId, ((double)(rand() % 100)) / 100);					// Random number between 0 and 1
		ScapaWinPerfSetInstanceValue(footprintId, osirisId, 10000 + (rand() % 100 * 20) + (iterationsCount * 16));	// Random number between 10000 and 12000 (plus a wee, simulated, memory-leak)
		ScapaWinPerfSetInstanceValue(cromulenceId, osirisId, (rand() % 30 + 20));									// Random number between 20 and 50
		ScapaWinPerfSetInstanceValue(operationTimeId, hermesId, ((double)(rand() % 100 + 100)) / 100);				// Random number between 0 and 2
		ScapaWinPerfSetInstanceValue(footprintId, hermesId, 15000 + (rand() % 100 * 50));							// Random number between 15000 and 20000
		ScapaWinPerfSetInstanceValue(cromulenceId, hermesId, rand() % 90 + 10);										// Random number between 10 and 100
		
		// Newly set counter and instance values are only set locally (in bbexternal) until we flush them with ScapaWinPerfSampleValues, which
		// sends the new counter and instance values to metagent and on through the VC and engine to the TestContoller/STPPDB.
		// NB: it is only when we call ScapaWinPerfSampleValues that the new counter values pick up their timestamp (as they pass through the engine).
		// Note: ScapaWinPerfSampleValues has a small performance cost, typical of most Scapa Scripting API calls.

		ScapaWinPerfSampleValues();		// Flush the new counter and instance values to the TestController/STPPDB

		iterationsCount++;	// Increment our iterations counter

		ScapaAutoEndLoop(BBEXTERNAL_SUCCESS);
	}

	ScapaFinish(BBEXTERNAL_SUCCESS);

	return BBEXTERNAL_SUCCESS;
}