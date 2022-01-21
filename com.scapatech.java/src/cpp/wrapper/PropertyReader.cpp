#include "PropertyReader.h"
#include <stdio.h>
#include <vector>

using namespace std;

PropertyReader::PropertyReader()
{
	classpath = NULL;
	jniVersion = JNI_UNKNOWN;
	m_jvm_args_capacity = DEFAULT_JVM_ARGS_SIZE;
	m_jvm_args_size = 0;
	m_pp_jvm_args = (PairValue**)malloc(sizeof(PairValue*) * DEFAULT_JVM_ARGS_SIZE);
}

PropertyReader::~PropertyReader()
{
	free((void*)classpath);
	
	for(int a=0; a<m_jvm_args_size; ++a)
	{		
		delete (m_pp_jvm_args[a]);
	}

	free((void*)m_pp_jvm_args);
}

char *		PropertyReader::getClasspath()
{
	return classpath;
}	

int		PropertyReader::getJniVersion()
{
	return jniVersion;
}

int		PropertyReader::lineType( char * line )
{
	int res;
	res = strncmp( line, "#REPLAY#JVM_PARAMETER#classpath", sizeof( "#REPLAY#JVM_PARAMETER#classpath" ) - 1 );
	if ( res == 0 )
	{
		//
		// This was a classpath
		//
		return JNI_CLASSPATH;
	}


	res = strncmp( line, "#REPLAY#JVM_PARAMETER#", sizeof( "#REPLAY#JVM_PARAMETER#" ) - 1 );
	if ( res == 0 )
	{
		//
		// This was a normal property
		//
		return JNI_PROPERTY;
	}

	//
	// If we get a jni version, we can just return
	//	
	res = strncmp( line, "#REPLAY#JNI_VERSION#JNI_VERSION_1_2", sizeof( "#REPLAY#JNI_VERSION#JNI_VERSION_1_2" ) - 1 );
	if ( res == 0 )
	{
		return JNI_1_2;
	}

	res = strncmp( line, "#REPLAY#JNI_VERSION#JNI_VERSION_1_4", sizeof( "#REPLAY#JNI_VERSION#JNI_VERSION_1_4" ) - 1 );
	if ( res == 0 )
	{
		return JNI_1_4;
	}

	return JNI_COMMENT;
}

int		PropertyReader::parseFile( char * location )
{
	FILE * fp = NULL;
	char * line = NULL;
	int MAXLINE = 4096;
	line = (char *) malloc( MAXLINE );

	FILE * blop = NULL;

	//
	// Proper version
	//
	fp = fopen( location, "r" );
	
	if ( fp == NULL )
	{
		printf( "Unable to open properties file for classpath information.  Abandoning..." );
		return 1;
	}

	for ( ; ;  )
	{
		if ( fgets( line, MAXLINE, fp ) == NULL )
		{
			//
			// We have reached the end of file
			//
			break;
		}
		else
		{
			char * key = NULL;
			char * value = NULL;
			key = (char *) malloc( 128 );
			value = (char *) malloc( strlen( line ) );
			int res;
			char	buffer[ 2 ];
			buffer[ 1 ] = '\0';
			strcpy( value, "" );
			strcpy( key, "" );
			
			res = lineType( line );
			if ( res == JNI_CLASSPATH )
			{
				int cpStart = 0;
				int cpEnd = 0;
				int cpCurrent = 0;				

				//
				// we know that the key is classpath, so we just need the value
				// start by moving to just beyond the classpath
				//
				cpStart = strlen( "#REPLAY#JVM_PARAMETER#classpath" );
				while( ( line[ cpStart ] == ' ' ) ||
					   ( line[ cpStart ] == '\t' ) )
				{
					//
					// just in case there are multiple whitespaces
					//
					cpStart++;
				}

				cpCurrent = cpStart;
				for ( ; ; )
				{
					if ( ( line[ cpCurrent ] == '\r' ) ||
						 ( line[ cpCurrent ] == '\n' ) ||
						 ( cpCurrent == strlen( line ) ) )
					{
						cpEnd = cpCurrent;
						break;
					}
					else
					{
						buffer[ 0 ] = line[ cpCurrent ];
						strcat( value, buffer );
						cpCurrent++;
					}
				}

				//
				// Making the classpath the same length as the line will leave us
				// a little space for the -D clause, so just leave it like this
				//
				classpath = (char *) malloc( strlen( line ) + 1 );
				strcpy( classpath, "-Djava.class.path=" );
				strcat( classpath, value );
				//strcat( classpath, "'" );

			}
			else if ( res == JNI_PROPERTY )
			{
				/*int keyStart = 0;
				int keyFinish = 0;
				int valueStart = 0;
				int valueFinish = 0;*/

				int current = 0;
				int new_size = 0;
				char* p_new_value = NULL;
				
				//We know that there is #REPLAY#JVM_PARAMETER# at the start, which we 
				//can just ignore.
				current = strlen("#REPLAY#JVM_PARAMETER#");

				while((line[current] == ' ')
					  ||
					  (line[current] == '\t'))
				{					
					//Just in case there are multiple whitespaces.
					current++;
				}
				
				if(line[current] == '\n')
				{
					continue;
				}

				if(m_jvm_args_size == m_jvm_args_capacity)
				{
					PairValue** pp_temp_jvm_args = m_pp_jvm_args;
					
					m_jvm_args_capacity += DEFAULT_JVM_ARGS_SIZE;
					m_pp_jvm_args = (PairValue**)malloc(sizeof(PairValue*) * m_jvm_args_capacity);					
					
					for(int a=0; a<m_jvm_args_size; ++a)
					{
						m_pp_jvm_args[a] = pp_temp_jvm_args[a];
					}
					
					free((void*)pp_temp_jvm_args);
				}
				
				while(line[current] != '\n')
				{
					++new_size;
					++current;
				}

				current = current - new_size;
				++new_size;
				p_new_value = (char*)malloc(sizeof(char)*new_size);
				strncpy(p_new_value, &line[current], (new_size-1));
				p_new_value[new_size-1] = '\0';
				m_pp_jvm_args[m_jvm_args_size] = new PairValue(p_new_value);
				++m_jvm_args_size;				
			}			
			else if ( res == JNI_1_2 )
			{
				if ( ( jniVersion == JNI_UNKNOWN ) ||
					 ( jniVersion == JNI_1_2 ) )
				{
					jniVersion = JNI_1_2;
				}
				else
				{
					printf( "java.properties file contained contradictory JNI versions.  Abandoning...\n" );
					return (2);
				}
			}
			else if ( res == JNI_1_4 )
			{
				if ( ( jniVersion == JNI_UNKNOWN ) ||
					 ( jniVersion == JNI_1_4 ) )
				{
					jniVersion = JNI_1_4;
				}
				else
				{
					printf( "java.properties file contained contradictory JNI versions.  Abandoning...\n" );
					return (4);
				}
			}
			else
			{
				//printf("Unknown line type in java.properties (ignoring): [%s]\n", line);
			}
		}

		if ( line == NULL )
		{
			break;
		}
	}

	return 0;
}

int PropertyReader::getJVMArgsSize()
{
	return (m_jvm_args_size);
}

PairValue** PropertyReader::getJVMArgs()
{
	return (m_pp_jvm_args);
}