package com.scapatech.testeditor.testharness;

import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.Path;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.STPPDB;

public class ApplicationSTPPDB extends STPPDB
{
	public ApplicationSTPPDB(String callerDesc, ApplicationTest test) throws SCException
	{
		super(test.getLogger());
		
		maxLogMessageSize = test.maxLogMessageSizeInSTPPDB;
		
		String stppdbDir = test.getStppdbDir();
		
		if (stppdbDir != null && stppdbDir.length() > 0)
		{
			IPath path = Path.fromOSString(stppdbDir.trim());
			
			path = path.append(test.getStatModelName() + ".db");
			
			dbPath = path.toOSString();
		}
		
		if (dbPath != null)
		{
			initialise(callerDesc, "org.sqlite.JDBC", "jdbc:sqlite:" + dbPath, false);
		}
		else 
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Cannot determine valid path for local STPPDB from " + test.getClass().getSimpleName() + " settings");
		}
	}
}