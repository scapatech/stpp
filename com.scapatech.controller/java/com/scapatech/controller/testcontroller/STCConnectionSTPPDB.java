package com.scapatech.controller.testcontroller;

import java.io.IOException;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.StppdbTestHarness;

public class STCConnectionSTPPDB extends STCConnectionDomainHandler
{
	public STCConnectionSTPPDB(STCConnection connection)
	{
		super(connection);
	}
	
	public boolean processClientRequest(String methodDesc, short requestId) throws IOException, SCException
	{
		boolean handled = false;
		
		if ((handled = !(requestId < SCProtocol.STC_QUERY__CREATE || requestId > SCProtocol.STC_PERIODIC_SAMPLES_QUERY__CREATE)))
		{
			methodDesc += "::" + getClass().getSimpleName();
			
			switch (requestId)
			{
				case SCProtocol.STC_QUERY__CREATE:
				{
					String sql = SCController.receiveString(in());
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().createQuery(methodDesc, sql));
				}
				break;
				
				case SCProtocol.STC_QUERY__DESTROY:
				{
					int id = in().readInt();
					eventCoordinator().isStppdbAvailable();
					getStppdbHarness().destroyQuery(methodDesc, id);
					SCController.writeSuccess(out());
				}
				break;
	
				case SCProtocol.STC_QUERY__GET_ROW_COUNT:
				{
					int id = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().getQueryRowCount(methodDesc, id));
				}
				break;
	
				case SCProtocol.STC_QUERY__GET_COL_COUNT:
				{
					int id = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().getQueryColumnCount(methodDesc, id));
				}
				break;
				
				case SCProtocol.STC_QUERY__GET_COL_NAME:
				{
					int id = in().readInt();
					int col = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnString(out(), getStppdbHarness().getQueryColumnName(methodDesc, id, col));
				}
				break;
	
				case SCProtocol.STC_QUERY__GET_CELL_AS_STRING:
				{
					int id = in().readInt();
					int row = in().readInt();
					int col = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnString(out(), getStppdbHarness().getQueryCellAsString(methodDesc, id, row, col));
				}
				break;
	
				case SCProtocol.STC_QUERY__GET_CELL_AS_INT:
				{
					int id = in().readInt();
					int row = in().readInt();
					int col = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().getQueryCellAsInt(methodDesc, id, row, col));
				}
				break;
	
				case SCProtocol.STC_QUERY__GET_CELL_AS_FLOAT:
				{
					int id = in().readInt();
					int row = in().readInt();
					int col = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnFloat(out(), getStppdbHarness().getQueryCellAsFloat(methodDesc, id, row, col));
				}
				break;
				
				case SCProtocol.STC_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT:
				{
					int id = in().readInt();
					int row = in().readInt();
					int col = in().readInt();
					int tolerateIndexOutOfBounds = in().readInt();
					String defaultValue = "" + SCController.receiveString(in());
					eventCoordinator().isStppdbAvailable();
					SCController.returnString(out(), getStppdbHarness().getQueryCellAsStringWithDefault(methodDesc, id, row, col, tolerateIndexOutOfBounds, defaultValue));
				}
				break;
	
				case SCProtocol.STC_QUERY__GET_CELL_AS_INT_WITH_DEFAULT:
				{
					int id = in().readInt();
					int row = in().readInt();
					int col = in().readInt();
					int defaultValue = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().getQueryCellAsIntWithDefault(methodDesc, id, row, col, defaultValue));
				}
				break;
	
				case SCProtocol.STC_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT:
				{
					int id = in().readInt();
					int row = in().readInt();
					int col = in().readInt();
					float defaultValue = SCController.receiveFloat(in());
					eventCoordinator().isStppdbAvailable();
					SCController.returnFloat(out(), getStppdbHarness().getQueryCellAsFloatWithDefault(methodDesc, id, row, col, defaultValue));
				}
				break;
				
				case SCProtocol.STC_QUERY__GET_SERIALISED_RESULTSET_SIZE:
				{
					int id = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().getQuerySerialisedResultSetSize(methodDesc, id));
				}
				break;
				
				case SCProtocol.STC_QUERY__GET_SERIALISED_RESULTSET:
				{
					int id = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnString(out(), getStppdbHarness().getQuerySerialisedResultSet(methodDesc, id));
				}
				break;
	
				case SCProtocol.STC_QUERY__GET_JSON_RESULTSET_SIZE:
				{
					int id = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().getQueryJSONResultSetSize(methodDesc, id));
				}
				break;
				
				case SCProtocol.STC_QUERY__GET_JSON_RESULTSET:
				{
					int id = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnString(out(), getStppdbHarness().getQueryJSONResultSet(methodDesc, id));
				}
				break;

				case SCProtocol.STC_QUERY__GET_JSON_GRID_RESULTSET_SIZE:
				{
					int id = in().readInt();
					boolean includeTitles = in().readInt() != 0;
					boolean includeTypes = in().readInt() != 0;
					boolean includeData = in().readInt() != 0;
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().getQueryJSONGridResultSetSize(methodDesc, id, includeTitles, includeTypes, includeData));
				}
				break;
				
				case SCProtocol.STC_QUERY__GET_JSON_GRID_RESULTSET:
				{
					int id = in().readInt();
					boolean includeTitles = in().readInt() != 0;
					boolean includeTypes = in().readInt() != 0;
					boolean includeData = in().readInt() != 0;
					eventCoordinator().isStppdbAvailable();
					SCController.returnString(out(), getStppdbHarness().getQueryJSONGridResultSet(methodDesc, id, includeTitles, includeTypes, includeData));
				}
				break;

				case SCProtocol.STC_QUERY__GET_FORMATTED_RESULTSET_SIZE:
				{
					int id = in().readInt();
					String format = SCController.receiveString(in());
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().getQueryFormattedResultSetSize(methodDesc, id, format));
				}
				break;
				
				case SCProtocol.STC_QUERY__GET_FORMATTED_RESULTSET:
				{
					int id = in().readInt();
					String format = SCController.receiveString(in());
					eventCoordinator().isStppdbAvailable();
					SCController.returnString(out(), getStppdbHarness().getQueryFormattedResultSet(methodDesc, id, format));
				}
				break;
				
				case SCProtocol.STC_QUERY__REFRESH:
				{
					int id = in().readInt();
					eventCoordinator().isStppdbAvailable();
					getStppdbHarness().refreshQuery(methodDesc, id);
					SCController.writeSuccess(out());
				}
				break;
				
				case SCProtocol.STC_QUERY__GET_UPDATE_COUNT:
				{
					int id = in().readInt();
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().getQueryUpdateCount(methodDesc, id));
				}
				break;
	
				case SCProtocol.STC_STPPDB__UPDATE:
				{
					String sql = SCController.receiveString(in());
					eventCoordinator().isStppdbAvailable();
					getStppdbHarness().performUpdate(methodDesc, sql);
					SCController.writeSuccess(out());
				}
				break;
				
				case SCProtocol.STC_SEGMENTED_TIMINGS_QUERY__CREATE:
				{
					String runId = SCController.receiveString(in());
					String metrics = SCController.receiveString(in());
					String sectionsFilter = SCController.receiveString(in());
					String componentsFilter = SCController.receiveString(in());
					String timersFilter = SCController.receiveString(in());
					String segmentsFilter = SCController.receiveString(in());
					String agentsFilter = SCController.receiveString(in());
					String iterationsFilter = SCController.receiveString(in());
					boolean showEmptyTimers = in().readInt() != 0;
					boolean showNames = in().readInt() != 0;
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().createSegmentedTimingsQuery(methodDesc, runId, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames));
				}
				break;

				case SCProtocol.STC_PERIODIC_TIMINGS_QUERY__CREATE:
				{
					String runId = SCController.receiveString(in());
					String metrics = SCController.receiveString(in());
					String sectionsFilter = SCController.receiveString(in());
					String componentsFilter = SCController.receiveString(in());
					String timersFilter = SCController.receiveString(in());
					int periodSize = in().readInt();
					int periodCount = in().readInt();
					long periodMaxTime = SCController.receiveLong(in());
					String agentsFilter = SCController.receiveString(in());
					String iterationsFilter = SCController.receiveString(in());
					boolean showEmptyTimers = in().readInt() != 0;
					boolean showNames = in().readInt() != 0;
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().createPeriodicTimingsQuery(methodDesc, runId, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames));
				}
				break;

				case SCProtocol.STC_SEGMENTED_SAMPLES_QUERY__CREATE:
				{
					String runId = SCController.receiveString(in());
					String sampledMetricsFilter = SCController.receiveString(in());
					String sectionsFilter = SCController.receiveString(in());
					String componentsFilter = SCController.receiveString(in());
					String segmentsFilter = SCController.receiveString(in());
					String agentsFilter = SCController.receiveString(in());
					String iterationsFilter = SCController.receiveString(in());
					boolean showEmptyTimers = in().readInt() != 0;
					boolean showNames = in().readInt() != 0;
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().createSegmentedSamplesQuery(methodDesc, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames));
				}
				break;

				case SCProtocol.STC_PERIODIC_SAMPLES_QUERY__CREATE:
				{
					String runId = SCController.receiveString(in());
					String sampledMetricsFilter = SCController.receiveString(in());
					String sectionsFilter = SCController.receiveString(in());
					String componentsFilter = SCController.receiveString(in());
					int periodSize = in().readInt();
					int periodCount = in().readInt();
					long periodMaxTime = SCController.receiveLong(in());
					String agentsFilter = SCController.receiveString(in());
					String iterationsFilter = SCController.receiveString(in());
					boolean showEmptyTimers = in().readInt() != 0;
					boolean showNames = in().readInt() != 0;
					eventCoordinator().isStppdbAvailable();
					SCController.returnInt(out(), getStppdbHarness().createPeriodicSamplesQuery(methodDesc, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames));
				}
				break;

				default:
					handled = false;
			}
		}
		
		return handled;
	}
	
	StppdbTestHarness getStppdbHarness()
	{
		return test().stppdbHarness;
	}
}