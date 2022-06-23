package com.scapatech.ui.widgets.treeble;

import java.util.ArrayList;

import org.eclipse.jface.viewers.ColumnViewer;
import org.eclipse.swt.graphics.GC;

public class TreebleLayoutManager
{
	boolean compress = true;
	
	TreebleColumn [] columns = new TreebleColumn[]{new TreebleColumn()};
	
	Treeble treeble;
	
	public TreebleLayoutManager(){}
	
	public TreebleLayoutManager(Treeble treeble)
	{
		this();
		
		setTreeble(treeble);
	}
	
	public TreebleLayoutManager(Treeble treeble, boolean compress)
	{
		this(treeble);
		setCompress(compress);
	}
	
	public void layout()
	{
		layout(-1);
	}
	
	public void layout(int column)
	{
		if (columns.length > 0)
		{
			int [] newWidths = getCurrentColumnWidths();
			
			for (int i=0; i<newWidths.length; i++)
				if (newWidths[i] >= Treeble.EXTRA_COLUMN_WIDTH)
					newWidths[i] -= Treeble.EXTRA_COLUMN_WIDTH;
			
			int availableSpace = getTreeble().getViewerClientArea().width - (newWidths.length * Treeble.EXTRA_COLUMN_WIDTH);
			
			int [] minWidths = new int [newWidths.length];
			
			try
			{
				GC gc = new GC(getTreeble());
				
		    	ArrayList<Integer> expandableColumnIndices = new ArrayList<Integer>();
			    	
				for (int i=0; i<newWidths.length; i++)
				{
					try
					{
						int contentWidth = columns[i].getContentWidth();
						
						int titleWidth = 10;//!getColumnHeadersVisible() ? 10 : gc.stringExtent(columns[i].getTitle()).x;
						
						if (getColumnHeadersVisible())
							titleWidth = gc.stringExtent(columns[i].getTitle()).x + ((treeble.getColumnHeaderImage(i)==null)?0:25); 
						
						if (contentWidth < titleWidth)
							contentWidth = titleWidth;
						
						switch (columns[i].getExpand())
						{
							case TreebleColumn.EXPAND_AUTO:
								expandableColumnIndices.add(new Integer(i));
								newWidths[i] = titleWidth;
								minWidths[i] = titleWidth;
								break;
	
							case TreebleColumn.EXPAND_USER:
								if (columns[i].getUsersize() - Treeble.EXTRA_COLUMN_WIDTH > 0)
								{
									newWidths[i] = columns[i].getUsersize() - Treeble.EXTRA_COLUMN_WIDTH;
									columns[i].setUsersize(0);
								}
								else
								{
									if (columns[i].getAutosize())
										newWidths[i] = newWidths[i] > contentWidth ? newWidths[i] : contentWidth;
									else
										newWidths[i] = newWidths[i] > titleWidth ? newWidths[i] : titleWidth;
								}
									
								minWidths[i] = newWidths[i];
								break;
	
							case TreebleColumn.EXPAND_NONE:
								newWidths[i] = columns[i].getAutosize() ? contentWidth : titleWidth;
								minWidths[i] = newWidths[i];
								break;
						}
					}
					catch (Throwable t){}
				}
				
				// if none of the columns are expandable then treat last column as expandable
				if (expandableColumnIndices.size() == 0)
					expandableColumnIndices.add(new Integer(newWidths.length - 1));
				
				gc.dispose();
				
				int newWidthTotal = 0;
				for (int i=0; i<newWidths.length; i++)
					newWidthTotal += newWidths[i];
				
				int newWidthExpanded = 0;
				
				for (int i=0; i<expandableColumnIndices.size(); i++)
					newWidthExpanded += newWidths[expandableColumnIndices.get(i).intValue()];
				//for (int i=0; i<newWidths.length; i++)
				//	newWidthExpanded += columns[i].getExpand() == TreebleColumn.EXPAND_AUTO ? newWidths[i] : 0;
				
				if (newWidthTotal < availableSpace || true)
				{
					int newExpandableSpace = newWidthExpanded + (availableSpace - newWidthTotal);
					
					int remainder = newExpandableSpace;
					
					for (int i=0; i<(expandableColumnIndices.size() - 1); i++)
					{
						float weight = (float)newWidths[expandableColumnIndices.get(i).intValue()]/newWidthExpanded;
						
						int newWidth = (int)(weight * newExpandableSpace);
						
						newWidths[expandableColumnIndices.get(i).intValue()] = newWidth;
						
						remainder -= newWidth;
					}
					
					newWidths[expandableColumnIndices.get(expandableColumnIndices.size() - 1).intValue()] = remainder;
				}
				
				for (int i=0; i<newWidths.length; i++)
					if (newWidths[i] < minWidths[i])
						newWidths[i] = minWidths[i];
				
			}
			catch (Exception e){}
			
			for (int i=0; i<newWidths.length; i++)
				newWidths[i] += Treeble.EXTRA_COLUMN_WIDTH;
			
			if (!equals(newWidths, getCurrentColumnWidths()))
			{
				if (getTreeble().DEBUG)
				{
					int [] currentWidths = getCurrentColumnWidths();
					
					String className = getTreeble().getClass().getName();
					className = className.substring(className.lastIndexOf('.') + 1);
					
					StringBuffer buffy = new StringBuffer(className + " [");
					
					for (int i=0; i<currentWidths.length; i++)
						buffy.append((i==0 ? "":", ") + (currentWidths[i] != currentWidths[i] ? currentWidths[i] + "->" + currentWidths[i] : currentWidths[i]));
					buffy.append("] " + (column < 0 ? "AUTO" : ("USER:COL[" + column + "]")));
					
					System.out.println(buffy.toString());
				}
				
				setCurrentColumnWidths(newWidths);
			}
		}
	}
	
	public TreebleColumn getTreebleColumn(int column)
	{
		return (TreebleColumn)columns[column].clone();
	}
	
	private int [] getCurrentColumnWidths()
	{
		int [] widths = new int[0];

		if (getViewer() != null && getViewer().getColumnProperties() != null)
		{
			widths = new int[getViewer().getColumnProperties().length];
			
			for (int i=0; i<widths.length; i++)
				widths[i] = getTreeble().getColumnWidth(i);
		}
				
		return widths;
	}
	
	private void setCurrentColumnWidths(int [] widths)
	{
		//getTreeble().removeTreebleListeners();
		
		for (int i=0; i<widths.length; i++)
			if (getTreeble().getColumnWidth(i) != widths[i])
				getTreeble().setColumnWidth(i, widths[i]);
		
		//getTreeble().addTreebleListeners();
	}
	
	
	public Treeble getTreeble()
	{
		return treeble;
	}
	
	public void setTreeble(Treeble treeble)
	{
		this.treeble = treeble;
	}

	public void setColumns(TreebleColumn [] columns)
	{
		//if (!equals(this.columns, columns))
		{
			this.columns = columns;

			createColumns();
		}
	}
	
	public void setColumns(String [] columnNames)
	{
		TreebleColumn [] columns = new TreebleColumn[columnNames.length];
		
		for (int i=0; i<columns.length; i++)
			columns[i] = new TreebleColumn(columnNames[i]);

		setColumns(columns);
	}

	public void setCompress(boolean compress)
	{
		this.compress = compress;
	}
	
	public boolean getCompress()
	{
		return compress;
	}
	
    private void createColumns()
    {
    	getTreeble().removeColumns();
    	
    	String [] columnNames = new String[columns.length];
    	
    	for (int i=0; i<columnNames.length; i++)
    		columnNames[i] = columns[i].getTitle();
    		 
    	getViewer().setColumnProperties(columnNames);
    	getTreeble().addColumns();
    }
    
	private ColumnViewer getViewer()
	{
		return getTreeble().getViewer();
	}
	
	private boolean getColumnHeadersVisible()
	{
		return getTreeble().getColumnHeadersVisible();
	}
	
    public void refreshLongestVisibleContent()
    {
    	if (columns.length > 1)
    	{
    		boolean autoSize = false;
    	
        	for (int i=0; i<columns.length && !autoSize; i++)
        		autoSize = columns[i].getAutosize();

	    	if (autoSize)
	    	{
	        	//Object [] elements = getTreeble().getElements(null);
	        	//Object [] visibleElements = getTreeble().getVisibleElements();

	    		Object [] elements = getTreeble().getCachedElements();
		    	Object [] visibleElements = getTreeble().getCachedVisibleElements();
		    	
		    	for (int i=0; i<columns.length; i++)
		    		if (columns[i].getAutosize())
		    			columns[i].setContentWidth(getTreeble().getContentWidth(i, elements) + getTreeble().getMaxImageWidth(visibleElements, i));
	    	}
    	}
    }
    
	private static boolean equals(TreebleColumn [] a, TreebleColumn[] b)
	{
		if (a == null && b == null)
			return true;

		if ((a == null && b != null) || (a != null && b == null))
			return false;
		
		if (a.length != b.length)
			return false;
		
		for (int i=0; i<a.length; i++)
			if (!a[i].equals(b[i]))
				return false;
		
		return true;
	}

	private static boolean equals(int [] a, int[] b)
	{
		if (a.length != b.length)
			return false;
		
		for (int i=0; i<a.length; i++)
			if (a[i] != b[i])
				return false;
		
		return true;
	}
}
