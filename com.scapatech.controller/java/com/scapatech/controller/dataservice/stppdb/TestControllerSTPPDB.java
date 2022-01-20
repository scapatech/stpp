package com.scapatech.controller.dataservice.stppdb;

import java.io.File;

import com.scapatech.controller.SCException;
import com.scapatech.controller.testcontroller.STCTest;

public class TestControllerSTPPDB extends STPPDB
{
	public TestControllerSTPPDB(String methodDesc, STCTest project, boolean readOnly) throws SCException
	{
		super(project.getLogger());
		
		maxLogMessageSize = project.maxLogMessageSizeInControllerSTPPDB;
		
		dbPath = project.getResultFile();
		
		(new File(dbPath)).getParentFile().mkdirs();
		
		initialise(methodDesc, "org.sqlite.JDBC", "jdbc:sqlite:" + dbPath, readOnly);
	}
}