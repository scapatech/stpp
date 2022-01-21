package com.scapatech.ui.widgets;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.events.ControlEvent;
import org.eclipse.swt.events.ControlListener;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;

import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;

public class PersistedSashForm extends Composite implements IDialogSettingsProvider, ControlListener
{
	static final int RESOLUTION = 1000;
	static final String WEIGHTS = "weights";
	
	protected int [] weights = new int[0];
	
	ScapaDialogSettings settings;
	
	Control autoResizeDisabledControl;
	int autoResizeDisabledControlSize;
	
	SashForm sashForm;
	
	String uniqueSettingsId;
	
	public PersistedSashForm(Composite parent, int style, String settingsId)
	{
		this(parent, style, settingsId, new int[0]);
	}
	
	public PersistedSashForm(Composite parent, int style, String settingsId, int[] weights)
	{
		this(parent, style, settingsId, weights, true);
	}
	
	public PersistedSashForm(Composite parent, int style, String settingsId, int[] weights, boolean openSettings)
	{
		this(parent, style, weights);
		
		this.uniqueSettingsId = settingsId;
		
		if (openSettings)
			getSettings().open();
	}
	
	public PersistedSashForm(Composite parent, int style, int[] weights)
	{
		super(parent, SWT.NONE);
		setLayout(new FillLayout());
		
		sashForm = new SashForm(this, style);
		sashForm.setSashWidth(5);
		
		this.weights = weights;
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		
		settings = null;
		
		getSettings().open();
		
		applySettings();
	}
	
	public void setDisabledAutoResizeControl(Control control)
	{
		autoResizeDisabledControl = control;
	}
	
	public SashForm getSashForm()
	{
		return sashForm;
	}
	
	public void sashesAdded()
	{
		applySettings();
		
		Control [] children = getSashForm().getChildren();
		
		for (int i=0; i<children.length; i++)
		{
			children[i].removeControlListener(this);
			children[i].addControlListener(this);
		}
		
		getSashForm().addControlListener(this);
	}
	
	public void applySettings()
	{
		try
		{
			/*StringBuffer buffy = new StringBuffer();
			for (int i=0; i<weights.length;i++)
				buffy.append((i==0?"":",") + weights[i]);
			System.out.println(getClass().getSimpleName() + ".applySettings(" + buffy.toString() + ")");*/
			
			if (weights.length > 0)
				getSashForm().setWeights(weights);
		}
		catch (Throwable t)
		{
			//t.printStackTrace();
		}
	}

	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		boolean done = false;
		int i = 0;
		
		ArrayList<Integer>tmp = new ArrayList<Integer>();
		
		while (!done)
		{
			int weight = ScapaDialogSettings.getInt(settings, WEIGHTS + "_" + i++, -1);
			
			if (weight >= 0)
				tmp.add(new Integer(weight));
			else
				done = true;
		}
		
		if (tmp.size() > 0)
		{
			weights = new int[tmp.size()];
			
			for (i=0; i<weights.length; i++)
			{
				weights[i] = tmp.get(i).intValue(); 
			}
		}
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		for (int i=0; i<weights.length; i++)
			settings.put(WEIGHTS + "_" + i, weights[i]);
	}

	public void controlMoved(ControlEvent arg0) {}

	public void controlResized(ControlEvent arg0) 
	{
		int [] oldWeights = weights;
		
		Control src = (Control)arg0.getSource();
		
		boolean srcIsChild = false;
		
		//int oldSize = (getSashForm().getOrientation() == SWT.HORIZONTAL ? getSashForm().getClientArea().width : getSashForm().getClientArea().height) - (getSashForm().getSashWidth() * (weights.length - 1)) - 1;
		//System.out.println(getSashForm().getClass().getSimpleName() + " - old height:[" + oldSize + "]");
		
		Control [] controls = getSashForm().getChildren();
		for (int i=0; i<controls.length && !srcIsChild; i++)
			srcIsChild = src == controls[i];
				
		//for (int i=0; i<controls.length && !srcIsChild; i++)
		//	System.out.println(controls[i].getClass().getSimpleName() + " - old height:[" + controls[i].getBounds().height + "]");

		if (src == getSashForm())
		{
			//Control [] controls = getSashForm().getChildren();
			for (int i=0; i<controls.length; i++)
			{
				controls[i].removeControlListener(this);
			}
			
			setAutoResizeWeights();
			
			for (int i=0; i<controls.length; i++)
				controls[i].addControlListener(this);
		}
		else if (autoResizeDisabledControl != null && src == autoResizeDisabledControl)
		{
			autoResizeDisabledControlSize = getSashForm().getOrientation() == SWT.HORIZONTAL ? src.getBounds().width : src.getBounds().height;
		}
	
		weights = getSashForm().getWeights();
		
		//for (int i=0; i<controls.length && !srcIsChild; i++)
		//	System.out.println(controls[i].getClass().getSimpleName() + " - new height:[" + controls[i].getBounds().height + "]");

		//System.out.println(src.getClass().getSimpleName() + " resized - old weights:[" + getWeightsString(oldWeights) + "], new weight:[" + getWeightsString(weights) + "]");
		
		if (!equalWeights(weights, oldWeights) && srcIsChild)
		{
			//System.out.println("Saving dialog settings...");
			
			ScapaDialogSettings settings = getSettings();
			
			if (settings != null)
			try
			{
				getSettings().save();
			}
			catch (Throwable t)
			{
				t.printStackTrace();
			}
		}
	}
	
	void setAutoResizeWeights()
	{
		if (autoResizeDisabledControl != null && autoResizeDisabledControlSize > 0)
		{
			int [] weights = getSashForm().getWeights();
			
			int totalSize = (getSashForm().getOrientation() == SWT.HORIZONTAL ? getSashForm().getClientArea().width : getSashForm().getClientArea().height) - (getSashForm().getSashWidth() * (weights.length - 1)) - weights.length;
		
			Control [] children = getSashForm().getChildren();
			
			int usedWeight = 0;
			int totalUsedWeight = 0;
		
			for (int i=0; i<weights.length; i++)
			{
				if (children[i] == autoResizeDisabledControl)
				{
					usedWeight = (int)(((float)autoResizeDisabledControlSize/totalSize) * 1000);
					
					if (usedWeight > 50 && usedWeight < 950)
						weights[i] = usedWeight;
					else
						return; // abandon
				}
				else
					totalUsedWeight += weights[i];
			}
			
			int totalWeight = 0;
			boolean invalid = false;
			
			for (int i=0; i<weights.length && !invalid; i++)
			{
				if (children[i] != autoResizeDisabledControl)
					weights[i] = (int)(((float)weights[i]/totalUsedWeight) * (1000 - usedWeight));
				
				if (weights[i] > 0)
					totalWeight += weights[i];
				else
					invalid = true;
			}
			
			
			if (!invalid)
			{
				int i=0;
				int diff = RESOLUTION - totalWeight;
				boolean soaker = false;
				
				while (diff != 0 && i < weights.length)
				{
					if (children[i] != autoResizeDisabledControl)
					{
						weights[i] += diff > 0 ? 1 : -1;
						
						diff -= diff > 0 ? 1 : -1;
						
						soaker = true;
					}
					
					i++;
					
					if (i == weights.length)
						if (soaker)
							i= 0;
				}
				
				for (i=0; i<weights.length && !invalid; i++)
					invalid = weights[i] <= 0;
				
				if (!invalid && !equalWeights(weights, getSashForm().getWeights()))
				{
					//System.out.println("Setting PSF Weights - from " + getWeightsString(getSashForm().getWeights()) + " to " + getWeightsString(weights));
					
					getSashForm().setWeights(weights);
					getSashForm().layout();
				}
			}
		}
	}
	
	protected boolean equalWeights(int [] w1, int [] w2)
	{
		if (w1.length != w2.length)
			return false;
		
		for (int i=0; i<w1.length; i++)
			if (w1[i] != w2[i])
				return false;
		
		return true;
	}
	
	String getWeightsString(int [] weights)
	{
		StringBuffer buffy = new StringBuffer();
		
		for (int i=0; i<weights.length; i++)
			buffy.append((i==0?"":",") + weights[i]);
		
		return buffy.toString();
	}
}
