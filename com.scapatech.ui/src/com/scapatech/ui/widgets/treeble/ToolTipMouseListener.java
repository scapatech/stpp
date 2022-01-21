package com.scapatech.ui.widgets.treeble;

import java.util.ArrayList;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StyleRange;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.events.FocusAdapter;
import org.eclipse.swt.events.FocusEvent;
import org.eclipse.swt.events.FocusListener;
import org.eclipse.swt.events.KeyAdapter;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.Tree;
import org.eclipse.swt.widgets.Widget;

import com.scapatech.ui.ScapaUIPlugin;

public class ToolTipMouseListener implements Listener
{	
	private Shell popupShell = null;
	private int tooltipWidth = 400;
	private static final String NEWLINE = "\n";
	//private static final String SPACER = "________________";
	//private static String FOCUS_HINT = ITSAUIPlugin.getString("FOCUS_HINT");
	private Rectangle bounds = null;
	private boolean focus = false;
	
	Treeble adapter;
	
	public ToolTipMouseListener(Treeble adapter)
	{
		this.adapter = adapter;
	}
	
	public void handleEvent(Event event) 
	{
		if (event.type == SWT.MouseHover)
		{
			int column = adapter.getColumn(new Point(event.x, event.y));
			
			if (column >= 0)
			{
				if (popupShell != null && !popupShell.isDisposed())
				{
					popupShell.dispose();
					popupShell = null;
				}
				
				focus = false;
				
				popupShell = new Shell (adapter.getShell(), SWT.ON_TOP | SWT.TOOL);
				popupShell.setLayout(new GridLayout());
				((GridLayout)popupShell.getLayout()).marginHeight = 5;
				((GridLayout)popupShell.getLayout()).marginWidth = 5;
				popupShell.setForeground(adapter.getDisplay().getSystemColor(SWT.COLOR_INFO_FOREGROUND));
				popupShell.setBackground(adapter.getDisplay().getSystemColor(SWT.COLOR_INFO_BACKGROUND));
				
				StyledText text = new StyledText(popupShell, SWT.WRAP);
				text.setLayoutData(new GridData(GridData.FILL_BOTH));
				((GridData)text.getLayoutData()).widthHint = tooltipWidth;
				text.setEditable(false);
				text.setForeground(adapter.getDisplay().getSystemColor(SWT.COLOR_INFO_FOREGROUND));
				text.setBackground(adapter.getDisplay().getSystemColor(SWT.COLOR_INFO_BACKGROUND));
				
				//event.widget.addKeyListener(keyListener);
				event.widget.addListener(SWT.MouseMove, disposeOnExitListener);
				event.widget.addListener(SWT.MouseExit, exitListener);				
				text.addFocusListener(focusListener);
				
				Point displayPoint = new Point(0,0);
				
				if (event.widget instanceof Tree)
					displayPoint = ((Tree)event.widget).toDisplay(event.x, event.y);
				else if (event.widget instanceof Table)
					displayPoint = ((Table)event.widget).toDisplay(event.x, event.y);

				bounds = new Rectangle(event.x-10, event.y-10, event.x+10, event.y+10);
				int xmax = event.widget.getDisplay().getBounds().width;
				int x = Math.min(displayPoint.x-1, xmax - tooltipWidth);
				int y = displayPoint.y + 20;
				
				popupShell.setLocation(x, y);
	
				text.setWordWrap(true);	
				
				try
				{
					formatText(text, adapter.getElement(new Point(event.x, event.y)), column);
					
					popupShell.pack();
					popupShell.setVisible (true);
				}
				catch (Exception e)
				{
					System.out.println("Bingo");
					e.printStackTrace();
				}
			}
		}	
	}		
	
	private void formatText(StyledText text, Object o, int column)
	{
		formatText(text, o, column, true);
	}
	
	private void formatText(StyledText text, Object o, int column, boolean showFocus)
	{
		StringBuffer buffer = new StringBuffer();
		ArrayList rangeList = new ArrayList();
		int start = 0;
		int end = 0;
		
		buffer.append(adapter.getToolTipTitle(o, column));
		end = buffer.length();

		StyleRange range = new StyleRange();
		range.fontStyle = SWT.BOLD;
		range.underline = true;
		range.start = start;
		range.length = end - start;
		rangeList.add(range);
		
		buffer.append(NEWLINE).append(NEWLINE);
		
		start = buffer.length();			
		buffer.append(ScapaUIPlugin.getString("NAME") + ":").append(NEWLINE);
		end = buffer.length();
		
		range = new StyleRange();
		range.fontStyle = SWT.BOLD;
		range.start = start;
		range.length = end - start;
		rangeList.add(range);			
		
		buffer.append(adapter.getToolTipName(o, column)).append(NEWLINE).append(NEWLINE);
		
		start = buffer.length();
		buffer.append(ScapaUIPlugin.getString("DESCRIPTION") + ":").append(NEWLINE);
		end = buffer.length();
													
		range = new StyleRange();
		range.fontStyle = SWT.BOLD;
		range.start = start;
		range.length = end - start;			
		rangeList.add(range);
		
		buffer.append(adapter.getToolTipDescription(o, column)).append(NEWLINE);
		
		/*
		if (showFocus)
		{
			buffer.append(SPACER).append(NEWLINE);
			start = buffer.length();
			buffer.append(FOCUS_HINT);
			end = buffer.length();		

			range = new StyleRange();
			range.fontStyle = SWT.ITALIC;
			range.start = start;			
			range.length = end-start;
			rangeList.add(range);
		}
		*/
		
		StyleRange [] ranges = new StyleRange[rangeList.size()];		
		rangeList.toArray(ranges);		
		text.setText(buffer.toString());		
		text.setStyleRanges(ranges);
	}
	
	
	final Listener exitListener = new Listener()
	{
		public void handleEvent(Event event) 
		{
			if (event.type == SWT.MouseMove)
			{
				if (bounds != null && focus == false)
				{
					Point p = new Point(event.x, event.y);
					if (bounds.contains(p))						
					{
						((Tree) event.widget).removeListener(SWT.MouseMove, this);
						((Tree) event.widget).removeListener(SWT.MouseExit, this);						
						popupShell.dispose();
					}
				}
			}
			else if (event.type == SWT.MouseExit)
			{
				if (focus == false)
					popupShell.dispose();
			}						
		}	
	};
	
	final KeyListener keyListener = new KeyAdapter()
	{
		public void keyReleased(KeyEvent e) 
		{
			if (e.keyCode == SWT.F2)
			{
				focus = true;
				popupShell.setFocus();				
				popupShell.addFocusListener(focusListener);				
				
				Tree tree = (Tree) e.getSource();
				tree.removeKeyListener(this);
			}
		}
	};
	
	final FocusListener focusListener = new FocusAdapter()
	{
		public void focusLost(FocusEvent e) 
		{
			if (popupShell != null && !popupShell.isDisposed())
				popupShell.dispose();
		}		
	};
	
	final Listener disposeOnExitListener = new Listener () 
	{
		public void handleEvent (Event event) 
		{
			Widget widget = (Widget) event.widget;
			Shell shell;
			if (widget instanceof Control)
				shell = ((Control) widget).getShell();
			else
				shell = widget.getDisplay().getActiveShell();			
			switch (event.type) 
			{
				case SWT.MouseExit:
					if (shell != null)
					{
						if (focus == false)
							shell.dispose ();
						break;
					}
			}
		}
	};			    
}
