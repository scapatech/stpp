#ifndef __PROPERTYREADER__

#define __PROPERTYREADER__

#include "PairValue.h"
#include <vector>

using namespace std;
#ifndef JNI_UNKNOWN
	#define	JNI_UNKNOWN 1
#endif

#ifndef JNI_1_2
	#define	JNI_1_2 0x00010002
#endif
#ifndef JNI_1_4
	#define	JNI_1_4 0x00010004
#endif

#ifndef JNI_CLASSPATH
	#define JNI_CLASSPATH 4
#endif

#ifndef JNI_PROPERTY
	#define JNI_PROPERTY 5
#endif

#ifndef JNI_COMMENT
	#define JNI_COMMENT 6
#endif 

#define DEFAULT_JVM_ARGS_SIZE 10

class PropertyReader
{
	private:		
		char*			classpath;
		int				jniVersion;
		int				m_jvm_args_capacity;
		int				m_jvm_args_size;
		PairValue**		m_pp_jvm_args;


	public:
		PropertyReader::PropertyReader();
		PropertyReader::~PropertyReader();		
		int		PropertyReader::parseFile( char * location );
		char *	PropertyReader::getClasspath();
		int		PropertyReader::getJniVersion();
		int		PropertyReader::lineType( char * line );
		int PropertyReader::getJVMArgsSize();
		PairValue** PropertyReader::getJVMArgs();
};

#endif