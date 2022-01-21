MessageIdTypedef=DWORD
;
;
;///////////////////////////////////////////////////////////////////////////////
;//
;// Information Messages
;//
;///////////////////////////////////////////////////////////////////////////////
;
MessageId=0x1
Severity=Informational
Facility=Application
SymbolicName=EVMSG_INSTALLED
Language=English
The %1 service was installed.
.
;
MessageId=0x2
Severity=Informational
Facility=Application
SymbolicName=EVMSG_REMOVED
Language=English
The %1 service was removed.
.
;
MessageId=0x3
Severity=Error
Facility=Application
SymbolicName=EVMSG_NOTREMOVED
Language=English
The %1 service could not be removed.
.
;
MessageId=0x4
Severity=Error
Facility=Application
SymbolicName=EVMSG_CTRLHANDLERNOTINSTALLED
Language=English
The control handler could not be installed.
.
;
MessageId=0x5
Severity=Error
Facility=Application
SymbolicName=EVMSG_FAILEDINIT
Language=English
The initialization process failed.
.
;
MessageId=0x6
Severity=Informational
Facility=Application
SymbolicName=EVMSG_STARTED
Language=English
The service was started.
.
;
MessageId=0x7
Severity=Warning
Facility=Application
SymbolicName=EVMSG_BADREQUEST
Language=English
The service received an unsupported request.
.
;
MessageId=0x8
Severity=Informational
Facility=Application
SymbolicName=EVMSG_DEBUG
Language=English
Debug: %1.
.
;
MessageId=0x9
Severity=Informational
Facility=Application
SymbolicName=EVMSG_STOPPED
Language=English
The service was stopped.
.
;
MessageId=0xA
Severity=Error
Facility=Application
SymbolicName=EVMSG_SECURITY
Language=English
Fatal error starting the service. Could not create security attributes to allow access to shared memory. The %1 call failed with error code [%2].
.
;
MessageId=0xB
Severity=Error
Facility=Application
SymbolicName=EVMSG_SHARE
Language=English
Fatal error starting the service. Could not create shared memory. The %1 call failed with error code [%2].
.
;
MessageId=0xC
Severity=Error
Facility=Application
SymbolicName=EVMSG_SOCKET
Language=English
Fatal error starting the service. Could not setup socket to listen on port %1. The %2 call failed with error code [%3].
.
;
MessageId=0xD
Severity=Informational
Facility=Application
SymbolicName=EVMSG_LISTENING
Language=English
The service is listening for connection requests on port %1.
.
;
MessageId=0xE
Severity=Error
Facility=Application
SymbolicName=EVMSG_CONNECTOR
Language=English
Application specific sub-component (%1) reported an error : %2.
.
;