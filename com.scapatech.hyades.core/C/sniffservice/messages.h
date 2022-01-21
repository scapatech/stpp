

///////////////////////////////////////////////////////////////////////////////
//
// Information Messages
//
///////////////////////////////////////////////////////////////////////////////

//
//  Values are 32 bit values layed out as follows:
//
//   3 3 2 2 2 2 2 2 2 2 2 2 1 1 1 1 1 1 1 1 1 1
//   1 0 9 8 7 6 5 4 3 2 1 0 9 8 7 6 5 4 3 2 1 0 9 8 7 6 5 4 3 2 1 0
//  +---+-+-+-----------------------+-------------------------------+
//  |Sev|C|R|     Facility          |               Code            |
//  +---+-+-+-----------------------+-------------------------------+
//
//  where
//
//      Sev - is the severity code
//
//          00 - Success
//          01 - Informational
//          10 - Warning
//          11 - Error
//
//      C - is the Customer code flag
//
//      R - is a reserved bit
//
//      Facility - is the facility code
//
//      Code - is the facility's status code
//
//
// Define the facility codes
//


//
// Define the severity codes
//


//
// MessageId: EVMSG_INSTALLED
//
// MessageText:
//
//  The %1 service was installed.
//
#define EVMSG_INSTALLED                  ((DWORD)0x40000001L)


//
// MessageId: EVMSG_REMOVED
//
// MessageText:
//
//  The %1 service was removed.
//
#define EVMSG_REMOVED                    ((DWORD)0x40000002L)


//
// MessageId: EVMSG_NOTREMOVED
//
// MessageText:
//
//  The %1 service could not be removed.
//
#define EVMSG_NOTREMOVED                 ((DWORD)0xC0000003L)


//
// MessageId: EVMSG_CTRLHANDLERNOTINSTALLED
//
// MessageText:
//
//  The control handler could not be installed.
//
#define EVMSG_CTRLHANDLERNOTINSTALLED    ((DWORD)0xC0000004L)


//
// MessageId: EVMSG_FAILEDINIT
//
// MessageText:
//
//  The initialization process failed.
//
#define EVMSG_FAILEDINIT                 ((DWORD)0xC0000005L)


//
// MessageId: EVMSG_STARTED
//
// MessageText:
//
//  The service was started.
//
#define EVMSG_STARTED                    ((DWORD)0x40000006L)


//
// MessageId: EVMSG_BADREQUEST
//
// MessageText:
//
//  The service received an unsupported request.
//
#define EVMSG_BADREQUEST                 ((DWORD)0x80000007L)


//
// MessageId: EVMSG_DEBUG
//
// MessageText:
//
//  Debug: %1.
//
#define EVMSG_DEBUG                      ((DWORD)0x40000008L)


//
// MessageId: EVMSG_STOPPED
//
// MessageText:
//
//  The service was stopped.
//
#define EVMSG_STOPPED                    ((DWORD)0x40000009L)


//
// MessageId: EVMSG_SECURITY
//
// MessageText:
//
//  Fatal error starting the service. Could not create security attributes to allow access to shared memory. The %1 call failed with error code [%2].
//
#define EVMSG_SECURITY                   ((DWORD)0xC000000AL)


//
// MessageId: EVMSG_SHARE
//
// MessageText:
//
//  Fatal error starting the service. Could not create shared memory. The %1 call failed with error code [%2].
//
#define EVMSG_SHARE                      ((DWORD)0xC000000BL)


//
// MessageId: EVMSG_SOCKET
//
// MessageText:
//
//  Fatal error starting the service. Could not setup socket to listen on port %1. The %2 call failed with error code [%3].
//
#define EVMSG_SOCKET                     ((DWORD)0xC000000CL)


//
// MessageId: EVMSG_LISTENING
//
// MessageText:
//
//  The service is listening for connection requests on port %1.
//
#define EVMSG_LISTENING                  ((DWORD)0x4000000DL)


//
// MessageId: EVMSG_CONNECTOR
//
// MessageText:
//
//  Application specific sub-component (%1) reported an error : %2.
//
#define EVMSG_CONNECTOR                  ((DWORD)0xC000000EL)

