package com.scapatech.testeditor.widgets.controllers.runwidget;

import java.util.ArrayList;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.utils.logger.LogStack;
import com.scapatech.utils.logger.Logger;

public class Merger
{
	public static StppdbResultSet addElements(LogStack logStack, StppdbResultSet data, StppdbResultSet newData, String elementsDesc, boolean showingPeriodsOrSegments)
	{
		StppdbResultSet result = null;
		
		logStack.startMethod(null, "add" + elementsDesc + "()");
		
		try
		{
			if (TestEditorPlugin.debugger.getLogLevel() >= Logger.DEBUG)
			{
				TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Cached-Data:[\n" + data.getFormattedResultSet("csv") + "\n]");
				TestEditorPlugin.debugger.debug(logStack.methodDesc(), "New-Data:[\n" + newData.getFormattedResultSet("csv") + "\n]");
			}
			
			StringBuffer buf = initBuffer(newData);
			
			int dataIndex = 0;
			int newDataIndex = 0;
			
			int dataRowCount = data.getRowCount();
			int newDataRowCount = newData == null ? 0 : newData.getRowCount();
			
			int dataComponentId, newDataComponentId;
			long dataPeriodOrSegmentId, newDataPeriodOrSegmentId;
			int dataSectionId, newDataSectionId;
			int dataTimerOrSystemMetricId, newDataTimerOrSystemMetricId;
			
			int col = 0;
			
			while (dataIndex < dataRowCount || newDataIndex < newDataRowCount)
			{
				col = 0;	// First column should be a Component id
				
				dataComponentId = dataIndex < dataRowCount ? data.getCellAsInt(dataIndex, col) : 0;
				newDataComponentId = newDataIndex < newDataRowCount ? newData.getCellAsInt(newDataIndex, col) : 0;
				
				if (dataComponentId == newDataComponentId)
				{
					if (showingPeriodsOrSegments)
					{
						col++;	// If showing Segments then second column should be either a long time-stamp (Period), or a Segment id
					
						dataPeriodOrSegmentId = data.getCellAsLong(dataIndex, col);
						newDataPeriodOrSegmentId = newData.getCellAsLong(newDataIndex, col);
					}
					else
					{
						dataPeriodOrSegmentId = 0;
						newDataPeriodOrSegmentId = 0;
					}
					
					if (dataPeriodOrSegmentId == newDataPeriodOrSegmentId)
					{
						col++;	// Third column (or second if not showing Segments) should be a Section id
						
						dataSectionId = data.getCellAsInt(dataIndex, col);
						newDataSectionId = newData.getCellAsInt(newDataIndex, col);
						
						if (dataSectionId == newDataSectionId)
						{
							col++;	// Fourth column (or third if not showing Segments) should be either a Timer id or a System-Metric id
							
							dataTimerOrSystemMetricId = data.getCellAsInt(dataIndex, col);
							newDataTimerOrSystemMetricId = newData.getCellAsInt(newDataIndex, col	);
							
							if (dataTimerOrSystemMetricId == newDataTimerOrSystemMetricId)
							{
								// Should never happen - the data and newData are not supposed to contain the same elements, but if it does - use the new data and skip the old.
								appendRow(buf, newData, newDataIndex++);
								dataIndex++;
							}
							else if (dataTimerOrSystemMetricId > newDataTimerOrSystemMetricId)
								appendRow(buf, newData, newDataIndex++);
							else
								appendRow(buf, data, dataIndex++);
						}
						else if (dataSectionId > newDataSectionId)
							newDataIndex = consumeSection(buf, newData, newDataIndex, newDataRowCount, newDataComponentId, newDataPeriodOrSegmentId, newDataSectionId);
						else
							dataIndex = consumeSection(buf, data, dataIndex, dataRowCount, dataComponentId, dataPeriodOrSegmentId, dataSectionId);
					}
					else if (dataPeriodOrSegmentId > newDataPeriodOrSegmentId)
						newDataIndex = consumePeriodOrSegment(buf, newData, newDataIndex, newDataRowCount, newDataComponentId, newDataPeriodOrSegmentId);
					else
						dataIndex = consumePeriodOrSegment(buf, data, dataIndex, dataRowCount, dataComponentId, dataPeriodOrSegmentId);
				}
				else
				{
					if (dataComponentId != 0 && (newDataComponentId == 0 || dataComponentId < newDataComponentId))
						dataIndex = consumeComponent(buf, data, dataIndex, dataRowCount, dataComponentId);
					else
						newDataIndex = consumeComponent(buf, newData, newDataIndex, newDataRowCount, newDataComponentId);
				}
			}
			
			result = new StppdbResultSet(buf.toString());
			
			if (TestEditorPlugin.debugger.getLogLevel() >= Logger.DEBUG)
				TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Result:[\n" + result.getFormattedResultSet("csv") + "\n]");
			else if (newDataRowCount > 0 && TestEditorPlugin.debugger.getLogLevel() >= Logger.VERBOSE)
				TestEditorPlugin.debugger.verbose(logStack.methodDesc(), "Added " + newDataRowCount + " rows of new data onto " + dataRowCount + " rows of cached data. " + elementsDesc + " data-cache is now " + result.getRowCount() + " rows.");
		}
		catch (SCException e)
		{
			TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to add new data into " + elementsDesc + " data-cache.", e);
		}
		
		logStack.finishMethod();
		
		return result;
	}

	public static StppdbResultSet removeElements(LogStack logStack, StppdbResultSet data, ArrayList<Integer> elementsToRemove, int idColumn, String elementsDesc)
	{
		StppdbResultSet result = null;
		
		logStack.startMethod(null, "remove" + elementsDesc + "()");
		
		try
		{
			StringBuffer buf = initBuffer(data);
			
			int dataIndex = 0;
			int dataRowCount = data.getRowCount();
			
			if (TestEditorPlugin.debugger.getLogLevel() >= Logger.DEBUG)
				TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Cached-Data:[\n" + data.getFormattedResultSet("csv") + "\n]");
			
			while (dataIndex < dataRowCount)
			{
				if (!elementsToRemove.contains(new Integer(data.getCellAsInt(dataIndex, idColumn))))
					appendRow(buf, data, dataIndex);
				
				dataIndex++;
			}
			
			result = new StppdbResultSet(buf.toString());
			
			if (TestEditorPlugin.debugger.getLogLevel() >= Logger.DEBUG)
				TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Result:[\n" + result.getFormattedResultSet("csv") + "\n]");
			else if (TestEditorPlugin.debugger.getLogLevel() >= Logger.VERBOSE)
			{
				int resultSize = result.getRowCount();
				int removed = dataRowCount - resultSize;
				
				TestEditorPlugin.debugger.verbose(logStack.methodDesc(), "Removed " + removed + " rows from " + dataRowCount + " rows of cached data. " + elementsDesc + " data-cache is now " + resultSize + " rows.");
			}
		}
		catch (Exception e)
		{
			TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to remove " + elementsToRemove.size() + " elements from " + elementsDesc + " data-cache.",  e);
		}
		
		logStack.finishMethod();
		
		return result;
	}
	
	public static StppdbResultSet mergePeriods(LogStack logStack, StppdbResultSet data, StppdbResultSet newData, boolean earlier, double cutoff, String elementDesc)
	{
		StppdbResultSet result = null;
		
		boolean trimOnly = false;
			
		try
		{
			StringBuffer buf = initBuffer(data);
			
			int dataIndex = 0;
			int newDataIndex = 0;
			
			int dataRowCount = data.getRowCount();
			int newDataRowCount = newData == null ? 0 : newData.getRowCount();
			
			int dataComponentId, newDataComponentId;
			long dataPeriod, newDataPeriod;
			
			trimOnly = newDataRowCount == 0;
			
			if (TestEditorPlugin.debugger.getLogLevel() >= Logger.DEBUG)
			{
				TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Cached-Data:[\n" + data.getFormattedResultSet("csv") + "\n]");
				if (trimOnly)
					TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Trim data from " + (earlier?"after":"before") + " " + (long)cutoff);
				else
					TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Fresh-" + (earlier?"Earlier":"Later") + "-Data:[\n" + newData.getFormattedResultSet("csv") + "\n]");
			}
			
			while (dataIndex < dataRowCount || newDataIndex < newDataRowCount)
			{
				dataComponentId = dataIndex < dataRowCount ? data.getCellAsInt(dataIndex, 0) : 0;
				newDataComponentId = newDataIndex < newDataRowCount ? newData.getCellAsInt(newDataIndex, 0) : 0;
				
				if (dataComponentId == newDataComponentId)
				{
					dataPeriod = data.getCellAsLong(dataIndex, 1);
					newDataPeriod = newData.getCellAsLong(newDataIndex, 1);
					
					if (dataPeriod == newDataPeriod)
					{
						dataIndex = consumePeriod(buf, data, dataIndex, dataRowCount, dataComponentId, dataPeriod, true);
						newDataIndex = consumePeriod(buf, newData, newDataIndex, newDataRowCount, newDataComponentId, newDataPeriod, earlier ? newDataPeriod > cutoff : newDataPeriod < cutoff);
					}
					else if (dataPeriod > newDataPeriod)
						newDataIndex = consumePeriod(buf, newData, newDataIndex, newDataRowCount, newDataComponentId, newDataPeriod, earlier ? newDataPeriod > cutoff : newDataPeriod < cutoff);
					else
						dataIndex = consumePeriod(buf, data, dataIndex, dataRowCount, dataComponentId, dataPeriod, earlier ? dataPeriod > cutoff : dataPeriod < cutoff);
				}
				else
				{
					if (dataComponentId != 0 && (newDataComponentId == 0 || dataComponentId < newDataComponentId))
						dataIndex = consumeComponentPeriods(buf, data, dataIndex, dataRowCount, dataComponentId, earlier, cutoff);
					else
						newDataIndex = consumeComponentPeriods(buf, newData, newDataIndex, newDataRowCount, newDataComponentId, earlier, cutoff);
				}
			}
			
			result = new StppdbResultSet(buf.toString());
			
			if (TestEditorPlugin.debugger.getLogLevel() >= Logger.DEBUG)
				TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Result:[\n" + result.getFormattedResultSet("csv") + "\n]");
			else if (TestEditorPlugin.debugger.getLogLevel() >= Logger.VERBOSE)
			{
				int resultRowCount = result.getRowCount();
				int trimmedCount = (dataRowCount + newDataRowCount) - resultRowCount;
				
				if (trimOnly)
				{
					if (trimmedCount != 0)
						TestEditorPlugin.debugger.verbose(logStack.methodDesc(), "Removed " + trimmedCount + " rows of " +  (earlier?"later":"earlier") + " data from " + dataRowCount + " rows of cached data. " + elementDesc + "s data-cache is now " + resultRowCount + " rows.");
				}
				else
					TestEditorPlugin.debugger.verbose(logStack.methodDesc(), (earlier?"Prepended":"Appended") + " " + newDataRowCount + " rows of fresh data onto " + dataRowCount + " rows of cached data. Trimmed " + trimmedCount + " rows. " + elementDesc + "s data-cache is now " + resultRowCount + " rows.");
			}
		}
		catch (SCException e)
		{
			if (trimOnly)
				TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to trim " + (earlier?"later":"earlier") + " data from " + elementDesc + "s data-cache.", e);
			else
				TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to " + (earlier?"prepend":"append") + " new data onto " + elementDesc + "s data-cache.", e);
		}
		
		return result;
	}

	public static StringBuffer initBuffer(StppdbResultSet data) throws SCException
	{
		StringBuffer buf = new StringBuffer();
		
		int cols = data.getColumnCount();
		
		if (cols > 0)
		{
			for (int col=0; col<cols; col++)
			{
				if (col>0)
					buf.append(StppdbResultSet.PORTABLE_COL_SEPARATOR);
				
				buf.append("" + StppdbResultSet.encode(data.getColumnName(col)));
			}
			
			buf.append(StppdbResultSet.PORTABLE_ROW_SEPARATOR);

			for (int col=0; col<cols; col++)
			{
				if (col>0)
					buf.append(StppdbResultSet.PORTABLE_COL_SEPARATOR);
				
				buf.append("" + data.getColumnType(col));
			}
		}
		
		return buf;
	}
	
	private static void appendRow(StringBuffer buf, StppdbResultSet rs, int row) throws SCException
	{
		int cols = rs.getColumnCount();
		
		if (cols > 0)
		{
			buf.append(StppdbResultSet.PORTABLE_ROW_SEPARATOR);

			for (int col=0; col<cols; col++)
			{
				if (col>0)
					buf.append(StppdbResultSet.PORTABLE_COL_SEPARATOR);
				
				buf.append(StppdbResultSet.encode(rs.getCell(row, col)));
			}
		}
	}
	
	private static int consumePeriod(StringBuffer buf, StppdbResultSet rs, int row, int rowCount, int component, long period, boolean skip) throws SCException
	{
		while (row < rowCount && rs.getCellAsInt(row, 0) == component && rs.getCellAsLong(row, 1) == period)
		{
			if (!skip)
				appendRow(buf, rs, row);
			
			row++;
		}

		return row;
	}

	private static int consumeComponentPeriods(StringBuffer buf, StppdbResultSet rs, int row, int rowCount, int component, boolean earlier, double cutoff) throws SCException
	{
		long period;
		while (row < rowCount && rs.getCellAsInt(row, 0) == component)
			row = consumePeriod(buf, rs, row, rowCount, component, period = rs.getCellAsLong(row, 1), earlier ? period > cutoff : period < cutoff);

		return row;
	}

	private static int consumeSection(StringBuffer buf, StppdbResultSet rs, int row, int rowCount, int component, long periodOrSegmentId, int sectionId) throws SCException
	{
		// If periodOrSegmentId is 0 then the result-set has no Segments/Periods column, so the Section Id column is 1 instead of 2.
		
		while (row < rowCount && rs.getCellAsInt(row, 0) == component && (periodOrSegmentId == 0 ? rs.getCellAsInt(row, 1) == sectionId : (rs.getCellAsLong(row, 1) == periodOrSegmentId && rs.getCellAsInt(row, 2) == sectionId)))
			appendRow(buf, rs, row++);

		return row;
	}

	private static int consumePeriodOrSegment(StringBuffer buf, StppdbResultSet rs, int row, int rowCount, int component, long periodOrSegmentId) throws SCException
	{
		while (row < rowCount && rs.getCellAsInt(row, 0) == component && rs.getCellAsLong(row, 1) == periodOrSegmentId)
			appendRow(buf, rs, row++);

		return row;
	}

	private static int consumeComponent(StringBuffer buf, StppdbResultSet rs, int row, int rowCount, int component) throws SCException
	{
		while (row < rowCount && rs.getCellAsInt(row, 0) == component)
			appendRow(buf, rs, row++);

		return row;
	}

	public static int getPeriodSize(StppdbResultSet data)
	{
		int periodSize = 0;
		
		//data.debug("GetPeriodSize - Data");
		
		try
		{
			int dataRowCount = data.getRowCount();
			
			if (dataRowCount > 1)
			{
				int row = 0;
				int componentId = data.getCellAsInt(row, 0);
				long period1 = data.getCellAsLong(row, 1);
				
				row = consumePeriod(null, data, 0, dataRowCount, componentId, period1, true);
				
				if (row > 0 && row < dataRowCount && componentId == data.getCellAsInt(row, 0))
				{
					long period2 = data.getCellAsLong(row, 1);
					
					if (period2 > period1)
						periodSize = (int)(period2 - period1);
				}
			}
		}
		catch (SCException e)
		{
			e.printStackTrace();
		}
		
		return periodSize;
	}
}
