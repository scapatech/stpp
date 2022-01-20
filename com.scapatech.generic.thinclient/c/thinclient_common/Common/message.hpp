#ifndef __MESSAGE__
#define __MESSAGE__

#define WIN32_LEAN_AND_MEAN

#include <windows.h>
#include "message.h"
#include "logger.hpp"
#include "io.hpp"

class Message
{
	private:
		SZMsg szMsg;

		int PackString(BYTE data[], char *s, int *offset);
		int PackBytes(BYTE data[], int size, unsigned char *s, int *offset);
		int PackShort(BYTE data[], short s, int *offset);
		int PackInt(BYTE data[], int i, int *offset);
		int UnpackString(BYTE data[], char *s, int *offset);
		int UnpackBytes(BYTE data[], int size, unsigned char *s, int *offset);
		int UnpackShort(BYTE data[], short *s, int *offset);
		int UnpackInt(BYTE data[], int *i, int *offset);

	public:
		Message(void);
		~Message(void);
		BYTE *Message::GetData(void);
		void FreeData(void);
		int Pack(char *format, ...);
		int PackList(char *format, va_list list);
		int Unpack(char *format, ...);
		int UnpackList(char *format, va_list list);
		int SetType(short type);
		short GetType(void);
		int GetLength(void);
		int GetInfo(SZMsgInfo *pSzMsgInfo);
		int AddPacket(BYTE *packet, int s);
		int Reallocate(void);

		int CalculateCheckSum();
		int SetCheckSum(int checksum);
		int GetCheckSum();
		int CheckCheckSum();

		int UnpackMessage(void *se, Logger *logger, LoggerUser *logData, char *callingMethod, int type, char* fmt,...);
		
		static time_t Millis();
		static LONGLONG ClockMillis();

		static void GetMessageTypeName(int type, char *name);

		int PackMessage(void* se, Logger *logger, LoggerUser *logData, char* callingMethod, int msgType, char *format, va_list list);
		int UnpackList2(void* se, Logger *logger, LoggerUser *logData, char* callingMethod, char *format, va_list list);

		static int Read			(MessageChannel* channel, void *se, Logger *logger, LoggerUser *logData, char *callingMethod, int timeout, char* timeoutDesc, int onFail, int type, char* fmt,...);
		static int ReadMessage	(MessageChannel* channel, void *se, Logger *logger, LoggerUser *logData, char *callingMethod, int timeout, char* timeoutDesc, int onFail, Message *msg);
		static int Write		(MessageChannel* channel, void *se, Logger *logger, LoggerUser *logData, char *callingMethod, int timeout, char* timeoutDesc, int onFail, int type, char* fmt,...);
		static int WriteMessage	(MessageChannel* channel, void *se, Logger *logger, LoggerUser *logData, char *callingMethod, int timeout, char* timeoutDesc, int onFail, Message *msg);

		static void LogUnexpectedMessageType(Logger *logger, LoggerUser *logData, char *methodDesc, int unexpectedMsgType, int expectedMsgType);
		static void LogUnexpectedMessageType(Logger *logger, LoggerUser *logData, char *methodDesc, int unexpectedMsgType);
};

#endif /* __MESSAGE__ */