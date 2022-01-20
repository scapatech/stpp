#include "web.h"

int loadJavaConnector(SE_HANDLE* engine, char* methodDesc, LogData logData)
{
	if (!m_java_connector_lib_loaded)
	{
		SE_XEnvironment	java_connector_environment;

		if (SE_XEnvironmentDir(&java_connector_environment) != SE_XLIBRARY_ERROR)
		{
			if (java_connector_environment.exists)
			{
				char* connectorLibrary = "\\applications\\com.scapatech.java\\JavaConnector.dll";
				char* location = (char*)malloc((strlen(java_connector_environment.string) + strlen(connectorLibrary) + 1) * sizeof(char));

				if (location)
				{
					sprintf(location, "%s%s", java_connector_environment.string, connectorLibrary);

					if (SE_XLibraryCreate(&m_java_connector_lib, location) != SE_XLIBRARY_ERROR)
					{
						if (SE_XLibrarySymbol(&m_java_connector_lib, "SE_ComponentExecuteProcedure", (void **)&m_pf_java_connector_SE_ComponentExecuteProcedure) != SE_XLIBRARY_ERROR)
						{
							if (SE_XLibrarySymbol(&m_java_connector_lib, "SE_ComponentInitialiseProcedure", (void **)&m_pf_java_connector_SE_ComponentInitialiseProcedure) != SE_XLIBRARY_ERROR)
							{
								if (SE_XLibrarySymbol(&m_java_connector_lib, "SE_ComponentFinaliseProcedure", (void **)&m_pf_java_connector_SE_ComponentFinaliseProcedure) != SE_XLIBRARY_ERROR)
									m_java_connector_lib_loaded = TRUE;
								else
									Log(engine, LOG_ERROR, GetLastError(), 0, methodDesc, logData, "Failed to load entry point %s in Java Connector library - \"%s\"", "SE_ComponentFinaliseProcedure", location);
							}
							else
								Log(engine, LOG_ERROR, GetLastError(), 0, methodDesc, logData, "Failed to load entry point %s in Java Connector library - \"%s\"", "SE_ComponentInitialiseProcedure", location);
						}
						else
							Log(engine, LOG_ERROR, GetLastError(), 0, methodDesc, logData, "Failed to load entry point %s in Java Connector library - \"%s\"", "SE_ComponentExecuteProcedure", location);
					}
					else
						Log(engine, LOG_ERROR, GetLastError(), 0, methodDesc, logData, "Failed to load load Java Connector library - \"%s\"", location);

					free(location);
				}
				else
					Log(engine, LOG_ERROR, GetLastError(), 0, methodDesc, logData, "Failed to allocate memory for Java Connector library path");
			}
			else
				Log(engine, LOG_ERROR, 0, 0, methodDesc, logData, "'Exists' test failed on Java Connector environment");
		}
		else
			Log(engine, LOG_ERROR, 0, 0, methodDesc, logData, "Failed to retrieve Java Connector environment. SE_XEnvironmentDir() failed");
	}

	return m_java_connector_lib_loaded ? SUCCESS : FAILURE;
}
