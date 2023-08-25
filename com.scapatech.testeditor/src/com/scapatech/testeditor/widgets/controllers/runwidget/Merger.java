package com.scapatech.testeditor.widgets.controllers.runwidget;

import java.util.ArrayList;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.utils.logger.LogStack;
import com.scapatech.utils.logger.Logger;

public class Merger
{
	private static boolean DEBUG = false;
	
	public static StppdbResultSet addElements(LogStack logStack, StppdbResultSet data, StppdbResultSet newData, String elementsDesc)
	{
		StppdbResultSet result = null;
		
		logStack.startMethod(null, "add" + elementsDesc + "()");
		
		if (DEBUG)
		{
			data.debug("Add " + elementsDesc + " - Cached Data");
			newData.debug("Add " + elementsDesc + " - New Data");
		}
		
		try
		{
			StringBuffer buf = initBuffer(data);
			
			int dataIndex = 0;
			int newDataIndex = 0;
			
			int dataRowCount = data.getRowCount();
			int newDataRowCount = newData == null ? 0 : newData.getRowCount();
			
			int dataComponentId, newDataComponentId;
			long dataPeriod, newDataPeriod;
			int dataSectionId, newDataSectionId;
			int dataElementId, newDataElementId;
			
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
						dataSectionId = data.getCellAsInt(dataIndex, 2);
						newDataSectionId = newData.getCellAsInt(newDataIndex, 2);
						
						if (dataSectionId == newDataSectionId)
						{
							dataElementId = data.getCellAsInt(dataIndex, 3);
							newDataElementId = newData.getCellAsInt(newDataIndex, 3);
							
							if (dataElementId == newDataElementId)
							{
								// Should never happen - the data and newData are not supposed to contain the same elements, but if it does - use the new data and skip the old.
								appendRow(buf, newData, newDataIndex++);
								dataIndex++;
							}
							else if (dataElementId > newDataElementId)
								appendRow(buf, newData, newDataIndex++);
							else
								appendRow(buf, data, dataIndex++);
						}
						else if (dataSectionId > newDataSectionId)
							newDataIndex = consumeSection(buf, newData, newDataIndex, newDataRowCount, newDataComponentId, newDataPeriod, newDataSectionId);
						else
							dataIndex = consumeSection(buf, data, dataIndex, dataRowCount, dataComponentId, dataPeriod, dataSectionId);
					}
					else if (dataPeriod > newDataPeriod)
						newDataIndex = consumePeriod(buf, newData, newDataIndex, newDataRowCount, newDataComponentId, newDataPeriod);
					else
						dataIndex = consumePeriod(buf, data, dataIndex, dataRowCount, dataComponentId, dataPeriod);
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
			
			if (DEBUG)
				result.debug("Add " + elementsDesc + " - Result");
			
			if (newDataRowCount > 0 && TestEditorPlugin.debugger.getLogLevel() >= Logger.INFO)
				TestEditorPlugin.debugger.log(logStack.methodDesc(), "Added " + newDataRowCount + " rows of new data onto " + dataRowCount + " rows of cached data. " + elementsDesc + " data-cache is now " + result.getRowCount() + " rows.");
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
			
			if (DEBUG)
				data.debug("Remove " + elementsDesc + " - Cached Data");
			
			while (dataIndex < dataRowCount)
			{
				if (!elementsToRemove.contains(new Integer(data.getCellAsInt(dataIndex, idColumn))))
					appendRow(buf, data, dataIndex);
				
				dataIndex++;
			}
			
			result = new StppdbResultSet(buf.toString());
			
			if (DEBUG)
				result.debug("Remove " + elementsDesc + " - Result");
			
			int resultSize = result.getRowCount();
			int removed = dataRowCount - resultSize;
			
			if (removed > 0 && TestEditorPlugin.debugger.getLogLevel() >= Logger.INFO)
				TestEditorPlugin.debugger.log(logStack.methodDesc(), "Removed " + removed + " rows from " + dataRowCount + " rows of cached data. " + elementsDesc + " data-cache is now " + resultSize + " rows.");
		}
		catch (Exception e)
		{
			int count = elementsToRemove.size();
			
			TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to remove " + count + " elements from " + elementsDesc + " data-cache.",  e);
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
			
			logStack.startMethod(null, "mergePeriods(" + elementDesc + "s, " + (trimOnly?"trim":"add") + "-" + (trimOnly?(earlier?"later":"earlier"):(earlier?"earlier":"later")) + "-data)");			
			
			if (DEBUG)
			{
				String title = "Merge " + elementDesc + " Periods";
				
				data.debug(title + " - Cached Data");

				if (trimOnly)
					System.out.println(title + " - Trim data from " + (earlier?"after":"before") + " " + (long)cutoff);
				else
					newData.debug(title + " - Fresh " + (earlier?"Earlier":"Later") + " Data");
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
						dataIndex = consumeComponent(buf, data, dataIndex, dataRowCount, dataComponentId, earlier, cutoff);
					else
						newDataIndex = consumeComponent(buf, newData, newDataIndex, newDataRowCount, newDataComponentId, earlier, cutoff);
				}
			}
			
			result = new StppdbResultSet(buf.toString());
			
			if (DEBUG)
				result.debug("Merge " + elementDesc + " Periods - Result");

			if (TestEditorPlugin.debugger.getLogLevel() >= Logger.INFO)
			{
				int resultRowCount = result.getRowCount();
				int trimmedCount = (dataRowCount + newDataRowCount) - resultRowCount;
				
				if (trimOnly)
				{
					if (trimmedCount != 0)
						TestEditorPlugin.debugger.log(logStack.methodDesc(), "Removed " + trimmedCount + " rows of " +  (earlier?"later":"earlier") + " data from " + dataRowCount + " rows of cached data. " + elementDesc + "s data-cache is now " + resultRowCount + " rows.");
				}
				else
					TestEditorPlugin.debugger.log(logStack.methodDesc(), (earlier?"Prepended":"Appended") + " " + newDataRowCount + " rows of fresh data onto " + dataRowCount + " rows of cached data. Trimmed " + trimmedCount + " rows. " + elementDesc + "s data-cache is now " + resultRowCount + " rows.");
			}
		}
		catch (SCException e)
		{
			if (trimOnly)
				TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to trim " + (earlier?"later":"earlier") + " data from " + elementDesc + "s data-cache.", e);
			else
				TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to " + (earlier?"prepend":"append") + " new data onto " + elementDesc + "s data-cache.", e);
		}
		
		logStack.finishMethod();
		
		return result;
	}

	private static StringBuffer initBuffer(StppdbResultSet data) throws SCException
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

	private static int consumeComponent(StringBuffer buf, StppdbResultSet rs, int row, int rowCount, int component, boolean earlier, double cutoff) throws SCException
	{
		long period;
		while (row < rowCount && rs.getCellAsInt(row, 0) == component)
			row = consumePeriod(buf, rs, row, rowCount, component, period = rs.getCellAsLong(row, 1), earlier ? period > cutoff : period < cutoff);

		return row;
	}

	private static int consumeSection(StringBuffer buf, StppdbResultSet rs, int row, int rowCount, int component, long period, int sectionId) throws SCException
	{
		while (row < rowCount && rs.getCellAsInt(row, 0) == component && rs.getCellAsLong(row, 1) == period && rs.getCellAsInt(row, 2) == sectionId)
			appendRow(buf, rs, row++);

		return row;
	}

	private static int consumePeriod(StringBuffer buf, StppdbResultSet rs, int row, int rowCount, int component, long period) throws SCException
	{
		while (row < rowCount && rs.getCellAsInt(row, 0) == component && rs.getCellAsLong(row, 1) == period)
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
		
		if (DEBUG)
			data.debug("GetPeriodSize - Data");
		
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
