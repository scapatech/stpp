package com.scapatech.controller.dataservice.stppdb;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Iterator;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.utils.HexData;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.json.JSONArray;
import com.scapatech.utils.json.JSONException;
import com.scapatech.utils.json.JSONObject;

/**
 * An <code>StppdbResultSet</code> object encapsulates the tabular result-set obtained by running a SQL query on a JDBC database connection.
 * 
 * It generates, as-required, up to 6 different, customisable, representations of the same result-set...
 * 
 * 1. sqlResultSet 			- This is the java.sql.ResultSet object obtained directly from running the query through jdbc. It is not easily navigable because it can only be read once.
 * 2. navigableResultSet	- This is Scapa's own internal (easily navigable) representation of the data. It is basically an ArrayList of <code>Column</code> objects.
 * 3. portableResultSet		- This is Scapa's own custom serialisation format for the result set.
 * 4  csvResultSet			- This is the result set serialised as a Comma-Separated-Value string (the actual row and column separators can be customised, as can the encoding of the cell contents).
 * 5. jsonGridResultSet		- This is the result set serialised as a JSONArray (the rows) of JSONArrays (the columns).
 * 6. jsonResultSet			- This is the result set serialised as a JSONArray (the rows) of Objects (the columns).
 * 
 * NB: It seems like we can't rely on the column types in the SQL ResultSetMetaData - It appears that if the first row in a given column contains a null value then the column type will
 * be zero, which is not a valid SQL data type. For this reason we're just processing all data values as if they're strings.
 *
 * @author NeilS
 *
 */

public class StppdbResultSet
{
	public static final String PORTABLE_COL_SEPARATOR 	= ",";
	public static final String PORTABLE_ROW_SEPARATOR 	= ";";
	public static final String PORTABLE_NULL_MARKER	= "N";
	
	String sql = null;
	Connection connection;
	
	ArrayList<Column> navigableResultSet = null;
	int updateCount = -1;
	
	// The portable format is special. It is never customised. STPP uses it internally for result-set serialisation/deserialisation.
	String portableResultSet = null;
	int portableResultSetSize = -1;
	
	String csvResultSet = null;
	int csvResultSetSize = -1;
	Format csvResultSetCustomisations = null;	// The csv format can be customised a lot

	JSONArray jsonGridResultSet = null;
	int jsonGridResultSetSize = -1;
	Format jsonGridResultSetCustomisations = null; // The json_grid format can be customised a bit
	
	JSONArray jsonResultSet = null;
	int jsonResultSetSize = -1;
	Format jsonResultSetCustomisations = null;		// // The json format can be customised a tiny bit
	
	public StppdbResultSet(Connection connection, String sql) throws SCException
	{
		this.connection = connection;
		this.sql = sql;
		
		refresh();
	}
	
	public StppdbResultSet(String resultSet)
	{
		this.portableResultSet = resultSet;
	}
	
	public void refresh() throws SCException
	{
		Statement statement = null;
		ResultSet resultSet = null;
		
		navigableResultSet = null;
		
		portableResultSet = null;
		portableResultSetSize = -1;
		
		csvResultSet = null;
		csvResultSetSize = -1;
		
		jsonGridResultSet = null;
		jsonGridResultSetSize = -1;
		
		jsonResultSet = null;
		jsonResultSetSize = -1;
		
		try
		{
			statement = connection.createStatement();
			
			if (statement.execute(sql))
			{
				updateCount = 0;
				resultSet = statement.getResultSet();
			}
			else
				updateCount = statement.getUpdateCount();
				
			sql2Navigable(resultSet);
		}
		catch(SQLException e)
		{
			if (statement == null)
				throw new SCException(SCProtocol.INTERNAL_ERR, "Database query failed - Failed to access database.", e);
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Database query failed - SQL:[" + sql + "]", e);
		}
		
		try{if (resultSet != null) resultSet.close();}catch(Exception ignore){}
		try{if (statement != null) statement.close();}catch(Exception ignore){}
	}
	
	public void close()
	{
		// No need to actually do anything here
	}
	
	public int getUpdateCount()
	{
		return updateCount;
	}

	public int getColumnCount() throws SCException
	{
		if (navigableResultSet != null)
			return navigableResultSet.size();
		else
		{
			createNavigableResultSet();
			return getColumnCount();
		}
	}
	
	public String getColumnName(int col) throws SCException, IndexOutOfBoundsException
	{
		if (navigableResultSet != null)
		{
			if (col < 0)
				col = getColumnCount() + col;	// -1 means last column, -2 means 2nd-last column, and so on.
			
			return navigableResultSet.get(col).getName();
		}
		else
		{
			createNavigableResultSet();
			return getColumnName(col);
		}
	}
	
	public int getColumnType(int col) throws SCException, IndexOutOfBoundsException
	{
		if (navigableResultSet != null)
		{
			if (col < 0)
				col = getColumnCount() + col;	// -1 means last column, -2 means 2nd-last column, and so on.
			
			return navigableResultSet.get(col).getType();
		}
		else
		{
			createNavigableResultSet();
			return getColumnType(col);
		}
	}

	public int getRowCount() throws SCException
	{
		if (navigableResultSet == null)
			createNavigableResultSet();
		
		if (navigableResultSet != null)
		{
			if (navigableResultSet.size() > 0)
			{
				Column first = navigableResultSet.get(0);
				return first == null ? 0 : first.size();
			}
			else
				return 0;
		}
		else
			return 0;
	}
	
	public String getCell(int row, int col) throws SCException, IndexOutOfBoundsException
	{
		if (navigableResultSet != null)
		{
			if (col < 0)
				col = getColumnCount() + col; // -1 means last column, -2 means 2nd-last column, and so on.
			
			if (row < 0)
				row = getRowCount() + row;	// -1 means last row, -2 means 2nd-last row, and so on.
			
			return navigableResultSet.get(col).get(row);
		}
		else
		{
			createNavigableResultSet();
			return getCell(row, col);
		}
	}

	public String getCellAsString(int row, int col) throws SCException, IndexOutOfBoundsException
	{
		return getCell(row, col);
	}
	
	public String getCellAsStringWithDefault(int row, int col, String defaultVal) throws SCException, IndexOutOfBoundsException
	{
		String result = getCell(row, col);
		if (result == null)
			result = defaultVal;
		return result;
	}
	
	public int getCellAsInt(int row, int col) throws SCException, IndexOutOfBoundsException, NumberFormatException
	{
		return Integer.parseInt(getCell(row, col));
	}
	
	public int getCellAsIntWithDefault(int row, int col, int defaultVal) throws SCException, IndexOutOfBoundsException, NumberFormatException
	{
		String result = getCell(row, col);
		return result == null ? defaultVal : Integer.parseInt(result);
	}
	
	public long getCellAsLong(int row, int col) throws SCException, IndexOutOfBoundsException, NumberFormatException
	{
		return Long.parseLong(getCell(row, col));
	}
	
	public long getCellAsLongWithDefault(int row, int col, long defaultVal) throws SCException, IndexOutOfBoundsException, NumberFormatException
	{
		String result = getCell(row, col);
		return result == null ? defaultVal : Long.parseLong(result);
	}
	
	public String getFormattedResultSet(String fmt) throws SCException
	{
		Format format = new Format(fmt);
		
		if (format.format.equals("scapa"))
		{
			return getSerialisedResultSet();
		}
		else if (format.format.equals("csv"))
		{
			return getCsvResultSet(format);
		}
		else if (format.format.equals("json"))
		{
			return getJSONResultSet(format);
		}
		else if (format.format.equals("json_grid"))
		{
			return getJSONGridResultSet(format);
		}
		else if (format.format.equals("sql"))
		{
			return getSql();
		}
		else
		{
			throw new SCException(SCProtocol.USEAGE_ERR, "Unsupported Format:[" + format.format + "]");
		}
	}
	
	public int getFormattedResultSetSize(String fmt) throws SCException
	{
		Format format = new Format(fmt);
		
		if (format.format.equals("scapa"))
		{
			return getSerialisedResultSetSize();
		}
		else if (format.format.equals("csv"))
		{
			return getCsvResultSetSize(format);
		}
		else if (format.format.equals("json"))
		{
			return getJSONResultSetSize(format);
		}
		else if (format.format.equals("json_grid"))
		{
			return getJSONGridResultSetSize(format);
		}
		else if (format.format.equals("sql"))
		{
			return getSqlSize();
		}
		else
		{
			throw new SCException(SCProtocol.USEAGE_ERR, "Unsupported Format:[" + format.format + "]");
		}
	}
	
	public String getSerialisedResultSet() throws SCException
	{
		if (portableResultSet == null)
			createPortableResultSet();
		return portableResultSet;
	}
	
	public int getSerialisedResultSetSize() throws SCException
	{
		return portableResultSetSize == -1 ? (portableResultSetSize = getSerialisedResultSet().length()) : portableResultSetSize;
	}
	
	public String getJSONGridResultSet(Format customisations) throws SCException
	{
		if (jsonGridResultSet == null || !jsonGridResultSetCustomisations.equals(customisations))
			createJSONGridResultSet(customisations);

		return jsonGridResultSet.toString();
	}
	
	public int getJSONGridResultSetSize(Format customisations) throws SCException
	{
		return jsonGridResultSetSize == -1 || !jsonGridResultSetCustomisations.equals(customisations) ? (jsonGridResultSetSize = getJSONGridResultSet(customisations).length()) : jsonGridResultSetSize;
	}

	// Deprecated
	public String getJSONGridResultSet(boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
	{
		return getJSONGridResultSet(createJsonGridResultSetCustomisations(includeTitles, includeTypes, includeData));
	}
	
	// Deprecated
	public int getJSONGridResultSetSize(boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
	{
		return getJSONGridResultSetSize(createJsonGridResultSetCustomisations(includeTitles, includeTypes, includeData));
	}

	// Deprecated
	private Format createJsonGridResultSetCustomisations(boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
	{
		Format customisations = new Format("json_grid");
		customisations.includeTitle = includeTitles;
		customisations.includeType = includeTypes;
		customisations.includeData = includeData;

		return customisations;		
	}
	
	public String getJSONResultSet(Format customisations) throws SCException
	{
		if (jsonResultSet == null || !jsonResultSetCustomisations.equals(customisations));
			createJSONResultSet(customisations);
		
		if (jsonResultSetCustomisations.indent > 0)
			return jsonResultSet.toString(jsonResultSetCustomisations.indent);
		else
			return jsonResultSet.toString();
	}
	
	public int getJSONResultSetSize(Format customisations) throws SCException
	{
		return jsonResultSetSize == -1 || !jsonResultSetCustomisations.equals(customisations) ? (jsonResultSetSize = getJSONResultSet().length()) : jsonResultSetSize;
	}
	
	public String getJSONResultSet() throws SCException
	{
		return getJSONResultSet(new Format("json"));
	}
	
	public int getJSONResultSetSize() throws SCException
	{
		return getJSONResultSetSize(new Format("json"));
	}

	public String getCsvResultSet(Format customisations) throws SCException
	{
		if (csvResultSet == null || !csvResultSetCustomisations.equals(customisations))
			createCsvResultSet(customisations);
		return csvResultSet;
	}

	public int getCsvResultSetSize(Format customisations) throws SCException
	{
		return csvResultSetSize == -1 || !csvResultSetCustomisations.equals(customisations) ? (csvResultSetSize = getCsvResultSet(customisations).length()) : csvResultSetSize;
	}
	
	public String getSql() throws SCException
	{
		return sql==null ? "" : sql;
	}

	public int getSqlSize() throws SCException
	{
		return sql==null ? 0 : sql.length();
	}
	
	private void createNavigableResultSet() throws SCException
	{
		if (portableResultSet != null)
			portable2Navigable();
		else
			navigableResultSet = new ArrayList<Column>();
	}
	
	private void createPortableResultSet() throws SCException
	{
		portableResultSetSize = -1;
		
		if (navigableResultSet != null)
			navigable2Portable();
		else if (jsonGridResultSet != null)
			jsonGrid2Portable();
		else
			portableResultSet = "";
	}
	
	private void createJSONGridResultSet(Format customisations) throws SCException
	{
		jsonGridResultSetSize = -1;
		jsonGridResultSetCustomisations = customisations;
		
		if (navigableResultSet == null)
			createNavigableResultSet();

		navigable2JsonGrid();
	}

	private void createJSONResultSet(Format customisations) throws SCException
	{
		jsonResultSetSize = -1;
		jsonResultSetCustomisations = customisations;
		
		if (navigableResultSet == null)
			createNavigableResultSet();

		navigable2Json();
	}
	
	private void createCsvResultSet(Format customisations) throws SCException
	{
		csvResultSetSize = -1;
		csvResultSetCustomisations = customisations;
		
		if (navigableResultSet == null)
			createNavigableResultSet();
		
		navigable2Csv();
	}

	private void sql2Navigable(ResultSet sqlResultSet) throws SCException
	{
		navigableResultSet = new ArrayList<Column>();
		
		if (sqlResultSet != null)
		{
			try
			{
				ResultSetMetaData metaData = sqlResultSet.getMetaData();
				
				int columnCount = metaData.getColumnCount();
				
				for (int i=1; i<=columnCount; i++)
					navigableResultSet.add(new Column(metaData.getColumnLabel(i), metaData.getColumnType(i)));
	
				while(sqlResultSet.next())
					for (int i=0; i<columnCount; i++)
						navigableResultSet.get(i).add(sqlResultSet.getString(i+1));
			}
			catch (SQLException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected database error converting sql ResultSet to internal, navigable form.", e);
			}
		}
		
		close();
	}
	
	private void sql2Portable(ResultSet sqlResultSet) throws SCException
	{
		try
		{
			StringBuffer buf = new StringBuffer();
			
			if (sqlResultSet != null)
			{
				ResultSetMetaData metaData = sqlResultSet.getMetaData();
			
				int columnCount = metaData.getColumnCount();
				
				for (int c=1; c<=columnCount; c++)
					buf.append((c>1?PORTABLE_COL_SEPARATOR:"") + encode(metaData.getColumnLabel(c)));
				
				buf.append(PORTABLE_ROW_SEPARATOR);
	
				for (int c=1; c<=columnCount; c++)
					buf.append((c>1?PORTABLE_COL_SEPARATOR:"") + metaData.getColumnType(c));
				
				while(sqlResultSet.next())
				{
					buf.append(PORTABLE_ROW_SEPARATOR);
					
					for (int c=1; c<=columnCount; c++)
						buf.append((c>1?PORTABLE_COL_SEPARATOR:"") + encode(sqlResultSet.getString(c)));
				}
			}
			
			portableResultSet = buf.toString();
		}
		catch (SQLException e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected database error converting sql ResultSet to internal, portable form.", e);
		}
		
		close();
	}

	private void sql2JsonGrid(ResultSet sqlResultSet) throws SCException
	{
	    jsonGridResultSet = new JSONArray();
	    
	    try
	    {
		    ResultSetMetaData metaData = sqlResultSet.getMetaData();
		    int numColumns = metaData.getColumnCount();
		    
		    boolean includeTitles = jsonGridResultSetCustomisations.includeTitle;
		    boolean includeTypes = jsonGridResultSetCustomisations.includeType;
		    boolean includeData = jsonGridResultSetCustomisations.includeData;
		    
	    	if (includeTitles || includeTypes)
	    	{
		    	JSONArray namesRow = includeTitles ? new JSONArray() : null;
		    	JSONArray typesRow = includeTypes ? new JSONArray() : null;
		    	
			    for (int i=0; i<numColumns; i++)
			    {
			    	if (includeTitles)
			    		namesRow.put(metaData.getColumnLabel(i+1));
			    	
			    	if (includeTypes)
			    		typesRow.put(metaData.getColumnType(i+1));
			    }
			    
			    if (includeTitles)
			    	jsonGridResultSet.put(namesRow);
			    
			    if (includeTypes)
			    	jsonGridResultSet.put(typesRow);
	    	}
	    	
	    	if (includeData)
	    	{
			    JSONArray dataRow;
	
				String cellValue;
				
			    while(sqlResultSet.next())
			    {
			    	dataRow = new JSONArray();
		
			    	for (int i=1; i<=numColumns; i++) 
						if ((cellValue = sqlResultSet.getString(i)) == null)
							dataRow.put(JSONObject.NULL);
						else
							dataRow.put(cellValue);
						
			    	jsonGridResultSet.put(dataRow);
			    }
	    	}
	    }
	    catch (SQLException e)
    	{
	    	throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected database error converting sql ResultSet to JSONArray.", e);
    	}

	    close();
	}
	
	private void navigable2Portable()
	{
		StringBuffer portable = new StringBuffer();
		
		int colCount = navigableResultSet.size();
		
		if (colCount > 0)
		{
			int rowCount = navigableResultSet.get(0).size();
			
			for (int col=0; col<colCount; col++)
				portable.append((col>0?PORTABLE_COL_SEPARATOR:"") + encode(navigableResultSet.get(col).getName()));
			
			portable.append(PORTABLE_ROW_SEPARATOR);
			
			for (int col=0; col<colCount; col++)
				portable.append((col>0?PORTABLE_COL_SEPARATOR:"") + navigableResultSet.get(col).getType());
			
			for (int row=0; row<rowCount; row++)
			{
				portable.append(PORTABLE_ROW_SEPARATOR);
				
				for (int col=0; col<colCount; col++)
					portable.append((col>0?PORTABLE_COL_SEPARATOR:"") + encode(navigableResultSet.get(col).get(row)));
			}
		}
		
		portableResultSet = portable.toString();
	}

	private void navigable2JsonGrid()
	{
		jsonGridResultSet = new JSONArray();
		
		int colCount = navigableResultSet.size();
		
		if (colCount > 0)
		{
		    boolean includeTitles = jsonGridResultSetCustomisations.includeTitle;
		    boolean includeTypes = jsonGridResultSetCustomisations.includeType;
		    boolean includeData = jsonGridResultSetCustomisations.includeData;

			if (includeTitles || includeTypes)
			{
				JSONArray namesRow = includeTitles ? new JSONArray() : null;
				JSONArray typesRow = includeTypes ? new JSONArray() : null;

				for (int col=0; col<colCount; col++)
				{
					if (includeTitles)
						namesRow.put(navigableResultSet.get(col).getName());
					
					if (includeTypes)
						typesRow.put(navigableResultSet.get(col).getType());
				}
			
				if (includeTitles)
					jsonGridResultSet.put(namesRow);
				
				if (includeTypes)
					jsonGridResultSet.put(typesRow);
			}
			
			if (includeData)
			{
				int rowCount = navigableResultSet.get(0).size();
				
				JSONArray rowObject;
				String cellValue;
				
				for (int row=0; row<rowCount; row++)
				{
					rowObject = new JSONArray();
					
					for (int col=0; col<colCount; col++)
						if ((cellValue = navigableResultSet.get(col).get(row)) == null)
							rowObject.put(JSONObject.NULL);
						else
							rowObject.put(cellValue);
					
					jsonGridResultSet.put(rowObject);
				}
			}
		}
	}
	
	private void navigable2Json()
	{
		jsonResultSet = new JSONArray();
		
		int colCount = navigableResultSet.size();
		
		if (colCount > 0)
		{
			String [] columnNames = new String[colCount];
			int [] columnTypes = new int[colCount];
			
			for (int col=0; col<colCount; col++)
			{
				columnNames[col] = navigableResultSet.get(col).getName();
				columnTypes[col] = navigableResultSet.get(col).getType();
			}
			
			int rowCount = navigableResultSet.get(0).size();
			
			JSONObject rowObject;
			String cellValue;
			
			for (int row=0; row<rowCount; row++)
			{
				rowObject = new JSONObject();
				
				for (int col=0; col<colCount; col++)
				{
					if ((cellValue = navigableResultSet.get(col).get(row)) == null)
						rowObject.putOpt(columnNames[col], JSONObject.NULL);
					else
						rowObject.put(columnNames[col], cellValue);
				}
				
				jsonResultSet.put(rowObject);
			}
		}
	}
	
	private void navigable2Csv()
	{
		StringBuffer csv = new StringBuffer();
		String tmp;
		int colCount = navigableResultSet.size();
		
		if (colCount > 0)
		{
			boolean rowsExist = false;
			if (csvResultSetCustomisations.includeTitle)
			{
				for (int col=0; col<colCount; col++)
				{
					if (col>0)
						csv.append(csvResultSetCustomisations.columnSeparator);
					
					tmp = navigableResultSet.get(col).getName();
					
					if (csvResultSetCustomisations.titleCellEncoding.equalsIgnoreCase("none"))
						csv.append(tmp == null ? csvResultSetCustomisations.nullMarker : tmp);
					else
						csv.append(encode(tmp));
				}
				
				rowsExist = true;
			}
			
			if (csvResultSetCustomisations.includeType)
			{
				if (rowsExist)
					csv.append(csvResultSetCustomisations.rowSeparator);
			
				for (int col=0; col<colCount; col++)
					csv.append((col>0?csvResultSetCustomisations.columnSeparator:"") + navigableResultSet.get(col).getType());
				
				rowsExist = true;
			}
			
			if (csvResultSetCustomisations.includeData)
			{
				int rowCount = navigableResultSet.get(0).size();

				for (int row=0; row<rowCount; row++)
				{
					if (rowsExist)
						csv.append(csvResultSetCustomisations.rowSeparator);
					
					for (int col=0; col<colCount; col++)
					{
						if (col>0)
							csv.append(csvResultSetCustomisations.columnSeparator);
						
						try
						{
							tmp = navigableResultSet.get(col).get(row);
						}
						catch (IndexOutOfBoundsException e)
						{
							tmp = null;
						}
						
						if (csvResultSetCustomisations.dataCellEncoding.equalsIgnoreCase("none"))
							csv.append(tmp == null ? csvResultSetCustomisations.nullMarker : tmp);
						else
							csv.append(encode(tmp));
					}
					
					rowsExist = true;
				}
			}
		}
		
		csvResultSet = csv.toString();
	}

	private void portable2Navigable() throws SCException
	{
		navigableResultSet = new ArrayList<Column>();
		
		if (!portableResultSet.equals(""))
		{
			try
			{
				String [] rows = portableResultSet.split(PORTABLE_ROW_SEPARATOR);
				
				int rowCount = rows.length;
				
				String titlesRow = rows[0];
				String typesRow = rows[1];
				
				String [] titles = titlesRow.split(PORTABLE_COL_SEPARATOR);
				String [] types = typesRow.split(PORTABLE_COL_SEPARATOR);
				
				int colCount = titles.length;
				
				Column[] cols = new Column[colCount];
				
				for (int col=0; col<colCount; col++)
					cols[col] = new Column(decode(titles[col]), Integer.parseInt(types[col]));
				
				for (int row=2; row<rowCount; row++)
				{
					// Note : we can't use Java's String.split() function here - its not reliable if there are empty strings between the delimiter.
					// So, instead, we loop through the delimiter indices as we find them (there should always be one less than colCount).
					String rowString = rows[row];
					int startIndex = 0;
					int delimiterIndex = rowString.indexOf(PORTABLE_COL_SEPARATOR);
					int col = 0;
					while (delimiterIndex >= 0 && col<colCount)
					{
						cols[col++].add(decode(rowString.substring(startIndex, delimiterIndex)));
					
						startIndex = delimiterIndex + 1;
						delimiterIndex = rowString.indexOf(PORTABLE_COL_SEPARATOR, startIndex);
					}
					cols[colCount - 1].add(decode(rowString.substring(startIndex)));
				}
	
				for (int col=0; col<colCount; col++)
					navigableResultSet.add(cols[col]);
			}
			catch (Exception e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected error converting portable ResultSet to navigable ResultSet.", e);
			}
		}
	}
	
	private void jsonGrid2Portable()
	{
		StringBuffer buf = new StringBuffer();
		
		int r = 0;
		
		int rowCount = jsonGridResultSet.length();
		
		JSONArray row = jsonGridResultSet.getJSONArray(r++);
		
		int colCount = row.length();
		
		for (int col=0; col<colCount; col++)
			buf.append((col>0?PORTABLE_COL_SEPARATOR:"") + encode(row.getString(col)));

		row = jsonGridResultSet.getJSONArray(r++);

		buf.append(PORTABLE_ROW_SEPARATOR);
		
		for (int col=0; col<colCount; col++)
			buf.append((col>0?PORTABLE_COL_SEPARATOR:"") + row.getInt(col));

		String cellValueString;
		
		while (r<rowCount)
		{
			row = jsonGridResultSet.getJSONArray(r++); //
			
			buf.append(PORTABLE_ROW_SEPARATOR);
			
			for (int c=0; c<colCount; c++)
			{
				if (c>0)
					buf.append(PORTABLE_COL_SEPARATOR);
				
				try
				{
					cellValueString = row.getString(c);
				}
				catch (JSONException e)
				{
					cellValueString = null;
				}
				
				buf.append(encode(cellValueString));
			}
		}
		
		portableResultSet = buf.toString();		
	}
	
	public static String decode(String str)
	{
		return str.equalsIgnoreCase(PORTABLE_NULL_MARKER) ? null : HexData.hexStringToString(str);
	}
	
	public static String encode(String str)
	{
		return str == null ? PORTABLE_NULL_MARKER : HexData.stringToHexString(str);
	}
	
	class Column extends ArrayList<String>
	{
		private static final long serialVersionUID = -4897361578951128905L;
		
		String name;
		int type;
		
		public Column(String name, int type)
		{
			this.name = name;
			this.type = type;
		}
		
		public String getName()
		{
			return name;
		}
		
		public int getType()
		{
			return type;
		}
	}
	
	class Format
	{
		String format = "csv";
		boolean includeTitle = true;
		String titleCellEncoding = "none";
		boolean includeType = false;
		boolean includeData = true;
		String dataCellEncoding = "none";
		String columnSeparator = ",";
		String rowSeparator = "\n";
		String nullMarker = "NULL";
		int indent = 0;

		public Format(String fmt) throws SCException
		{
			fmt = fmt.trim();
			
			if (!fmt.equals(""))
			{
				if (fmt.equals("scapa") || fmt.equals("csv") || fmt.equals("json") || fmt.equals("json_grid") || fmt.equals("sql"))
					format = fmt;
				else
				{
					try
					{
						JSONObject custObj = new JSONObject(fmt);
						Iterator<String> custKeys = custObj.keys();
						String key;
						
						while (custKeys.hasNext())
						{
							key = custKeys.next().trim().toLowerCase();
														
							if (key.equals("format"))
								format = custObj.getString(key);
							else if (key.equals("include_title"))
								includeTitle = custObj.getBoolean(key);
							else if (key.equals("title_cell_encoding"))
								titleCellEncoding = custObj.getString(key);
							else if (key.equals("include_type"))
								includeType = custObj.getBoolean(key);
							else if (key.equals("include_data"))
								includeData = custObj.getBoolean(key);
							else if (key.equals("data_cell_encoding"))
								dataCellEncoding = custObj.getString(key);
							else if (key.equals("column_separator"))
								columnSeparator = custObj.getString(key);
							else if (key.equals("row_separator"))
								rowSeparator = custObj.getString(key);
							else if (key.equals("null_marker"))
								nullMarker = custObj.getString(key);
							else if (key.equals("indent"))
								indent = custObj.getInt(key);
						}
					}
					catch (JSONException e)
					{
						throw new SCException(SCProtocol.USEAGE_ERR, "Failed to parse format string as JSON object", e);
					}
				}
			}
		}
		
		public boolean equals(Format c)
		{
			if (format.equalsIgnoreCase(c.format))
			{
				// The format gives us the context for the customisation properties (whether they apply or not - if not we disregard them wrt equivalence).
				format = format.trim().toLowerCase();
				
				if (format.equals("csv"))							// Most of the customisation properties only apply to the CSV format
					return 		includeTitle == c.includeTitle
							&&	titleCellEncoding.equalsIgnoreCase(c.titleCellEncoding)
							&&	includeType == c.includeType
							&&	includeData == c.includeData
							&&	dataCellEncoding.equalsIgnoreCase(c.dataCellEncoding)
							&&	columnSeparator.equals(c.columnSeparator)
							&&	rowSeparator.equals(c.rowSeparator)
							&&	nullMarker.equals(c.nullMarker);
				else if (format.equals("json_grid"))				// A few apply to the JSON_GRID format
					return 		includeTitle == c.includeTitle
							&&	includeType == c.includeType
							&&	includeData == c.includeData;
				else if (format.equals("json"))						// One applies to the JSON format
					return indent != c.indent;
				else
					return true;									// But otherwise, customisation properties are irrelevant and ignored.
			}
			else
				return false;
		}
	}
	
	public void debug(String title)
	{
		System.out.println("");
		
		if (!Utilities.isBlank(title))
		{
			char[] line;
			int len = title.length();
			
			if (len < 16)
				len = 24;
			else
				len += 8;
			line = new char[len];
			for (int i=0; i<len; i++)
				line[i] = '=';
			
			System.out.println(title);
			System.out.println(new String(line));
		}
		
		try
		{
			System.out.println(getFormattedResultSet("csv"));
			//System.out.println("" + getRowCount() + " Rows");
		}
		catch(SCException e)
		{
			System.out.println("Error: " + e.getMessage());
		}
		
		System.out.println("");
	}
}
