
package com.scapatech.testeditor.widgets.taskbench.generic.search;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.FocusAdapter;
import org.eclipse.swt.events.FocusEvent;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMISearchResultDisplayer;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIn;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMOut;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.utils.swt.DialogProvider;

public class ScapaSearchDialog extends Dialog implements TEMISearchResultDisplayer
{
	boolean DEBUG = false;
	
	static ArrayList<String> findHistory = new ArrayList<String>();
	static ArrayList<String> replaceHistory = new ArrayList<String>();
	
	static Point storedLocation;
	
	Combo findCombo;
	Combo replaceCombo;
	Combo scopeCombo;
	Button backwardButton;
	Button caseButton;
	Button wholeWordButton;
	Label messageLabel;
	Button countButton;
	Button findButton;
	Button replaceButton;
	Button replaceFindButton;
	Button replaceAllButton;
	Button parameteriseButton;
	Button parameteriseFindButton;
	Button parameteriseAllButton;
	Button closeButton;
	
	TEMSearcher searcher;
	
	TEMElement testSuiteElement;
	TEMDeclareSection declareSection;
	
	TEMElement scopeElement;
	
	ScapaTreeSection section;
	
	TEMSearchProperty selectionOnClose;
	
	boolean readOnly;
	boolean searching;
	int searchCount = 0;
	
	public ScapaSearchDialog(Shell shell, ScapaTreeSection section, TEMElement testSuiteElement) throws TEMInvalidTestException
	{
		super(shell);
		
		this.section = section;
		this.testSuiteElement = testSuiteElement;
		
		if (testSuiteElement instanceof TEMTestComponentElement)
		{
			readOnly = ((TEMTestComponentElement)testSuiteElement).getUsecase().isReadOnly();
			declareSection = ((TEMTestComponentElement)testSuiteElement).getDeclare();
		}
		
		if (testSuiteElement instanceof TEMTestComponentsContainerTest || testSuiteElement instanceof TEMTestComponent)
			scopeElement = testSuiteElement;
		else
			scopeElement = ((TEMTestComponentElement)testSuiteElement).getUsecase();
		
		searcher = new TEMSearcher((TEMISearchResultDisplayer)this);
		
		if (testSuiteElement != scopeElement)
			searcher.startingElement = testSuiteElement;
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_FIND"));
		
		Composite composite = (Composite) super.createDialogArea(parent);
		//composite.setBackground(new Color(getShell().getDisplay(), new RGB(21, 213, 102)));
		composite.setLayoutData(new GridData(SWT.FILL,SWT.FILL,true,true));
		((GridData)composite.getLayoutData()).widthHint = 200;
		((GridData)composite.getLayoutData()).heightHint = 150;
		composite.setLayout(new GridLayout());
		
		Composite findComposite = new Composite(composite, SWT.NONE);
		//findComposite.setBackground(new Color(getShell().getDisplay(), new RGB(182, 27, 149)));
		findComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		findComposite.setLayout(new GridLayout(2, false));
		
		Label findLabel = new Label(findComposite, SWT.NONE);
		findLabel.setText(TestEditorPlugin.getString("GENERIC_FIND"));
		
		findCombo = new Combo(findComposite, SWT.DROP_DOWN | SWT.BORDER);
		findCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL | GridData.GRAB_HORIZONTAL));
		
		String [] findHistoryItems = new String[findHistory.size()];
		for (int i=0; i<findHistoryItems.length; i++) findHistoryItems[i] = findHistory.get(i);
		findCombo.setItems(findHistoryItems);
		
		if (findCombo.getItemCount() > 0)
			findCombo.select(findCombo.getItemCount() - 1);
		
		Label replaceLabel = new Label(findComposite, SWT.NONE);
		replaceLabel.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_REPLACE_LABEL"));
		
		replaceCombo = new Combo(findComposite, SWT.DROP_DOWN | SWT.BORDER);
		replaceCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL | GridData.GRAB_HORIZONTAL));
		
		String [] replaceHistoryItems = new String[replaceHistory.size()];
		for (int i=0; i<replaceHistoryItems.length; i++) replaceHistoryItems[i] = replaceHistory.get(i);
		replaceCombo.setItems(replaceHistoryItems);
		
		if (replaceCombo.getItemCount() > 0)
			replaceCombo.select(replaceCombo.getItemCount() - 1);

		/*
		Composite scopeComposite = new Composite(composite, SWT.NONE);
		//findComposite.setBackground(new Color(getShell().getDisplay(), new RGB(182, 27, 149)));
		scopeComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		scopeComposite.setLayout(new GridLayout(2, false));

		Label scopeLabel = new Label(scopeComposite, SWT.NONE);
		String scope = TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_SCOPE");
		if (scopeElement instanceof TEMTestComponentsContainerTest)
			scope += TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_ALL_TESTCOMP");
		else
			scope += TestEditorPlugin.getString("GENERIC_TESCOMPNENT") + ((TEMTestComponent)scopeElement).getName() + "'";
		scopeLabel.setText(scope);
		*/
		
		Composite optionComposite = new Composite(composite, SWT.NONE);
		//findComposite.setBackground(new Color(getShell().getDisplay(), new RGB(182, 27, 149)));
		optionComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		optionComposite.setLayout(new GridLayout(2, false));
		
		Group directionGroup = new Group(optionComposite, SWT.NONE);
		directionGroup.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_DIRECTION_TEXT"));
		//directionGroup.setBackground(new Color(getShell().getDisplay(), new RGB(212, 182, 206)));
		directionGroup.setLayoutData(new GridData(GridData.FILL_BOTH));
		directionGroup.setLayout(new GridLayout());
		
		Button forwardButton = new Button(directionGroup, SWT.RADIO);
		forwardButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_FORWARD_BUTTON"));
		forwardButton.setSelection(true);
		
		backwardButton = new Button(directionGroup, SWT.RADIO);
		backwardButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_BACKWARD_BUTTON"));
		
		Group optionGroup = new Group(optionComposite, SWT.NONE);
		optionGroup.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_OPTIONS"));
		//directionGroup.setBackground(new Color(getShell().getDisplay(), new RGB(212, 182, 206)));
		optionGroup.setLayoutData(new GridData(GridData.FILL_BOTH));
		optionGroup.setLayout(new GridLayout());
		
		caseButton = new Button(optionGroup, SWT.CHECK);
		caseButton.setSelection(false);
		caseButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_CASE_SENSITIVE_BUTTON"));

		wholeWordButton = new Button(optionGroup, SWT.CHECK);
		wholeWordButton.setSelection(false);
		wholeWordButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_WHOLE_WORD_BUTTON"));

		//wrapButton = new Button(optionGroup, SWT.CHECK);
		//wrapButton.setText("Wrap");

		ScapaSearchDialogFocusListener focusListener = new ScapaSearchDialogFocusListener();
		findCombo.addFocusListener(focusListener);
		replaceCombo.addFocusListener(focusListener);
		
		return composite;
	}

	public Control createButtonBar(Composite parent)
	{
		Composite buttonsComposite = new Composite(parent, SWT.NONE);
		//buttonsComposite.setBackground(new Color(getShell().getDisplay(), new RGB(12, 227, 132)));
		buttonsComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		buttonsComposite.setLayout(new GridLayout(3, true));
		
		countButton = new Button(buttonsComposite, SWT.PUSH);
		countButton.setText(TestEditorPlugin.getString("GENERIC_COUNT"));
		countButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		Label spacerLabel = new Label(buttonsComposite, SWT.NONE);
		spacerLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)spacerLabel.getLayoutData()).horizontalSpan = 2;
		
		findButton = new Button(buttonsComposite, SWT.PUSH);
		findButton.setText(TestEditorPlugin.getString("GENERIC_FIND"));
		findButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		parent.getShell().setDefaultButton(findButton);
		
		spacerLabel = new Label(buttonsComposite, SWT.NONE);
		spacerLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)spacerLabel.getLayoutData()).horizontalSpan = 2;
		
		replaceButton = new Button(buttonsComposite, SWT.PUSH);
		replaceButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_REPLACE_BUTTON"));
		replaceButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		replaceButton.setEnabled(false);

		replaceFindButton = new Button(buttonsComposite, SWT.PUSH);
		replaceFindButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_REPLFIND_BUTTON"));
		replaceFindButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		replaceFindButton.setEnabled(false);
		
		replaceAllButton = new Button(buttonsComposite, SWT.PUSH);
		replaceAllButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_REPLACE_ALL_BUTTON"));
		replaceAllButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		replaceAllButton.setEnabled(false);
		
		parameteriseButton = new Button(buttonsComposite, SWT.PUSH);
		parameteriseButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_PARAM_BUTTON"));
		parameteriseButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		parameteriseButton.setEnabled(false);

		parameteriseFindButton = new Button(buttonsComposite, SWT.PUSH);
		parameteriseFindButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_PARAM_FIND_BUTTON"));
		parameteriseFindButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		parameteriseFindButton.setEnabled(false);
		
		parameteriseAllButton = new Button(buttonsComposite, SWT.PUSH);
		parameteriseAllButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_PARAM_ALL_BUTTON"));
		parameteriseAllButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		parameteriseAllButton.setEnabled(false);
		
		Composite lowest = new Composite(buttonsComposite, SWT.NONE);
		lowest.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)lowest.getLayoutData()).horizontalSpan = 3;
		lowest.setLayout(new GridLayout(2, false));

		messageLabel = new Label(lowest, SWT.NONE);
		messageLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

		closeButton = new Button(lowest, SWT.PUSH);
		closeButton.setText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_CLOSE_BUTTON"));

		ScapaSearchDialogSelectionListener selectionListener = new ScapaSearchDialogSelectionListener();
		countButton.addSelectionListener(selectionListener);
		findButton.addSelectionListener(selectionListener);
		replaceButton.addSelectionListener(selectionListener);
		replaceFindButton.addSelectionListener(selectionListener);
		replaceAllButton.addSelectionListener(selectionListener);
		parameteriseButton.addSelectionListener(selectionListener);
		parameteriseFindButton.addSelectionListener(selectionListener);
		parameteriseAllButton.addSelectionListener(selectionListener);
		closeButton.addSelectionListener(selectionListener);
		
		findButton.setFocus();

		return buttonsComposite;
	}

	public void create()
	{
		super.create();
		findCombo.setFocus();
	}
	
	private void configureSearcher(int action, int mode)
	{
		searcher.actionMode = action;
		searcher.findMode = mode;
		searcher.setExpression(findCombo.getText());
		searcher.setReplacement(replaceCombo.getText());
		searcher.backward = backwardButton.getSelection();
		searcher.setCaseSensitive(caseButton.getSelection());
		searcher.setWholeWord(wholeWordButton.getSelection());
		searcher.matchCount = 0;
		searcher.declareModified = false;
		searcher.allRefreshees.clear();
		//searcher.wrap = wrapButton.getSelection();
	}
	
	private void search()
	{
		if (!findCombo.getText().equals(""))
		{
			enableAllButtons(false);
			
			setMessageLabelText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_SEARCHING_LABEL"));
			
			if (DEBUG)
				System.out.println(Thread.currentThread().getName() + "::" + getClass().getSimpleName() + "." + (searcher.actionMode==TEMSearcher.COUNT_ACTION?"count":"find") + "(" + searcher.getExpression() + ") started (" + (searching?"ongoing":"new") + " search)");
			
			if (searching)
				searcher.nextMatch();
			else
			{
				SearchRunner runner = new SearchRunner();
				Thread t = new Thread(runner);
				t.setName(runner.getClass().getSimpleName() + "#" + ++searchCount);
				t.start();
			}
		}
		else
			setMessageLabelText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_ERROR_LABEL"));
	}

	private void countPressed()
	{
		configureSearcher(TEMSearcher.COUNT_ACTION, TEMSearcher.ALL_MODE);
		search();
	}

	private void findPressed()
	{
		configureSearcher(TEMSearcher.NO_ACTION, TEMSearcher.INCREMENT_MODE);
		search();
	}
	
	private void replacePressed(int findMode)
	{
		setMessageLabelText("");
		String errMsg = null;
		
		TEMSearchProperty lastFind = searcher.getLastFind();
		
		if (lastFind != null)
		{
			try
			{
				configureSearcher(TEMSearcher.REPLACE_ACTION, findMode);
				
				if (!searcher.getReplacement().equals("") || MessageDialog.openConfirm(getShell(), TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_FIND_REPLACE"), "Replace " + (findMode==TEMSearcher.ALL_MODE ? "all matches" : "current match") + " with empty-string. Are you sure?\n\nPress OK to proceed."))
				{
					if (searcher.isCaseSensitive() ? searcher.getExpression().equals(searcher.getReplacement()) : searcher.getExpression().equalsIgnoreCase(searcher.getReplacement()))
						setMessageLabelText(TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_REPLACE_ERROR_LABEL"));
					else
					{
						enableAllButtons(false);
						
						lastFind.replace(searcher);
		
						searcher.matchCount = 1;
						
						searcher.lastActionElement = searcher.startingElement;
						searcher.lastActionProperty = searcher.startingProperty;
						searcher.lastReplacedIndex = searcher.startingIndex;
						
						TEMElement uiElement = lastFind.element;
						if (uiElement instanceof TEMIn || uiElement instanceof TEMOut)
							uiElement = lastFind.getData();
						
						if (findMode == TEMSearcher.INCREMENT_MODE)
							updateUI(uiElement, uiElement, true, "1 match replaced", true);
						else
						{
							if (findMode == TEMSearcher.FIND_MODE)
							{
								searcher.findMode = TEMSearcher.INCREMENT_MODE;
								searcher.actionMode = TEMSearcher.NO_ACTION;
								
								updateUI(uiElement, uiElement, true, "Searching...", false);
							}
							else
								updateUI(uiElement, uiElement, true, "Replacing all...", false);
							
							searcher.nextMatch();
						}
					}
				}
			}
			catch (Exception e)
			{
				errMsg = e.getMessage();
				errMsg = "Unexpected " + e.getClass().getSimpleName() + (errMsg==null || errMsg.trim().equals("") ? "" : (" - " + errMsg));
			}
		}
		else
			errMsg = "Unexpected internal error - No current match to replace";
		
		if (errMsg != null)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("SCAPA-SEARCH_DIALOG_OPEN_ERROR_REPLC_PROBL"), errMsg);
			enableButtons(null);
		}
	}
	
	private void parameterisePressed(int findMode)
	{
		setMessageLabelText("");
		String errMsg = null;
		
		TEMSearchProperty lastFind = searcher.getLastFind();
		
		if (lastFind != null)
		{
			try
			{
				enableAllButtons(false);
				
				configureSearcher(TEMSearcher.PARAMETERISE_ACTION, findMode);
				
				lastFind.parameterise(searcher);
				
				searcher.matchCount = 1;
				
				searcher.lastActionElement = searcher.startingElement;
				searcher.lastActionProperty = searcher.startingProperty;

				// Refresh the declare section, if necessary, unless we're doing a Parameterise All, in which case we'll leave it until the end.
				if (findMode != TEMSearcher.ALL_MODE && searcher.declareModified && declareSection != null)
					section.getViewer().refresh(declareSection);
				
				// Anything we can Parameterise must be a child of a TEMData (api call argument), and that's probably 
				// the best point in the treeble to do a refresh, because certain other elements (e.g. TEMIn may not
				// always necessarily exist as treeble-nodes)
				TEMData refreshee = lastFind.getData();
				TEMElement selectee = searcher.lastActionElement;
				
				if (findMode == TEMSearcher.INCREMENT_MODE)
					updateUI(refreshee, selectee, true, "1 match parameterised", true);
				else
				{
					if (findMode == TEMSearcher.FIND_MODE)
					{
						searcher.findMode = TEMSearcher.INCREMENT_MODE;
						searcher.actionMode = TEMSearcher.NO_ACTION;
						
						updateUI(refreshee, selectee, true, "Searching...", false);
					}
					else
						updateUI(refreshee, selectee, true, "Parameterising all...", false);
					
					searcher.nextMatch();
				}
			}
			catch (Exception e)
			{
				errMsg = e.getMessage();
				errMsg = "Unexpected " + e.getClass().getSimpleName() + (errMsg==null || errMsg.trim().equals("") ? "" : (" - " + errMsg));
			}
		}
		else
			errMsg = "Unexpected internal error - No current match to parameterise";

		if (errMsg != null)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("SCAPA-SCAPA_SEARCH_DIALOG_OPEN_ERROR_PARAM_PROBL"), errMsg);
			enableButtons(null);
		}
	}
	
	public void cancelPressed()
	{
		searcher.abandoned = true;
		
		cacheState();
		
		super.cancelPressed();
	}
	
	class SearchRunner implements Runnable
	{
		public void run()
		{
			searching = true;

			if (DEBUG)
				System.out.println(Thread.currentThread().getName() + "::" + getClass().getSimpleName() + ".run - search(" + searcher.getExpression() + ") started - Action:" + searcher.describeActionMode(searcher.actionMode) + "-" + searcher.describeFindMode(searcher.findMode));
			
			while (searching && !searcher.abandoned)
			{
				try
				{
					scopeElement.search(searcher);
					//searching = (searcher.wrap && searcher.getLastFind() != null) || searcher.startingElement != null;
					searching = searcher.startingElement != null;
				}
				catch (TEMInvalidTestException e)
				{
					DialogProvider.displayErrorDialog(getShell(), TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_FIND_PROBLEM"), TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_FIND_PROBLEM1")+"\n" + e.getMessage());
					searching = false;
				}
			}
			
			if (DEBUG)
				System.out.println(Thread.currentThread().getName() + "::" + getClass().getSimpleName() + ".run - search(" + searcher.getExpression() + ") " + (searcher.abandoned ? "abandoned" : "complete"));
			
			if (!searcher.abandoned)
			{
				Display.getDefault().asyncExec(new SearchCompletionHandler());
				
				/* Here we go round again...
				searcher.findMode = TEMSearcher.INCREMENT_MODE;
				searcher.actionMode = TEMSearcher.NO_ACTION;
				searcher.matchCount = 0;
				
				if (searcher.lastActionElement != null)
				{
					searcher.startingElement = searcher.lastActionElement;
					searcher.startingProperty = searcher.lastActionProperty;
					searcher.startingIndex = searcher.lastReplacedIndex;
					
					searcher.lastActionElement = null;
					searcher.lastActionProperty = null;
					searcher.lastReplacedIndex = -1;
	
					Display.getDefault().syncExec(new SectionRefresher(searcher.startingElement));
	
					try
					{
						scopeElement.search(searcher);
					}
					catch (TEMInvalidTestException e)
					{
						DialogProvider.displayErrorDialog(getShell(), TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_FIND_PROBLEM"), TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_FIND_PROBLEM1")+"\n" + e.getMessage());
					}
				}
	
				Display.getDefault().syncExec(new ActionDisabler());
				*/
			}
		}
		
		class SearchCompletionHandler implements Runnable
		{
			public void run()
			{
				String finishedMsg = "Search Complete";
				
				if (searcher.actionMode == TEMSearcher.NO_ACTION)
					finishedMsg = searcher.getLastFind() == null ? TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_NO_MATCHES") : TestEditorPlugin.getString("SCAPA_SEARCH_DIALOG_NO_MATCHES1");
				else
				{
					String verb = searcher.actionMode == TEMSearcher.COUNT_ACTION ? "found" : (searcher.actionMode == TEMSearcher.REPLACE_ACTION ? "replaced" : "parameterised");
					finishedMsg = "" + searcher.matchCount + " match" + (searcher.matchCount == 1 ? "":"es") + " " + verb;
				}
				
				try
				{
					if (searcher.actionMode == TEMSearcher.PARAMETERISE_ACTION && searcher.findMode == TEMSearcher.ALL_MODE && searcher.declareModified && declareSection != null && !searcher.allRefreshees.contains(declareSection));
						searcher.allRefreshees.add(0, declareSection);
				}
				catch (Exception e)
				{
					System.err.println(Thread.currentThread().getName() + "::" + getClass().getSimpleName() + " - Unexpected " + e.getClass().getSimpleName() + "(" + e.getMessage() + ") retreiving Declare section on search-completion");
				}
				
				// Refresh the gui (treeble-node) for each model element that requires a refresh, after a replace-all or parameterise-all action.
				for (int i=0; i<searcher.allRefreshees.size(); i++)
					if (section.objectHasTreeItem(searcher.allRefreshees.get(i)))
						section.getViewer().refresh(searcher.allRefreshees.get(i));
				
				boolean markDirty = (searcher.actionMode == TEMSearcher.REPLACE_ACTION || searcher.actionMode == TEMSearcher.PARAMETERISE_ACTION) && searcher.matchCount > 0;

				TEMElement selectedElement = null;
				
				if (markDirty)
				{
					// We only need to refresh the current selection if there's a chance it's changed.
					IStructuredSelection selection = (IStructuredSelection)section.getViewer().getSelection();
					selectedElement = selection.isEmpty() ? null : (TEMElement)selection.getFirstElement();
				}

				updateUI(selectedElement, selectedElement, markDirty, finishedMsg, true);
			}
		}
	}
	
	public void foundMatch(TEMSearchProperty searchProperty)
	{
		Display.getDefault().asyncExec(new SearchResultDisplayer(searchProperty));	
	}
	class SearchResultDisplayer implements Runnable
	{
		TEMSearchProperty searchProperty;
		
		public SearchResultDisplayer(TEMSearchProperty searchProperty)
		{
			this.searchProperty = searchProperty;
		}
		
		public void run()
		{
			String msg = "Found a match";
			setMessageLabelText(msg + "...Refreshing tree...");
			section.showSearchResult(searchProperty);
			setMessageLabelText(msg);
			enableButtons(searchProperty);
		}
	}
	
	private void updateUI(TEMElement refreshElement, TEMElement selectElement, boolean markDirty, String msg, boolean complete)
	{
		if (markDirty)
			section.markDirty();
		
		if (refreshElement != null)
		{
			setMessageLabelText(msg + "...Refreshing tree...");
			section.getViewer().refresh(refreshElement);
		}

		if (selectElement != null)
		{
			setMessageLabelText(msg + "...Refreshing tree...");
			section.getViewer().reveal(selectElement);
			section.getViewer().setSelection(new StructuredSelection(selectElement), true);
		}

		setMessageLabelText(msg);
		
		if (complete)
			enableButtons(null);
	}
	
	class ScapaSearchDialogSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == closeButton)
				cancelPressed();
			else if (source == countButton)
				countPressed();
			else if (source == findButton)
				findPressed();
			else if (source == replaceButton)
				replacePressed(TEMSearcher.INCREMENT_MODE);
			else if (source == replaceFindButton)
				replacePressed(TEMSearcher.FIND_MODE);
			else if (source == replaceAllButton)
				replacePressed(TEMSearcher.ALL_MODE);				
			else if (source == parameteriseButton)
				parameterisePressed(TEMSearcher.INCREMENT_MODE);
			else if (source == parameteriseFindButton)
				parameterisePressed(TEMSearcher.FIND_MODE);
			else if (source == parameteriseAllButton)
				parameterisePressed(TEMSearcher.ALL_MODE);
		}
	}
	
	class ScapaSearchDialogFocusListener extends FocusAdapter
	{
		public void focusLost(FocusEvent event)
		{
			Object src = event.getSource();
			
			if (src == findCombo || src == replaceCombo)
			{
				String text = ((Combo)src).getText();
				
				if (!text.trim().equals(""))
				{
					if (((Combo)src).indexOf(text) != -1)
						((Combo)src).remove(text);

					((Combo)src).add(text);
					
					((Combo)src).select(((Combo)src).getItemCount() - 1);
				}
			}
		}
	}
	
	private void cacheState()
	{
		if (getShell() != null)
			storedLocation = getShell().getLocation();
		
		findHistory.clear();
		
		String [] items = findCombo.getItems();
		
		int firstIndex = items.length > 10 ? items.length - 10 : 0;
		int lastIndex = firstIndex + (items.length > 10 ? 10 : items.length);
		
		for (int i=firstIndex; i<lastIndex; i++) 
			findHistory.add(items[i]);
		
		replaceHistory.clear();
		
		items = replaceCombo.getItems();
		
		firstIndex = items.length > 10 ? items.length - 10 : 0;
		lastIndex = firstIndex + (items.length > 10 ? 10 : items.length);
		
		for (int i=firstIndex; i<lastIndex; i++) 
			replaceHistory.add(items[i]);
	}

	public Point getInitialLocation(Point initialSize)
	{
		if (storedLocation == null)
			return super.getInitialLocation(initialSize);
		
		return storedLocation;
	}
	
	private void setMessageLabelText(String text)
	{
		if (messageLabel != null && !messageLabel.isDisposed())
			messageLabel.setText(text);
	}
	
	public TEMSearchProperty getSelectionOnClose()
	{
		return selectionOnClose;
	}
	
	public void setSelectionOnClose(TEMSearchProperty sp)
	{
		selectionOnClose = sp;
	}
	
	private void enableButtons(TEMSearchProperty result)
	{
		enableFindButton(true);
		
		enableReplaceButton(result != null);
		
		try
		{
			enableParameteriseButton(result != null && result.isParameterisable(searcher));
		}
		catch(TEMInvalidTestException e)
		{
			enableParameteriseButton(false);
		}
	}
	
	private void enableAllButtons(boolean enable)
	{
		enableFindButton(enable);
		enableReplaceButton(enable);
		enableParameteriseButton(enable);
	}
	
	private void enableFindButton(boolean enabled)
	{
		if (countButton != null && !countButton.isDisposed())
			countButton.setEnabled(enabled);

		if (findButton != null && !findButton.isDisposed())
			findButton.setEnabled(enabled);
	}
	
	private void enableReplaceButton(boolean enabled)
	{
		if (replaceButton != null && !replaceButton.isDisposed())
			replaceButton.setEnabled(enabled && !readOnly);
		
		if (replaceFindButton != null && !replaceFindButton.isDisposed())
			replaceFindButton.setEnabled(enabled && !readOnly);
		
		if (replaceAllButton != null && !replaceAllButton.isDisposed())
			replaceAllButton.setEnabled(enabled && !readOnly);
	}
	
	private void enableParameteriseButton(boolean enabled)
	{
		if (parameteriseButton != null && !parameteriseButton.isDisposed())
			parameteriseButton.setEnabled(enabled && !readOnly);
		
		if (parameteriseFindButton != null && !parameteriseFindButton.isDisposed())
			parameteriseFindButton.setEnabled(enabled && !readOnly);
		
		if (parameteriseAllButton != null && !parameteriseAllButton.isDisposed())
			parameteriseAllButton.setEnabled(enabled && !readOnly);
	}
}
