#ifndef __METAFRAME_AGENTIF__
#define __METAFRAME_AGENTIF__

#define METAFRAME_AGENT_SUCCESS			0x00000000
#define METAFRAME_AGENT_ERROR			0x00000001

struct MetaFrameAgentIf
{
	public:
  		virtual int Startup(char *protType) = 0;
  		virtual int Run(void) = 0;
		virtual int RunAdapter(void) = 0;
		virtual int BeginLoop(void) = 0;
		virtual int EndLoop(int retVal) = 0;
		virtual int Rendezvous(short id, int sleep) = 0;
		virtual int SendString(char *s) = 0;
		virtual int Cleanup(char *protType) = 0;

};

#endif /* __METAFRAME_AGENTIF__ */
