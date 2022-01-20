;-------------------------------------------------------------------------------------------
;
;	Scapa API For AutoIt - Example 1
;
;	This script demonstrates how to use AutoIt to load the Scapa API and how to 
;	then use its various functions to run and control a Scapa Test.
;
;-------------------------------------------------------------------------------------------

#region  - Definitions
Global $describeMe = "ScapaAPI For AutoIT (Ex1)"
Global $scapaapi = 0

Global $SCAPAAPI_CAPACITY_ERRTYPE = 6

Global $ERROR = 0
Global $WARNING = 1
Global $INFO = 2
Global $VERBOSE = 3
Global $DEBUG = 4

; Customise these global values to configure how this script logs.
Global $logLevel = $INFO
Global $log2Console = True
Global $log2MsgBox = False
Global $log2MsgBoxTimeout = 0

; Customise these global values to match your Scapa Controller environment and your Scapa test definition file.
Global $controllerHost = "localhost"
Global $controllerPort = 10232
Global $portableTestDefinition = "c:\temp\exports\simple.ptd"
Global $testComponentName = "Empty"
#endregion Definitions

opt("RunErrorsFatal", 0)

; Display a startup message
LogMsg($INFO, "Started!")

Local $success = False

; Load the Scapa API library
If (LoadScapaAPI()) Then
	
	; Set the Scapa API's internal log level (from 0=errors_only to 4=full_debug)
	ScapaAPISetLogLevel(4)

	; Create a persistent connection to a Scapa Controller service 
	Local $controller = ControllerConnect($controllerHost, $controllerPort)
	If ($controller > 0) Then
		LogMsg($INFO, "Connected to Scapa Controller (ID:" & $controller & ")")
		
		; Get the Scapa Controller's workspace and display it
		Local $controllerWorkspace = ControllerGetWorkspace($controller)
		LogMsg($INFO, "Scapa Controller (ID:" & $controller & ") - Workspace:'" & $controllerWorkspace & "'")
		
		; Create a persistent connection to a new Test Controller
		Local $testController = TestControllerCreate($controller)
		If ($testController > 0) Then
			LogMsg($INFO, "Created a new Test Controller (ID:" & $testController & ")")
			
			; Configure the Test Controller with a test definition, using a PTD file
			If (TestControllerConfigureFromPTD($testController, $portableTestDefinition)) Then
				LogMsg($INFO, "Configured Test Controller (ID:" & $testController & ") from ptd file: '" & $portableTestDefinition & "'")
				
				; Create a persistent connection to a named Test Component within the configured Test Controller
				Local $testComponent = TestControllerGetTestComponent($testController, $testComponentName)
				If ($testComponent > 0) Then
					LogMsg($INFO, "Connected to Test Component '" & $testComponentName & "' (ID:" & $testComponent & ")")

					; Start the test
					If (TestControllerStartTest($testController)) Then
						LogMsg($INFO, "Test Controller (ID:" & $testController & ") - Test Started! Waiting for test initialisation to complete...")
						
						; Wait for test initialisation to complete
						If (TestControllerWaitForTestInitialisation($testController)) Then
							LogMsg($INFO, "Test Controller (ID:" & $testController & ") - Test Initalised!")
							
							; Get the Test Controller's results database path and display it
							Local $resultsDatabasePath = TestControllerGetResultsDatabasePath($testController)
							LogMsg($INFO, "Test Controller (ID:" & $testController & ") - Results Database Path: '" & $resultsDatabasePath & "'")
							
							; Set simulated wait time for the Test Component to 3000 ms
							Local $simulatedWaitTime = 3000
							if (TestComponentSetSimulatedWaitTime($testComponent, $simulatedWaitTime)) Then
								LogMsg($INFO, "Test Component '" & $testComponentName & "' (ID:" & $testComponent & ") - Set simulated wait time to " & $simulatedWaitTime & " milliseconds")
								
								; Set driving concurrency for the Test Component to 1 active user
								Local $drivingConcurrency = 1
								if (TestComponentSetDrivingConcurrency($testComponent, $drivingConcurrency)) Then
									LogMsg($INFO, "Test Component '" & $testComponentName & "' (ID:" & $testComponent & ") - Set driving concurrency to " & $drivingConcurrency & " active user(s)")

									; *** SUCCESS ***
									
									; Show a dialog describing the running test, and wait for the user to press OK
									MsgBox(0, $describeMe, "The Scapa Test, defined in local ptd file..." & @crlf & @crlf & "        " & $portableTestDefinition & @crlf & @crlf & "...is now up-and-running on host: " & $controllerHost & @CRLF & @CRLF & "Driving concurrency is " & $drivingConcurrency & " active user(s) with a simulated user wait time of " & $simulatedWaitTime & " milliseconds." & @CRLF & @CRLF & "Results data is being stored in dedicated Sqlite Database file..." & @CRLF & @CRLF & "        //" & $controllerHost & "/" & $resultsDatabasePath &@CRLF&@CRLF&@CRLF& "Press OK to stop test", 0)
									
									$success = True
								EndIf
							EndIf
							
							; Stop the test
							TestControllerStopTest($testController)
							LogMsg($INFO, "Test Controller (ID:" & $testController & ") - Test Stopped! Waiting for test finalisation to complete...")
							
							; Wait for test finalisation to complete
							TestControllerWaitForTestFinalisation($testController)
							LogMsg($INFO, "Test Controller (ID:" & $testController & ") - Test Finalised!")
							
							If ($success) Then

								; Run a Scapa Birt report (via the command line)
								Local $report = "RespTimeSumm.rptdesign"
								Local $birtExporterCmd = '"C:\Program Files\Scapa Platform\eclipse\jre\bin\java.exe" -Xms512m -Xmx1024m -jar BirtExporter.jar -db "' & $resultsDatabasePath & '" -reports ' & $report & ' -seg 60 -sectionid 1 -agentid 1 -loglevel "Info"'
								Local $birtExporterWorkdir = 'C:\Program Files\Scapa Platform\scapatools\BirtExporter'
								LogMsg($INFO, "Running BirtExporter Report - '" & $report & "' - Waiting for report to finish...")
								If (ControllerSynchExecCommand($controller, $birtExporterCmd, $birtExporterWorkdir, 0)) Then
									LogMsg($INFO, "Run BirtExporter Report - '" & $report & "' succeeded!")
								Else
									LogMsg($ERROR, "Run BirtExporter Report - '" & $report & "' failed!")
									$success = False
								EndIf
							EndIf
						EndIf
					EndIf
				EndIf
			EndIf
			
			; Destroy the Test Controller (process and connection)
			TestControllerDestroy($testController)
			LogMsg($INFO, "Destroyed Test Controller (ID:" & $testController & ")")
		EndIf
		
		; Disconnect from the Scapa Controller service
		ControllerDisconnect($controller)
		LogMsg($INFO, "Disconnected from Scapa Controller (ID:" & $controller & ")")
	EndIf
	
	; Unload the Scapa API library
	UnloadScapaAPI()
	
	; Display a completion message
	If ($success) Then
		LogMsg($INFO, "Completed successfully!")
	Else
		LogMsg($INFO, "Completed, but failed!")
	EndIf
	
EndIf




;-------------------------------------------------------------------------------------------
;
; 	The following functions are AutoIt 'wrappers' around corresponding functions in the
;	Scapa API.
;
;	They use the AutoIt function - DllCall(...) to invoke the Scapa API functions in the 
;	Scapa API library (scapaapi.dll)
;
;	Most of these Scapa API functions conform to one of various common function signatures,
;	so most of these wrapper function just call out to more generic (abstract) functions
;	that handle these common function signatures within the Scapa API.
;
;-------------------------------------------------------------------------------------------

Func ScapaAPISetLogLevel($logLevel)
	Return HandleGenericNonErrorInt2BooleanCall("SetLogLevel", $logLevel)
EndFunc

Func ScapaAPISetConnectBackPort($port)
	Return HandleGenericNonErrorInt2BooleanCall("SetConnectBackPort", $port)
EndFunc

Func ControllerConnect($host, $port)
	Local $functionName = "ControllerConnect"
	Local $controllerID = 0
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "str", $host, "int", $port, "int*", 0, "int*", 0, "int*", 0)
	If (HandleGenericScapaAPICallResult(@error, $functionName, $result, 4) == 0) Then
		$controllerID = $result[3]
	EndIf
	Return $controllerID
EndFunc
		
Func ControllerDisconnect($controllerID)
	Return HandleGenericID2BooleanCall("ControllerDisconnect", $controllerID)
EndFunc

Func ControllerGetWorkspace($controllerID)
	Return HandleGenericId2StringCall("ControllerGetWorkspace", $controllerID)
EndFunc

Func ControllerSynchExecCommand($controllerID, $command, $workingDir, $exitCodeValidator)
	Local $success = False
	Local $functionName = "ControllerSynchExecCommand"
	Local $stdoutBuffer = DllStructCreate("char[4056]") ; We are expected to anticipate the size of the command process' stdout here (if we want to examine it).
	Local $exitCode = 0
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $controllerID, "str", $command, "str", $workingDir, "int", $exitCodeValidator, "int*", $exitCode, "str", DllStructGetPtr($stdoutBuffer), "uint*", DllStructGetSize($stdoutBuffer), "int*", 0, "int*", 0)
	If (HandleGenericScapaAPICallResult(@error, $functionName, $result, 8) == 0) Then
		;LogMsg($INFO, "ScapaAPI::" & $functionName & " - Command:[" & $command & "], ExitCode:[" & $result[5] & "], StdOut:[" & $result[6] & "]")
		$success = True
	Else
		If (result > 0) Then
			LogMsg($ERROR, "ScapaAPI::" & $functionName & " - Command:[" & $command & "], ExitCode:[" & $result[5] & "], StdOut:[" & $result[6] & "]")
		EndIf
	EndIf
	Return $success
EndFunc
	
Func TestControllerCreate($controllerID)
	Local $testControllerID = 0
	Local $functionName = "TestControllerCreate"
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $controllerID, "int*", 0, "int*", 0, "int*", 0)
	If (HandleGenericScapaAPICallResult(@error, $functionName, $result, 3) == 0) Then
		$testControllerID = $result[2]
	EndIf
	Return $testControllerID
EndFunc

Func TestControllerDestroy($testControllerID)
	Return HandleGenericId2BooleanCall("TestControllerDestroy", $testControllerID)
EndFunc

Func TestControllerConfigureFromPTD($testControllerID, $ptdFilePath)
	Local $configured = False
	Local $functionName = "TestControllerConfigureFromPTD"
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $testControllerID, "str", $ptdFilePath, "int*", 0, "int*", 0)
	If (HandleGenericScapaAPICallResult(@error, $functionName, $result, 2) == 0) Then
		$configured = True
	EndIf
	Return $configured
EndFunc

Func TestControllerConfigureAddTestComponent($testControllerID, $taskName, $taskFilePath)
	Local $testComponentID = 0
	Local $functionName = "TestControllerConfigureAddTestComponent"
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $testControllerID, "int*", 0, "str", $taskName, "str", $taskFilePath, "int*", 0, "int*", 0)
	If (HandleGenericScapaAPICallResult(@error, $functionName, $result, 4) == 0) Then
		$testComponentID = $result[2]
	EndIf
	Return $testComponentID
EndFunc

Func TestControllerStartTest($testControllerID)
	Return HandleGenericId2BooleanCall("TestControllerStartTest", $testControllerID)
EndFunc

Func TestControllerWaitForTestInitialisation($testControllerID)
	Return HandleGenericId2BooleanCall("TestControllerWaitForTestInitialisation", $testControllerID)
EndFunc

Func TestControllerRunControlSequence($testControllerID)
	Return HandleGenericId2BooleanCall("TestControllerRunControlSequence", $testControllerID)
EndFunc

Func TestControllerStopTest($testControllerID)
	Return HandleGenericId2BooleanCall("TestControllerStopTest", $testControllerID)
EndFunc

Func TestControllerWaitForTestFinalisation($testControllerID)
	Return HandleGenericId2BooleanCall("TestControllerWaitForTestFinalisation", $testControllerID)
EndFunc

Func TestControllerGetResultsDatabasePath($testControllerID)
	Return HandleGenericId2StringCall("TestControllerGetResultsDatabasePath", $testControllerID)
EndFunc

Func TestControllerGetTestComponent($testControllerID, $testComponentName)
	Local $testComponentID = 0
	Local $functionName = "TestControllerGetTestComponent"
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $testControllerID, "str", $testComponentName, "int*", 0, "int*", 0, "int*", 0)
	If (HandleGenericScapaAPICallResult(@error, $functionName, $result, 4) == 0) Then
		$testComponentID = $result[3]
	EndIf
	Return $testComponentID
EndFunc

Func TestComponentSetSimulatedWaitTime($testComponentID, $waitTime)
	Return HandleGenericIdInteger2BooleanCall("TestComponentSetSimulatedWaitTime", $testComponentID, $waitTime)
EndFunc

Func TestComponentSetDrivingConcurrency($testComponentID, $concurrency)
	Return HandleGenericIdInteger2BooleanCall("TestComponentSetDrivingConcurrency", $testComponentID, $concurrency)
EndFunc

Func TestComponentSetDrivingPeriod($testComponentID, $period)
	Return HandleGenericIdInteger2BooleanCall("TestComponentSetDrivingPeriod", $testComponentID, $period)
EndFunc

Func TestComponentSetConcurrencyUserRampPeriod($testComponentID, $userRampPeriod)
	Return HandleGenericIdInteger2BooleanCall("TestComponentSetConcurrencyUserRampPeriod", $testComponentID, $userRampPeriod)
EndFunc

Func TestComponentSetConcurrencyAutoRampMultiplier($testComponentID, $autoRampMultiplier)
	Return HandleGenericIdFloat2BooleanCall("TestComponentSetConcurrencyAutoRampMultiplier", $testComponentID, $autoRampMultiplier)
EndFunc

Func TestComponentSetScriptWaitMultiplier($testComponentID, $scriptWaitMultiplier)
	Return HandleGenericIdFloat2BooleanCall("TestComponentSetScriptWaitMultiplier", $testComponentID, $scriptWaitMultiplier)
EndFunc



;-------------------------------------------------------------------------------------------
;
; 	The following functions are generic (abstract) utility functions used by many of
;	the Scapa API 'wrapper' functions above.
;
;	Each supports a particular generic function signature that is common to multiple
;	functions in the Scapa API.
;
;-------------------------------------------------------------------------------------------

; Invoke a Scapa API function that takes an object ID (integer value) as an input argument, and interpret the result as a boolean value (success or fail)
Func HandleGenericId2BooleanCall($functionName, $id)
	Local $success = False
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $id, "int*", 0, "int*", 0)
	If (HandleGenericScapaAPICallResult(@error, $functionName, $result, 2) == 0) Then
		$success = True
	EndIf
	Return $success
EndFunc
	
; Invoke a Scapa API function that takes an object ID (integer value), and another integer value as input arguments, and interpret the result as a boolean value (success or fail)
Func HandleGenericIdInteger2BooleanCall($functionName, $id, $intValue)
	Local $success = False
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $id, "int", $intValue, "int*", 0, "int*", 0)
	If (HandleGenericScapaAPICallResult(@error, $functionName, $result, 3) == 0) Then
		$success = True
	EndIf
	Return $success
EndFunc

; Invoke a Scapa API function that takes an object ID (integer value), and a float value as input arguments, and interpret the result as a boolean value (success or fail)
Func HandleGenericIdFloat2BooleanCall($functionName, $id, $floatValue)
	Local $success = False
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $id, "float", $floatValue, "int*", 0, "int*", 0)
	If (HandleGenericScapaAPICallResult(@error, $functionName, $result, 3) == 0) Then
		$success = True
	EndIf
	Return $success
EndFunc

; Invoke a Scapa API function that takes an object ID (integer value) as an input argument, and interpret the result as a string value
Func HandleGenericId2StringCall($functionName, $id)
	Local $resultString = "<unknown>"
	Local $buf = DllStructCreate("char[1]") ; Clearly this 1 character buffer is probably too small to hold the return string
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $id, "str", DllStructGetPtr($buf), "uint*", DllStructGetSize($buf), "int*", 0, "int*", 0)
	Local $errType = HandleGenericScapaAPICallResult(@error, $functionName, $result, 4)
	
	; Having originally created a buffer that's too small, we expect the Scapa API to return a 'Capacity Error', and also to tell us exactly how big the buffer needs to be, so we can try again...
	if ($errType == $SCAPAAPI_CAPACITY_ERRTYPE) Then
		Local $requiredBufferSize = $result[3]
		
		LogMsg($INFO, "Retrying ScapaAPI::" & $functionName & " with bigger string buffer (size:" & $requiredBufferSize & ")")
		
		$buf = DllStructCreate("char[" & $requiredBufferSize & "]")
		$result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $id, "str", DllStructGetPtr($buf), "uint*", DllStructGetSize($buf), "int*", 0, "int*", 0)
		$errType = HandleGenericScapaAPICallResult(@error, $functionName, $result, 4)
	EndIf
	
	If ($errType == 0) Then
		$resultString = $result[2]
	EndIf
	Return $resultString
EndFunc

; Invoke a Scapa API function (one that doesn't support detailed error feedback), that takes an integer value as an input argument, and interpret the result as a boolean value (success or fail)
Func HandleGenericNonErrorInt2BooleanCall($functionName, $intValue)
	Local $success = False
	Local $result = DllCall($scapaapi, "int:cdecl", $functionName, "int", $intValue)
	If (HandleGenericScapaAPICallResult(@error, $functionName, $result, 0) == 0) Then
		$success = True
	EndIf
	Return $success
EndFunc


;-------------------------------------------------------------------------------------------
;
; 	The following function is the most generic, abstract, utility function used to handle
;	the result of invoking ALL Scapa API functions.
;
;	All Scapa API functions share a common  mechanism to provide general, detailed
;	failure/error information back to the Scapa API user/client.
;
;	This function implements that common error-feedback mechanism.
;
;-------------------------------------------------------------------------------------------
Func HandleGenericScapaAPICallResult($error, $name, $result, $errArgIndex)
	
	Local $errType = 0
	
	if ($error) Then
		
		; We did not even manage to call the Scapa API function
		LogMsg($ERROR, "Failed to call ScapaAPI::" & $name & ". AutoIT's DllCall() function generated error code: " & $error)
		$errType = -1
		
	Else
		
		; We called the Scapa API function successfully, now handle the result...
	
		$errType = $result[0]	; All Scapa API functions return a positive integer value. A value of zero (0) means the function succeeded, otherwise the value represents one of several standard, general Scapa API error types

		If ($errType > 0) Then
			
			; At this point, we know the Scapa API function has failed. It has returned a non-zero error code.
			
			; We can use another Scapa API function; 'GetErrTypeName', to convert the returned Scapa API error code to a short, meaningful name string.
			Local $errTypeName = ""
			Local $errorSupportFunction = "GetErrTypeName"
			Local $errorSupportBuffer = DllStructCreate("char[128]")
			Local $errorSupportResult = DllCall($scapaapi, "int:cdecl", $errorSupportFunction, "int", $errType, "str", DllStructGetPtr($errorSupportBuffer), "uint*", DllStructGetSize($errorSupportBuffer))
			If (HandleGenericScapaAPICallResult(@error, $errorSupportFunction, $errorSupportResult, 0) == 0) Then
				$errTypeName = "(Scapa API " & $errorSupportResult[2] & ")"
			EndIf
			
			; In addition to the standard error type identified by the return code, most Scapa API functions also use their last two (int*) arguments to return a more specific error ID and associated error message length.
			; $errArgIndex gives us the index of the first of these two error-feedback arguments within the particular Scapa API function signature.
			; A value of 0 for $errArgIndex means that the Scapa API function we're dealing with here, does not support detailed error feedback, i.e. it does not have the two special error-feedback arguments.
			If ($errArgIndex > 0 And $errArgIndex == (UBound($result) - 2)) Then

				Local $errID = $result[$errArgIndex]
				Local $errMsgLen = $result[$errArgIndex + 1]
				
				; Having got the error id and its associated error message length, we can now use another Scapa API function; 'GetErrorMessage', to get the detailed Scapa API error message itself.
				Local $errMsg = "<none>"
				If($errID > 0 And $errMsgLen > 0) Then
					$errorSupportFunction = "GetErrorMessage"
					$errorSupportBuffer = DllStructCreate("char[" & $errMsgLen & "]")
					$errorSupportResult = DllCall($scapaapi, "int:cdecl", $errorSupportFunction, "int", $errID, "str", DllStructGetPtr($errorSupportBuffer), "uint*", DllStructGetSize($errorSupportBuffer))
					If (HandleGenericScapaAPICallResult(@error, $errorSupportFunction, $errorSupportResult, 0) == 0) Then
						$errMsg = "'" & $errorSupportResult[2] & "'"
					EndIf
				EndIf
				
				; Log the full Scapa API error message
				LogMsg($ERROR, "ScapaAPI::" & $name & " - ERROR-TYPE:" & $errType & $errTypeName & ", ERROR-ID:" & $errID & ", ERROR-MESSAGE:" & $errMsg)
			
			Else
			
				; Log the Scapa API error type (which is all we know here)
				; Note: this should never really happen because any Scapa API call that doesn't support detailed error feedback, is either very very simple, or is itself part of the Scapa API's intended error-feedback framework. In either case it is essentially guaranteed to always succeed.
				LogMsg($ERROR, "ScapaAPI::" & $name & " - ERROR-TYPE:" & $errType & $errTypeName)

			EndIf
		EndIf
	EndIf
	Return $errType
EndFunc






;-------------------------------------------------------------------------------------------
;
; 	The following functions are general utility functions.
;
;-------------------------------------------------------------------------------------------

Func LogMsg($type, $msg)
	If ($logLevel >= $type And $msg <> "") Then

		Local $levelStr = ""
		Switch $type
			Case $ERROR
				$levelStr = "Error"
			Case $WARNING
				$levelStr = "Warning"
			Case $INFO
				$levelStr = "Info"
			Case $VERBOSE
				$levelStr = "Verbose"
			Case Else
				$levelStr = "Debug"
		EndSwitch
		
		If ($log2Console) Then
			ConsoleWrite($levelStr & " - " & $msg & @crlf)
		EndIf
		
		If ($log2MsgBox) Then
			MsgBox(0, $describeMe, $levelStr & " - " & $msg, $log2MsgBoxTimeout)
		EndIf
	EndIf
EndFunc

Func LoadScapaAPI()
	$loaded = True
	If ($scapaapi == 0) Then

		$scapaapi = DllOpen("scapaapi.dll")
		
		If (@error) Then
			LogMsg($ERROR, "Failed to load Scapa API Library")
			$scapaapi = 0
			$loaded = False
		Else
			LogMsg($INFO, "Loaded Scapa API Library")
		EndIf
	EndIf
	Return $loaded
EndFunc

Func UnloadScapaAPI()
	If ($scapaapi > 0) Then
		DllClose($scapaapi)
		$scapaapi = 0
		LogMsg($INFO, "Unloaded Scapa API Library")
	EndIf
EndFunc
