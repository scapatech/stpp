package com.scapatech.ui.widgets.treeble;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;

public class TreebleColumn
{
	public static final int EXPAND_AUTO = 0;	// Automatically expands to fill available space (weightings are maintained automatically)
	public static final int EXPAND_USER = 1;	// Expands in direct response to user
	public static final int EXPAND_NONE = 2;	// Never expands
	
	public static final int MIN_TITLE = 0;		// Must always be at least wide enough to display title
	public static final int MIN_CONTENTS = 1;	// Must always be at least wide enough to display all visible contents
	
	private String [] titles = new String[]{"Column"};
	
	private int style = SWT.LEFT;
	
	private int expand = EXPAND_USER;
	private boolean autosize = false;
	private int usersize = 0;
	
	private int contentWidth;
	
	private Image image = null;
	
	public TreebleColumn(){}

	public TreebleColumn(String [] titles)
	{
		this();
		this.titles = getCopy(titles);
	}
	
	public TreebleColumn(String title)
	{
		this(new String[]{title});
	}
	
	public TreebleColumn(String [] titles, int expand, boolean autosize)
	{
		this(titles);
		setExpand(expand);
		setAutosize(autosize);
	}
	
	public TreebleColumn(String title, int expand, boolean autosize)
	{
		this(new String[]{title}, expand, autosize);
	}
	
	public TreebleColumn(String [] titles, int expand, boolean autosize, int usersize)
	{
		this(titles, expand, autosize);
		setUsersize(usersize);
	}

	public TreebleColumn(String title, int expand, boolean autosize, int usersize)
	{
		this(new String[]{title}, expand, autosize, usersize);
	}
	
	public void setStyle(int style)
	{
		if (style == SWT.LEFT || style == SWT.RIGHT || style == SWT.CENTER)
			this.style = style;
	}

	public int getStyle()
	{
		return style;
	}
	
	public void setExpand(int expand)
	{
		if (expand >= EXPAND_AUTO && expand <= EXPAND_NONE)
			this.expand = expand; 
	}
	
	public int getExpand()
	{
		return expand;
	}
	
	public void setAutosize(boolean autosize)
	{
		this.autosize = autosize;
	}
	
	public boolean getAutosize()
	{
		return autosize;
	}
	
	public void setUsersize(int usersize)
	{
		this.usersize = usersize;
	}
	
	public int getUsersize()
	{
		return usersize;
	}

	public String getTitle()
	{
		return titles[0];
	}
	
	public String [] getTitles()
	{
		return getCopy(titles);
	}
	
	public void setTitle(String title)
	{
		titles[0] = title;
	}
	
	public Image getImage()
	{
		return image;
	}
	
	public void setImage(Image image)
	{
		this.image = image;
	}
	
	public int getContentWidth()
	{
		return contentWidth;
	}
	
	public void setContentWidth(int contentWidth)
	{
		this.contentWidth = contentWidth;
	}
	
	private String [] getCopy(String [] source)
	{
		String [] copy = new String[source.length];
		System.arraycopy(source, 0, copy, 0, source.length);
		return copy;
	}
	
	public Object clone()
	{
		return new TreebleColumn(getTitles(), getExpand(), getAutosize());
	}
	
	public boolean equals(Object object)
	{
		try
		{
			TreebleColumn tc = (TreebleColumn)object;
			
			if (getStyle() != tc.getStyle())
				return false;
			
			if (getAutosize() != tc.getAutosize())
				return false;
			
			if (getUsersize() != tc.getUsersize())
				return false;
			
			if (getExpand() != tc.getExpand())
				return false;
			
			if (!equalTitles(tc.getTitles()))
				return false;
			
			if(!getImage().equals(tc.getImage()))
				return false;	
		}
		catch (Exception e)
		{
			return false;
		}
		
		return true;
	}
	
	private boolean equalTitles(String [] titles)
	{
		if (this.titles.length != titles.length)
			return false;
		
		for (int i=0; i<titles.length; i++)
			if (!this.titles[i].equals(titles[i]))
				return false;
		
		return true;
	}
}
