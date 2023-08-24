package com.scapatech.testeditor.widgets.controllers.runwidget;

import java.util.ArrayList;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.utils.logger.LogStack;

public class TimersResultSetMerger
{
	private static boolean DEBUG = false;
	
	public static StppdbResultSet removeElements(LogStack logStack, StppdbResultSet data, ArrayList<Integer> elementsToRemove, int idColumn, String typeDesc)
	{
		StppdbResultSet result = null;
		
		try
		{
			StringBuffer buf = initBuffer(data);
			
			int dataIndex = 0;
			int dataRowCount = data.getRowCount();
			
			if (DEBUG)
				data.debug("Remove" + typeDesc + "s - Data");
			
			while (dataIndex < dataRowCount)
			{
				if (!elementsToRemove.contains(new Integer(data.getCellAsInt(dataIndex, idColumn))))
					appendRow(buf, data, dataIndex);
				
				dataIndex++;
			}
			
			result = new StppdbResultSet(buf.toString());
			
			if (DEBUG)
				result.debug("Remove" + typeDesc + "s - Result");
		}
		catch (Exception e)
		{
			TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to remove " + typeDesc + " " + (elementsToRemove.size() == 1 ? "":"s") + " from existing data.",  e);
		}
		
		return result;
	}

	public static StppdbResultSet removeTimers(LogStack logStack, StppdbResultSet data, ArrayList<Integer> timersToRemove)
	{
		StppdbResultSet result = null;
		
		try
		{
			StringBuffer buf = initBuffer(data);
			
			int dataIndex = 0;
			int dataRowCount = data.getRowCount();
			
			if (DEBUG)
				data.debug("RemoveTimers - Data");
			
			while (dataIndex < dataRowCount)
			{
				if (!timersToRemove.contains(new Integer(data.getCellAsInt(dataIndex, 3))))
					appendRow(buf, data, dataIndex);
				
				dataIndex++;
			}
			
			result = new StppdbResultSet(buf.toString());
			
			if (DEBUG)
				result.debug("RemoveTimers - Result");
		}
		catch (Exception e)
		{
			TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to remove Timer " + (timersToRemove.size() == 1 ? "":"s") + " from existing data.",  e);
		}
		
		return result;
	}
	
	public static StppdbResultSet mergeTimers(LogStack logStack, StppdbResultSet data, StppdbResultSet newData)
	{
		StppdbResultSet result = null;
		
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
			int dataTimerId, newDataTimerId;
			
			if (DEBUG)
			{
				data.debug("MergeTimers - Data");
				newData.debug("MergeTimers - New Data");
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
						dataSectionId = data.getCellAsInt(dataIndex, 2);
						newDataSectionId = newData.getCellAsInt(newDataIndex, 2);
						
						if (dataSectionId == newDataSectionId)
						{
							dataTimerId = data.getCellAsInt(dataIndex, 3);
							newDataTimerId = newData.getCellAsInt(newDataIndex, 3);
							
							if (dataTimerId == newDataTimerId)
							{
								// Should never happen (the data and newData are not supposed to contain the same TimerIds), but if it does - use the new data and skip the old.
								appendRow(buf, newData, newDataIndex++);
								dataIndex++;
							}
							else if (dataTimerId > newDataTimerId)
							{
								appendRow(buf, newData, newDataIndex++);
							}
							else
							{
								appendRow(buf, data, dataIndex++);
							}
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
				result.debug("MergeTimers - Result");

			TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Merged " + newDataRowCount + " rows of new Timers data into " + dataRowCount + " rows of existing Timers data. Result is " + result.getRowCount() + " rows.");
		}
		catch (SCException e)
		{
			TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to merge new Timers data into existing Timers data.", e);
		}
		
		return result;
	}
	
	public static StppdbResultSet mergePeriods(LogStack logStack, StppdbResultSet data, StppdbResultSet newData, boolean earlier, double cutoff)
	{
		StppdbResultSet result = null;
			
		try
		{
			StringBuffer buf = initBuffer(data);
			
			int dataIndex = 0;
			int newDataIndex = 0;
			
			int dataRowCount = data.getRowCount();
			int newDataRowCount = newData == null ? 0 : newData.getRowCount();
			
			int dataComponentId, newDataComponentId;
			long dataPeriod, newDataPeriod;
			
			if (DEBUG)
			{
				data.debug("MergePeriods - Data");
				if (newDataRowCount > 0)
					newData.debug("MergePeriods - New " + (earlier?"Earlier":"Later") + " Data");
				else
					System.out.println("MergePeriods = Trim data from " + (earlier?"after":"before") + " " + (long)cutoff);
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
				result.debug("MergePeriods - Result");

			TestEditorPlugin.debugger.debug(logStack.methodDesc(), (earlier?"Prepended":"Appended") + " " + newDataRowCount + " rows of new data onto " + dataRowCount + " rows of existing data. Result is " + result.getRowCount() + " rows.");
		}
		catch (SCException e)
		{
			TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Failed to " + (earlier?"prepend":"append") + " new data onto existing data.", e);
		}
		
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
