package com.scapatech.actions.ThinClient.model.properties;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIntent;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;
import com.scapatech.utils.iui.properties.IUIProperty;

/**
 * This class does all the work of extracting and managing (updating and generalising) a specific property's value within the full
 * recovery config string.
 * It primarily does this by identifying the start and end indexes of the required value within the big string.
 * It works on the assumption that the property name/value pair is all on one line.
 * It identifies the correct line using the supplied property name within a regular expression.
 * It then trims down the remainder of that line by discarding any comment that might be on the end of the line and any whitespace
 * around what's left, to identify the start and end indexes of the property value.
 * If no line is found, then a supplied default value is returned.
 * A new line is created in the recovery config string only if the user specifies a value not equal to the supplied default.
 * Once created though, a line is never deleted.
 * Ideally, this class should exactly emulate the implementation within the ThinClient wrapper that parses the property values at runtime.
 * 
 * @author Neil Sanderson
 *
 */
public class RCTaskProperty extends TaskProperty
{
	String valueCache = null;
	TEMStringFragment generalisationFragment = null;
	
	public RCTaskProperty(TEMData data, String gName, String pName, String pType, boolean customUI, RCCheckProperty autoQuoteControlProperty)
	{
		this(data, gName, pName, pType, new String[0], customUI, autoQuoteControlProperty);
	}
	
	public RCTaskProperty(TEMData data, String gName, String pName, String pType, String [] aliases, boolean customUI, RCCheckProperty autoQuoteControlProperty)
	{
		super(data, gName, pName, "string", aliases, customUI, autoQuoteControlProperty);
	}
	
	public String getValue() throws TEMInvalidTestException
	{
		if (generalisationFragment != null)
		{
			return generalisationFragment.getVariantValue(data.getTest().getDeclareNavigationIndex(data.getUsecase()));
		}
		else if (valueCache != null)
		{
			return valueCache;
		}
		else
		{
			valueCache = ((IUIProperty)uiProperty).getDefaultValueObject().toString();
			
			Match match = getMatch();
			
			if (match.matched())
			{
				boolean generalised = false;
				String value = match.value();
				
				if (value.matches("\".*\""))
					value = value.substring(1, value.length() - 1);
				
				if (value.length() == 0 && match.intent instanceof TEMStringFragment)
				{
					int index = data.getIn().getStringFragments().indexOf(match.intent);
					
					if (index < data.getIn().getStringFragments().size() - 1)
					{
						if (match.end == match.intent.getValue().length())
						{
							generalised = true;
							generalisationFragment = data.getIn().getStringFragment(index + 1);
							valueCache = generalisationFragment.getVariantValue(data.getTest().getDeclareNavigationIndex(data.getUsecase()));
						}
					}
				}
				
				if (!generalised)
					valueCache = value;
			}
		}
		
		return valueCache;
	}

	public void setValue(String value) throws TEMInvalidTestException
	{
		if (generalisationFragment != null)
		{
			generalisationFragment.setVariantValue(data.getTest().getDeclareNavigationIndex(data.getUsecase()), value);
		}
		else
		{
			Match match = getMatch();
			
			if (match.matched())
			{
				String newValue = value;
				
				if (!newValue.matches("\".*\"") && newValue.matches(".*\\s.*"))
					newValue = "\"" + newValue + "\"";
				
				if (match.valueStart == match.nameEnd)
					newValue = "\t" + newValue;
				
				if (match.valueEnd == match.commentStart)
					newValue = newValue + "\t";

				String oldRC = match.intent.getValue();

				StringBuffer newRC = new StringBuffer();
				newRC.append(oldRC.substring(0, match.valueStart));
				newRC.append(newValue);
				newRC.append(oldRC.substring(match.valueEnd));
				
				match.intent.setValue(newRC.toString());
			}
			else
			{
				if (!value.equals(((IUIProperty)uiProperty).getDefaultValueObject().toString()))
					addRCProperty(value);
			}
			valueCache = null;
		}
		
		markDirty();
	}
	
	Match getMatch()
	{
		String rcPropertyName = ((IUIProperty)uiProperty).getAttributeName();
		
		Match match = new Match();
		
		if (!data.getIn().hasChildren())
		{
			match.match(getData().getIn(), rcPropertyName);
		}
		else
		{
			for (int i=0; i<data.getIn().getStringFragments().size() && !match.matched(); i++)
			{
				TEMStringFragment fragment = data.getIn().getStringFragment(i);
				
				if (fragment.getParameter() == null)
					match.match(fragment, rcPropertyName);
			}
		}
		
		return match;
	}
	
	class Match
	{
		TEMIntent intent;
		int start = -1, end = -1, nameStart = -1, nameEnd = -1, valueStart = -1, valueEnd = -1, commentStart = -1;
		
		public void match(TEMIntent srcIntent, String propertyName)
		{
			String src = srcIntent.getVariantValue();
			int strlenSrc = src.length();
			
			String regex = ".*^\\s*(" + propertyName + ")(.*)$";
			
			Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.MULTILINE).matcher(src);
			
			//if (propertyName.equalsIgnoreCase("ReconnectDelay"))
			//	System.out.println(propertyName);
			
			// Repeat search so we get last occurrence
			int matchCount = 0;
			while (matcher.find())
			{
				if (matcher.group(0).length() > 0)
				{
					//System.out.println("Matched " + propertyName + " to substring: \"" + matcher.group(0) +  "\"" + " (match: " + ++matchCount + ")");
					
					if (matcher.group(1) != null && matcher.group(1).length() > 0)
					{
						//for (int i=0; i<matcher.groupCount() + 1; i++)
						//	if (matcher.group(i) != null)
						//		System.out.println("Group[" + i + "] - \"" + matcher.group(i) + "\"");
						//	else
						//		System.out.println("Group[" + i + "] - " + matcher.group(i));
						
						start = matcher.start();
						end = matcher.end();
						nameStart = matcher.start(1);
						nameEnd = matcher.end(1);
						valueStart = matcher.start(2);
						valueEnd = matcher.end(2);
						
						while (valueStart < strlenSrc && " \t".indexOf(src.charAt(valueStart)) >= 0)
							valueStart++;
						
						commentStart = src.substring(valueStart, valueEnd).indexOf('\'');
						
						if (commentStart >= 0)
						{
							valueEnd = valueStart + commentStart;
							commentStart += valueStart; 
						}
						
						while (valueEnd > valueStart && " \t".indexOf(src.charAt(valueEnd - 1)) >= 0)
							valueEnd--;
						
						//System.out.println("Value:[" + src.substring(valueStart, valueEnd) + "]");
						
						intent = srcIntent;
					}
				}
			}
		}
		
		public boolean matched()
		{
			return intent != null && nameStart >= 0 && nameEnd > nameStart && valueStart >= nameEnd && valueEnd >= valueStart; 
		}
		
		public String value()
		{
			try
			{
				return intent.getVariantValue(intent.getTest().getDeclareNavigationIndex(intent.getUsecase())).substring(valueStart, valueEnd);
			}
			catch (TEMInvalidTestException e)
			{
				e.printStackTrace();
				return null;
			}
		}
	}
	
	protected void setParameter()
	{
		try
		{
			if (generalisationFragment == null)
				createGeneralisationFragment();
			
			if (generalisationFragment == null)
			{
				//addRCProperty(((IUIProperty)uiProperty).getValueObject().toString());
				addRCProperty(((ITaskProperty)uiProperty).getTypedDefaultValue());
				createGeneralisationFragment();
			}
			
			if (generalisationFragment != null)
			{
				TEMParameter tmp = getDefaultParameter();
				
				//if (uiProperty.supportsEngineType(tmp.getType()) || uiProperty.supportsEngineType(getData().getTest().getApplication(getData().getUsecase().getApplicationName()).getComplexBaseType(tmp.getType())))
				{
					setParameter(tmp);
				}
			}
			
		}
		catch (Exception e){e.printStackTrace();}
	}
	
	void createGeneralisationFragment()
	{
		Match match = getMatch();
		
		if (match.matched())
		{
			String all = match.intent.getValue();
			
			String head = all.substring(0, match.valueStart);
			String value = all.substring(match.valueStart, match.valueEnd);
			String tail = all.substring(match.valueEnd);
			
			match.intent.fragment();
			
			data.getIn().reindex();

			int headFragmentIndex = match.intent instanceof TEMStringFragment ? data.getIn().getStringFragments().indexOf((TEMStringFragment)match.intent) - 1 : 0;					
			
			if (tail.length() > 0)
			{
				data.getIn().getStringFragment(headFragmentIndex).fragment();
				data.getIn().reindex();
				
				//if (headFragmentIndex > 0)
				//	headFragmentIndex--;
			}
			
			data.getIn().getStringFragment(headFragmentIndex).setValue(head);
			data.getIn().getStringFragment(headFragmentIndex + 1).setValue(value);
			
			if (tail.length() > 0)
				data.getIn().getStringFragment(headFragmentIndex + 2).setValue(tail);
			
			generalisationFragment = data.getIn().getStringFragment(headFragmentIndex + 1);
		}
	}
	
	void destroyGeneralisationFragment()
	{
		if (generalisationFragment != null)
		{
			if (generalisationFragment.getParameter() != null)
				generalisationFragment.setParameter(null);
			
			int fragmentIndex = data.getIn().getStringFragments().indexOf(generalisationFragment);
			
			data.getIn().removeChild(generalisationFragment);
			
			if (fragmentIndex < data.getIn().getStringFragments().size())
			{
				TEMStringFragment tailFragment = data.getIn().getStringFragment(fragmentIndex);
				
				if (tailFragment.getParameter() == null)
					data.getIn().removeChild(tailFragment);
			}
			
			generalisationFragment = null;
			valueCache = null;
		}
	}
	
	public void setParameter(TEMParameter parameter)
	{
		if (generalisationFragment != null)
		{
			generalisationFragment.setParameter(parameter);
			
			if (parameter == null)
				destroyGeneralisationFragment();
			
			markDirty();
		}			
	}

	public TEMParameter getParameter()
	{
		if (generalisationFragment != null)
			return generalisationFragment.getParameter();
		return null;
	}
	
	public boolean isFragmented()
	{
		return false;
	}
	
	void addRCProperty(String value)
	{
		TEMIntent target = data.getIn();
		
		if (target.hasChildren())
		{
			TEMStringFragment lastFragment = target.getStringFragment(target.getStringFragments().size() - 1);
			
			if (lastFragment.getParameter() != null)
			{
				target.addNewFragment();
				lastFragment = target.getStringFragment(target.getStringFragments().size() - 1);
			}
				
			target = lastFragment;
		}
		
		target.setValue(target.getValue() + "\r\n\r\n'" + ((IUIProperty)uiProperty).getDescription() + "\r\n" + ((IUIProperty)uiProperty).getAttributeName() + "\t" + value);
	}
	
	public Image getImage()
	{
		try
		{
			getValue();
			
			return TestEditorImageManager.INSTANCE.getImage(generalisationFragment == null || generalisationFragment.getParameter() == null ? TestEditorImageManager.IMG_IN : (generalisationFragment.getParameter().getVariants().size() > 1 ? TestEditorImageManager.IMG_IN_PARAMETERISED : TestEditorImageManager.IMG_IN_SAMPLED));
			
		}
		catch (Exception e)
		{
			return super.getImage();
		}
	}
}
