package com.scapatech.web.collator;

import org.eclipse.jface.preference.IPreferenceStore;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.web.collator.proxy.PropertyManager;

public class EclipsePrefsPropertyManager extends PropertyManager
{
	IPreferenceStore preferenceStore;
	
	public EclipsePrefsPropertyManager() throws WebCollatorException
	{
   		preferenceStore = TestEditorPlugin.getDefault().getPreferenceStore();
	}
	
    public String getProperty(String in_prefix, String in_key) throws WebCollatorException
	{
		if (in_key.equals(WebPropertyManager.GUNZIP_RESPONSES) || in_key.equals(WebPropertyManager.DEBUG) || in_key.equals(WebPropertyManager.DEBUG_ERRORS) || in_key.equals(WebPropertyManager.DEBUG_PROPERTIES) || in_key.equals(WebPropertyManager.DEBUG_LOG_FILE_PER_CONNECTION) || in_key.equals(WebPropertyManager.CLIENT_AUTHENTICATION) || in_key.equalsIgnoreCase(WebPropertyManager.DEBUG_CAPTURE_TO_FILE) || in_key.equalsIgnoreCase(WebPropertyManager.DEBUG_IMAGES) || in_key.equalsIgnoreCase(WebPropertyManager.BACKCHANNEL_API) || in_key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_GETS) || in_key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_POSTS) || in_key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_COOKIES) || in_key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_MINIMAL))
			return preferenceStore.getBoolean(in_key) ? "ON" : "OFF";//$NON-NLS-1$
		else
			return preferenceStore.getString(in_key);
	}
}
