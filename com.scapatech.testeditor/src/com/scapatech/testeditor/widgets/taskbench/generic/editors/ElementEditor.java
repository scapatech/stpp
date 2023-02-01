package com.scapatech.testeditor.widgets.taskbench.generic.editors;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.ToolBarManager;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.events.ControlAdapter;
import org.eclipse.swt.events.ControlEvent;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.VerifyEvent;
import org.eclipse.swt.events.VerifyListener;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.CoolBar;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMTimer;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;

public class ElementEditor extends Composite 
{
	protected static final int MAX_WRAP = 5120;
	
	protected TEMElement element;
	
	protected Label imageLabel;
	protected ScrolledComposite scrolledComposite;
	protected Label typeLabel;
	protected Label titleLabel;
	protected Composite titlePanel;	
	protected Composite content;
	protected Composite northPanel;
	protected Composite centerPanel;
	
	protected CoolBar coolBar;
	
	protected ScapaTreeSection section;
	
	public ElementEditorNumericVerifyListener numericVerifyListener;
	public ElementEditorDoubleVerifyListener doubleVerifyListener;
	
	protected int SINGLE_MULTI = SWT.SINGLE;
	
	Font boldFont;
	
	public ElementEditor(Composite parent, TEMElement element, ScapaTreeSection section)
	{
		super(parent, SWT.NONE);
		
		this.element = element;
		
		setScapaTreeSection(section);
		
		if (getScapaTreeSection() != null)
			SINGLE_MULTI = getScapaTreeSection().getSearchDialog() != null ? SWT.MULTI : SWT.SINGLE;
		
		setBackground(parent.getBackground());
		//setBackground(getDisplay().getSystemColor(SWT.COLOR_CYAN));
		setLayout(new GridLayout());
		((GridLayout)getLayout()).horizontalSpacing = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginWidth = 0;

		numericVerifyListener = new ElementEditorNumericVerifyListener();
		doubleVerifyListener = new ElementEditorDoubleVerifyListener();
		
		if (getScapaTreeSection() != null)
		{
			ToolBarManager manager = new ToolBarManager(SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.HORIZONTAL);
			manager.createControl(this);
			manager.getControl().setBackground(parent.getBackground());
			getScapaTreeSection().fillContextToolBar(manager);
			manager.update(true);
		}

		/*
		ToolBarManager manager = new ToolBarManager(SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.HORIZONTAL);
		section.fillContextToolBar(manager);

		coolBar = new CoolBar(this, SWT.FLAT | SWT.BORDER | SWT.SHADOW_OUT);
		coolBar.setLayoutData(new GridData(GridData.FILL_HORIZONTAL | GridData.VERTICAL_ALIGN_FILL));
		coolBar.setBackground(parent.getBackground());
		//coolBar.addControlListener(new EEControlAdapter());
		
		ToolBarManager current = new ToolBarManager(SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.HORIZONTAL);
	    for (int i=0; i<manager.getItems().length; i++) 
	    {
	    	IContributionItem item = manager.getItems()[i];
	    	
	    	if (item instanceof ActionContributionItem)
	    	{
	    		current.add(item);
	    	}
	    	else
	    	{
	    		ToolBar tb = current.createControl(coolBar);
	    		tb.addControlListener(new EEControlAdapter());

		        CoolItem coolItem = new CoolItem(coolBar, SWT.NULL);
		        coolItem.setControl(tb);
		        Point size = tb.computeSize(SWT.DEFAULT, SWT.DEFAULT);
		        size = coolItem.computeSize(size.x, size.y);
		        coolItem.setSize(size);
		        coolItem.setMinimumSize(size);
		        
	    		current = new ToolBarManager(SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.HORIZONTAL);
	    	}
	    }
	    */
	    
	    scrolledComposite = new ScrolledComposite(this, SWT.H_SCROLL | SWT.V_SCROLL);
	    //scrolledComposite.setBackground(getDisplay().getSystemColor(SWT.COLOR_YELLOW));
	    scrolledComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
	    
	    scrolledComposite.setMinWidth(300);
	    scrolledComposite.setMinHeight(100);
	    scrolledComposite.setExpandHorizontal(true);
	    scrolledComposite.setExpandVertical(true);

	    content = new Composite(scrolledComposite, SWT.NONE);
		content.setBackground(parent.getBackground());
		//content.setBackground(getDisplay().getSystemColor(SWT.COLOR_GREEN));

		content.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		content.setLayout(new GridLayout());
		((GridLayout)content.getLayout()).horizontalSpacing = 0;
		((GridLayout)content.getLayout()).verticalSpacing = 0;
		((GridLayout)content.getLayout()).marginHeight = 0;
		((GridLayout)content.getLayout()).marginWidth = 0;

		Composite mainComposite = new Composite(content, SWT.NONE);
		mainComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		GridLayout mainLayout = new GridLayout();
		mainLayout.horizontalSpacing = 0;
		mainLayout.verticalSpacing = 0;
		mainLayout.marginHeight = 0;
		mainLayout.marginWidth = 0;
		mainComposite.setLayout(mainLayout);		
		
		mainComposite.setBackground(parent.getBackground());
		//mainComposite.setBackground(getDisplay().getSystemColor(SWT.COLOR_MAGENTA));

		northPanel = new Composite(mainComposite, SWT.NONE);
		northPanel.setBackground(getBackground());
		//northPanel.setBackground(new Color(northPanel.getDisplay(), 163,64,145));
		northPanel.setLayout(new FillLayout(SWT.VERTICAL));
		northPanel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		centerPanel = new Composite(mainComposite, SWT.NONE);
		centerPanel.setBackground(getBackground());
		//centerPanel.setBackground(new Color(centerPanel.getDisplay(), 119,164,163));
		centerPanel.setLayout(new FillLayout());
		centerPanel.setLayoutData(new GridData(GridData.FILL_BOTH));
		((FillLayout)centerPanel.getLayout()).marginHeight = 0;
		((FillLayout)centerPanel.getLayout()).marginWidth = 0;

		/*
		titleComposite = new Composite(this, SWT.NONE);
		titleComposite.setLayout(new GridLayout(4, false));
		((GridLayout)titleComposite.getLayout()).marginBottom = 0;
		((GridLayout)titleComposite.getLayout()).marginRight = 0;
		imageLabel = new Label(titleComposite, SWT.NONE);
		typeLabel = new Label(titleComposite, SWT.NONE);
		typeLabel.setForeground(getShell().getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
		titleLabel = new Label(titleComposite, SWT.NONE);
		titleLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		customTitleComposite = new Composite(titleComposite, SWT.NONE);
		//customTitleComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		//((GridData)customTitleComposite.getLayoutData()).heightHint = 5;
		customTitleComposite.setLayout(new GridLayout());
		//customTitleComposite.setBackground(new Color(getShell().getDisplay(), new RGB(183, 155, 191)));
		titleComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		*/

		
		
		
		
		titlePanel = new Composite(northPanel, SWT.NONE);
		titlePanel.setBackground(getBackground());
		titlePanel.setLayout(new GridLayout(3, false));

		imageLabel = new Label(titlePanel, SWT.LEFT);
		imageLabel.setBackground(getBackground());
		imageLabel.setImage(getLabelImage());
		
		typeLabel = new Label(titlePanel, SWT.NONE);
		typeLabel.setBackground(getBackground());
		typeLabel.setForeground(getShell().getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
		typeLabel.setText(getTypeLabelText());
		
		titleLabel = new Label(titlePanel, SWT.LEFT);
		titleLabel.setBackground(getBackground());
		//titleLabel.setFont(boldFont = new Font(titleLabel.getDisplay(), titleLabel.getFont().getFontData()[0].getName(), titleLabel.getFont().getFontData()[0].getHeight(), SWT.BOLD));
		titleLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		titleLabel.setText(getLabelText());
	}
	
	public Image getLabelImage()
	{
		return TestSuiteImages.getImage(element);
	}
	
	public String getTypeLabelText()
	{
		/*if (element instanceof TEMDeclareSection || element instanceof TEMExecute)
			return "";
		else*/ if (element instanceof TEMExecuteSection)
			return TestEditorPlugin.getString("PROCEDURE");
		else
			return TestSuiteLabels.getTypeLabel(element);
	}

	public String getLabelText()
	{
		if (element instanceof TEMDeclareSection || element instanceof TEMExecute || element instanceof TEMSampled)
			return "";
		else if (element instanceof TEMVariant)
			return "" + ((TEMVariant)element).getIndex();
		else if (element instanceof TEMStringFragment)
			return "" + (((TEMStringFragment)element).getIndex() + 1);
		else if (element instanceof TEMWait)
			return ((TEMWait)element).getParameter() == null ? ((TEMWait)element).getDuration() + " " + TestEditorPlugin.getString("GENERIC_MS_LABEL") : TestEditorPlugin.getString("WAIT_RETURN_PARAMETERISED");
		else
			return TestSuiteLabels.getLabel(element, false);
	}
	
	public void setMinSize(int w, int h)
	{
		scrolledComposite.setMinSize(w, h);
	}
	
	public void setMinSize(Point p)
	{
		scrolledComposite.setMinSize(p.x, p.y);
	}

	public void setMinHeight(int h)
	{
		scrolledComposite.setMinHeight(h);
	}
	
	public void setContent(Control content)
	{
		scrolledComposite.setContent(content);
	}
	
	public void cntrlrSet(){}
	
	class EEControlAdapter extends ControlAdapter 
    { 
        public void controlResized (ControlEvent e) 
        { 
        	if (e.getSource() == coolBar)
        	{
    			layout();
        	}
        }
        
        public void controlMoved(ControlEvent e)
        {
        	if (e.getSource() instanceof ToolBar)
        	{
        		layout(true);
        	}
        } 
    }
	
	class ActionButtonListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			((Action)((ToolItem)e.getSource()).getData()).run();
		}
	}
	
	public void equaliseLabels()
	{
		Control [] controls = northPanel.getChildren();
		
		int width = 20;
		for (int pass=0; pass<2; pass++)
		{
			for (int i=0; i<controls.length; i++)
			{
				if (controls[i] instanceof TitlePanel)
				{
					if (pass == 0)
					{
						int w = ((TitlePanel)controls[i]).getTitleControl().computeSize(SWT.DEFAULT, SWT.DEFAULT).x;
						if (w>width) width = w;
					}
					else
					{
						((GridData)((TitlePanel)controls[i]).getTitleControl().getLayoutData()).widthHint = width;
					}
				}
			}
		}
	}
	
	public void markDirty()
	{
		if (getScapaTreeSection() != null)
			getScapaTreeSection().markDirty();
	}
	
	public void refreshTree(TEMElement element)
	{
		if (getScapaTreeSection() != null)
			getScapaTreeSection().getViewer().refresh(element, true);
	}

	public void updateTree(TEMElement element)
	{
		if (getScapaTreeSection() != null)
			getScapaTreeSection().getViewer().update(element, null);
	}
	
	public void fullRefresh()
	{
		if (getScapaTreeSection() != null)
			getScapaTreeSection().getViewer().refresh(true);	
	}
	
	public void setSelection(TEMElement element)
	{
		if (getScapaTreeSection() != null)
		{
			if (element instanceof TEMTimer)
			{
				TEMTimer timer = (TEMTimer)element;
				
				if (timer.getType() == TEMTimer.FINISH)
				{
					TEMTimer startTimer = (TEMTimer)((TEMExecuteSection)timer.getParent()).getPair(timer);
					
					if (startTimer != null && startTimer.prefersCollapsed() && startTimer.isCollapsible())
						element = startTimer;
				}
			}
			
			getScapaTreeSection().getViewer().reveal(element);
			getScapaTreeSection().getViewer().setSelection(new StructuredSelection(element));
		}
	}
	
	public ScapaTreeSection getScapaTreeSection()
	{
		return section;
	}
	
	public void setScapaTreeSection(ScapaTreeSection section)
	{
		this.section = section;
	}
	
	public void refreshTitle()
	{
		imageLabel.setImage(getLabelImage());

		titleLabel.setText(getLabelText());
		typeLabel.setText(getTypeLabelText());
		titleLabel.pack(true);
		titleLabel.redraw();
		typeLabel.pack(true);
		typeLabel.redraw();
		titlePanel.layout(true);
	}
	
	public void showSearchResult(TEMSearchProperty searchProperty){}
	
	class ElementEditorNumericVerifyListener implements VerifyListener
	{
		public void verifyText(VerifyEvent event)
		{
			if (event.text.length() > 0)
			{
				try
				{
					Integer.parseInt(event.text);
				}
				catch (NumberFormatException e)
				{
					event.doit = false;
				}
			}
		}
	}
	
	class ElementEditorDoubleVerifyListener implements VerifyListener
	{
		public void verifyText(VerifyEvent event)
		{
			if (event.text.length() > 0)
			{
				if (event.text.indexOf(".") != -1)
				{
					if (((Text)event.widget).getText().indexOf(".") != -1)
					{
						event.doit = false;
					}
				}
				if (!event.text.equals("."))
				{
					try
					{
						Double.parseDouble(event.text);
					}
					catch (NumberFormatException e)
					{
						event.doit = false;
					}
				}
			}
		}
	}
	
	public void showSearchResult(TEMSearchProperty searchProperty, Text text)
	{
		text.setFocus();
		
		if (searchProperty.startIndex >= 0 && searchProperty.endIndex > searchProperty.startIndex)
		{
			/*
			 * SWT's text widget's setSelection(int, int) method doesn't work properly if the text
			 * uses only the '\n' (newline) character to separate lines. The selected text
			 * starts N characters before the desired text, where N is the number of '\n' 
			 * characters preceding the desired text. If the text uses "\r\n" to separate lines
			 * it works fine. This bit of code creates a newlineCount value to offset this problem.
			 */
			int newlineCount = 0;
			
			for (int i=0; i<searchProperty.startIndex; i++)
			{
				if (searchProperty.propertyValue.charAt(i) == '\n')
				{
					if (i == 0)
					{
						newlineCount++;
					}
					else
					{
						if (searchProperty.propertyValue.charAt(i-1) != '\r' && searchProperty.propertyValue.charAt(i-1) != '\n')
						{
							newlineCount++;
						}
					}
				}
			}
			
			text.setSelection(searchProperty.startIndex + newlineCount, searchProperty.endIndex + newlineCount);
			text.showSelection();
		}
	}
	
	public void dispose()
	{
		if (boldFont != null && !boldFont.isDisposed())
		{
			boldFont.dispose();
			boldFont = null;
		}
		
		super.dispose();
	}
}