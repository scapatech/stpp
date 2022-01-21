package com.scapatech.ui.iui.vi;

import java.io.IOException;
import java.io.LineNumberReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.MultiStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.gef.commands.Command;
import org.eclipse.gef.commands.CommandStack;
import org.eclipse.swt.widgets.Display;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.model.adapter.ChoreographableModelElement;
import com.scapatech.ui.iui.model.adapter.IOrchestrationProvider;
import com.scapatech.ui.iui.model.adapter.IUIPropertyChangeCommand;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UIListItem;
import com.scapatech.utils.iui.properties.UIListProperty;
import com.scapatech.utils.vi.Variable;

public class SetVariableJob extends Job
{
	IOrchestrationProvider provider;
	ChoreographableModelElement element;
	IUIProperty property;
	Variable variable;
	
	public SetVariableJob(IOrchestrationProvider provider, ChoreographableModelElement element, IUIProperty property, Variable variable)
	{
		super("SetVariableJob2");
		
		this.provider = provider;
		this.element = element;
		this.property = property;
		this.variable = variable;
	}
	
	public IStatus run(IProgressMonitor monitor)
	{
		IStatus status = Status.OK_STATUS;
		
		String msg = "Setting " + property.getName() + " to " + variable.getValue();
		monitor.beginTask(msg, IProgressMonitor.UNKNOWN);

		try
		{
			validate();
			
			IUIPropertyChangeCommand cmd = new IUIPropertyChangeCommand();
			
			cmd.setSource(element);
			
			if (property instanceof UIListItem)
			{
				int index = ((UIListItem)property).getIndex();
				
				property = ((UIListItem)property).getParent();
				
				UIListProperty tmp = (UIListProperty)property.clone();
				tmp.setValueFromString(tmp.getAlteredValue(index, variable.getValue()));
				cmd.setNewValue(tmp.getValueObject());
			}
			else
			{
				IUIProperty tmp = property.clone();
				tmp.setValueFromString(variable.getValue());
				cmd.setNewValue(tmp.getValueObject());
			}
			
			cmd.setPropertyName(property.getAttributeName());
			cmd.setOldValue(property.getValueObject());
			
			//IUIProperty tmp = property.clone();
			//tmp.setValueFromString(variable.getValue());
			
			//cmd.setNewValue(tmp.getValueObject());
			
			Display.getDefault().syncExec(new CommandRunner(provider.getCommandStack(), cmd));
		}
		catch (Throwable t)
		{
			StringWriter stringWriter = new StringWriter();
			t.printStackTrace(new PrintWriter(stringWriter, true));
			
			LineNumberReader reader = new LineNumberReader(new StringReader(stringWriter.getBuffer().toString()));
			
			try
			{
				status = new MultiStatus(ScapaUIPlugin.getDefault().getBundle().getSymbolicName(), Status.ERROR, "Problem: " + msg, t);
				String line = reader.readLine();
				while (line != null)
				{
					((MultiStatus)status).add(new Status(Status.ERROR, ScapaUIPlugin.getDefault().getBundle().getSymbolicName(), Status.ERROR, line, null));
					line = reader.readLine();
				}
			}
			catch (IOException ioe){}
		}
		
		monitor.done();
		
		return status;
	}
	
	private void validate() throws Exception
	{
		/*
		if (element instanceof EditableBPELFileElement && variable.getVariableId().endsWith("/" + NameableAdapter.NAME_PROP))
		{
			if (((EditableBPELFileElement)element).isStartPoint())
			{
				if (element.getChoreography().isStartPointNameUsed(variable.getValue(), element))
				{
					throw new Exception(ITSAUIPlugin.getString("START_POINT_NAME_USED", variable.getValue()));
				}
			}
		}
		*/
	}
	
	class CommandRunner implements Runnable
	{
		CommandStack stack;
		Command cmd;
		
		public CommandRunner(CommandStack stack, Command cmd)
		{
			this.stack = stack;
			this.cmd = cmd;
		}
		
		public void run()
		{
			stack.execute(cmd);
		}
	}

}