package com.scapatech.ui.widgets.sections;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.events.ControlEvent;
import org.eclipse.swt.events.ControlListener;

import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;

public class SectionedForm extends PersistedSashForm
{
	static final int RESOLUTION = 1000;
	static final String MAXIMISED = "maximised";
	
	int MAX_OPEN_SECTIONS = 1;
	
	ArrayList<SectionedItem> itemsArrayList = new ArrayList<SectionedItem>();
	
	ArrayList<SectionedItem> longestOpen = new ArrayList<SectionedItem>();
	
	boolean [] maximised = new boolean[0];
	
	SectionedFormResizeListener resizeListener = new SectionedFormResizeListener();
	
	ScrolledComposite parentScrolledComposite;
	
	public SectionedForm(ScrolledComposite parent, String uniqueSettingsId, boolean [] defaultMaximised)
	{
		super(parent, SWT.VERTICAL, uniqueSettingsId, new int[0], false);
		
		maximised = defaultMaximised;
		
		getSettings().open();
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		boolean done = false;
		int i = 0;
		
		ArrayList<Boolean>tmp = new ArrayList<Boolean>();
		
		while (!done)
		{
			try
			{
				String key = MAXIMISED + "_" + i;
				
				done = settings.get(key) == null;
				
				if (!done)
					tmp.add(new Boolean(ScapaDialogSettings.getBoolean(settings, MAXIMISED + "_" + i, false)));
				
				i++;
			}
			catch (Exception e)
			{
				done = true;
			}
		}
		
		if (tmp.size() > 0)
		{
			maximised = new boolean[tmp.size()];
			
			for (i=0; i<maximised.length; i++)
				maximised[i] = tmp.get(i).booleanValue(); 
		}
		
		super.putDialogSettings(settings);		
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		for (int i=0; i<maximised.length; i++)
			settings.put(MAXIMISED + "_" + i, maximised[i]);
		
		super.getDialogSettings(settings);
	}
	
	public void sashesAdded()
	{
		//setMaximised();
		
		addResizeListener(true);
		
		super.sashesAdded();
	}
	
	public void applySettings()
	{
		setMaximised();
		
		super.applySettings();
	}
	
	void setMaximised()
	{
		int openCount = 0;
		
		SectionedItem [] sections = getItems();
		for (int i=0; i<sections.length; i++)
		{
			boolean open = false;
			
			if (i < maximised.length)
				open = maximised[i];
			
			if (open)
				if (openCount >= MAX_OPEN_SECTIONS)
					open = false;
			
			sections[i].setOpen(open);
			openCount += sections[i].getOpen() ? 1 : 0;
		}
		
		if (openCount == 0)
			sections[0].setOpen(true);
		
		maximised = new boolean[sections.length];
		for (int i=0; i<maximised.length; i++)
		{
			maximised[i] = sections[i].getOpen();
			
			if (maximised[i])
				pushLongestOpen(sections[i]);
		}
		
		((ScrolledComposite)getParent()).setMinHeight(getMinHeight());
	}
	
	public void setMaxOpenSections(int maxOpenSections)
	{
		MAX_OPEN_SECTIONS = maxOpenSections;
	}
	
	void addResizeListener(boolean add)
	{
		SectionedItem [] sections = getItems();
		
		for (int i=0; i<sections.length; i++)
			if (add)
				sections[i].addControlListener(resizeListener);
			else
				sections[i].removeControlListener(resizeListener);
	}
	
	class SectionedFormResizeListener implements ControlListener
	{
		public void controlMoved(ControlEvent arg0){}

		public void controlResized(ControlEvent arg0) 
		{
			addResizeListener(false);
			
			if (arg0.getSource() instanceof SectionedItem)
				setWeights((SectionedItem)arg0.getSource(), false);
			
			getSashForm().layout(true);
			
			addResizeListener(true);
		}
	}
	
	public int getMinHeight()
	{
		int minHeight = 0;
		
		SectionedItem[] items = getItems();
		
		for (int i=0; i<items.length; i++)
			minHeight += items[i].getOpen() ? items[i].getMinimumHeight() : items[i].getClosedHeight();
			
		return minHeight;
	}
	
	public void toggle(SectionedItem item)
	{
		item.setOpen(!item.getOpen());
		
		SectionedItem[] items = getItems();
		int maximisedCount = 0;
		for (int i=0; i<items.length; i++)
			maximisedCount += items[i].getOpen() ? 1 : 0;
		
		if (item.getOpen())
		{
			while (maximisedCount > MAX_OPEN_SECTIONS)
			{
				// Too many sections open, got to close one...
				
				SectionedItem closer = pullLongestOpen();
				
				for(int i=0; i<items.length && closer==null; i++)
					if (items[i].getOpen() && items[i] != item)
						closer = items[i];
				
				if (closer != null)
				{
					closer.setOpen(false);
					longestOpen.remove(closer);
					maximisedCount--;
				}
				else
					break;
			}
			
			pushLongestOpen(item);			
		}
		else
		{
			if (maximisedCount == 0)
			{
				// Need to have at least one section open...
				
				SectionedItem opener = null;
				
				for(int i=0; i<items.length && opener==null; i++)
					if (!items[i].getOpen() && items[i] != item)
						opener = items[i];
				
				if (opener != null)
				{
					opener.setOpen(true);
					pushLongestOpen(opener);
				}
			}

			item.setClosingHeight(item.getBounds().height);
			longestOpen.remove(item);
		}
		
		maximised = new boolean[items.length];
		for (int i=0; i<items.length; i++)
			maximised[i] = items[i].getOpen();
		
		
		addResizeListener(false);
		
		((ScrolledComposite)getParent()).setMinHeight(getMinHeight());
		((ScrolledComposite)getParent()).layout(true);

		setWeights(item, true);
		getSashForm().layout(true);
		
		getSettings().save();
		
		addResizeListener(true);
	}
	
	void pushLongestOpen(SectionedItem item)
	{
		while (longestOpen.size() >= MAX_OPEN_SECTIONS)
			longestOpen.remove(0);
		
		longestOpen.add(item);
	}
	
	SectionedItem pullLongestOpen()
	{
		if (longestOpen.size() > 0)
			return longestOpen.get(0);
		return null;
	}
	
	public boolean setWeights(SectionedItem changedSection, boolean toggled)
	{
		int [] weights = getSashForm().getWeights();
		
		int[] heights = new int[getSashForm().getWeights().length];
		
		int usedHeight = 0;
		
		boolean soaker = false;
		
		SectionedItem[] sections = getItems();
		
		int idyll = -1;
		
		// Populate the absolute minimum heights
		for (int i=0; i<sections.length; i++)
		{
			if (sections[i].getOpen())
			{
				if (changedSection != null && sections[i] == changedSection)
				{
					if (toggled)
					{
						heights[i] = sections[i].getClosingHeight();	// changedSection has been toggled open
						idyll = i;
					}
					else
						heights[i] = sections[i].getBounds().height;
					
					if (heights[i] == 0)
						heights[i] = sections[i].getDefaultHeight();
	
					if (heights[i] < sections[i].getMinimumHeight())
						heights[i] = sections[i].getMinimumHeight();
				}
				else
				{
					heights[i] = sections[i].getBounds().height;
					
					if (heights[i] < sections[i].getMinimumHeight())
						heights[i] = sections[i].getMinimumHeight();
					else
					{
						heights[i] = 0;
						soaker = true;
					}
				}
			}
			else
			{
				heights[i] = sections[i].getClosedHeight();
			}
			
			usedHeight += heights[i];
		}
		
		int minAvailableHeight = getAvailablePixels() - getMinHeight();
		
		if (idyll >= 0 && heights[idyll] > minAvailableHeight)
		{
			usedHeight -= heights[idyll];
			heights[idyll] = minAvailableHeight;
			usedHeight += heights[idyll];
		}
		
		if (!soaker)
		{
			if (changedSection != null && changedSection.getOpen())
			{
				int idx = indexOf(changedSection);
				
				if (idx >= 0)
				{
					usedHeight -= heights[idx];
					heights[idx] = 0;
					soaker = true;
				}
			}
			
			if (!soaker)
			{
				for (int i=0; i<sections.length; i++)
					if (sections[i].getOpen())
					{
						usedHeight -= heights[i];
						heights[i] = 0;
						soaker = true;
					}
				
				if (!soaker)
				{
					sections[0].setOpen(true);
					usedHeight -= heights[0];
					heights[0] = 0;
				}
			}
		}
		
		
		
		int availableHeight = getAvailablePixels() - usedHeight;
		
		int totalWeight = 0;
		for (int i=0; i<heights.length; i++)
			if (heights[i] == 0)
				totalWeight += weights[i];
		
		for (int i=0; i<heights.length; i++)
		{
			if (heights[i] == 0)
			{
				heights[i] = (int)(((float)weights[i]/totalWeight) * availableHeight);
				
				usedHeight += heights[i];
			}
		}
		
		totalWeight = 0;
		for (int i=0; i<heights.length; i++)
		{
			weights[i] = (int)(((float)heights[i]/usedHeight) * 1000);
			totalWeight += weights[i];
		}
		
		boolean invalid = false;
		
		for (int i=0; i<weights.length && !invalid; i++)
			invalid = weights[i] <= 0;
		
		if (!invalid)
		{
			int i=0;
			int diff = RESOLUTION - totalWeight;
			soaker = false;
			while (diff != 0 && i < weights.length)
			{
				if (sections[i].getOpen())
				{
					weights[i] += diff > 0 ? 1 : -1;
					
					diff -= diff > 0 ? 1 : -1;
					
					soaker = true;
				}
				
				i++;
				
				if (i == weights.length)
				{
					if (soaker)
						i= 0;
				}
			}
			
			for (i=0; i<weights.length && !invalid; i++)
				invalid = weights[i] <= 0;
			
			
			if (!invalid && !equalWeights(weights, getSashForm().getWeights()))
			{
				//System.out.println("Setting Weights - from " + getWeightsString(getSashForm().getWeights()) + " to " + getWeightsString(weights));
				
				getSashForm().setWeights(weights);
				
				return true;
			}
		}
		
		return true;
	}
	
	SectionedItem [] getItems()
	{
		return itemsArrayList.toArray(new SectionedItem[itemsArrayList.size()]);
	}
	
	public int indexOf(SectionedItem item)
	{
		int index = -1;
		
		SectionedItem [] sections = getItems();
		
		for (int i=0; i<sections.length && index == -1; i++)
			if (sections[i] == item)
				index = i;
		
		return index; 
	}
	
	int getAvailablePixels()
	{
		return getClientArea().height - ((getSashForm().getWeights().length - 1) * getSashForm().getSashWidth());		
	}
	
	public void addItem(SectionedItem item)
	{
		itemsArrayList.add(item);
	}
}
