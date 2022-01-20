#ifndef __VCDRIVER_H__
#define __VCDRIVER_H__

#include <ica.h>
#include <ica-c2h.h>        /* for VD_C2H structure */

#define CLIENT_ERROR_VCDRIVER		1600

#define ICA_CHANNEL_NAME	"STPP001"

//#define CLIENT_TO_SERVER_CHANNEL	"VCC2S"
//#define SERVER_TO_CLIENT_CHANNEL	"VCS2C"
//#define RESONATOR_CHANNEL			"VCRES"

#define VC_TIMEOUT_MILLISECONDS			100000000L
#define VCDRIVER_SIGNATURE				0x4950

/*
 * Lowest and highest compatable version.  See DriverInfo().
 */

#define VCDRIVER_VER_LO      1
#define VCDRIVER_VER_HI      1

typedef struct _ClientInfo
{
	VD_C2H  Header;
	USHORT  usMaxDataSize;      /* maximum data block size */

} ClientInfo, *PClientInfo;

#pragma pack(1)

#pragma pack()

//BOOL connectClient(char* callingMethod);
void cleanup(char* callingMethod);

#endif /* __VCDRIVER_H__ */
