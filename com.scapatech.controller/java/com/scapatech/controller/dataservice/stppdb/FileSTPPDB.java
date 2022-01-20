package com.scapatech.controller.dataservice.stppdb;

import java.io.File;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.utils.logger.Logger;

public class FileSTPPDB extends STPPDB
{
	public FileSTPPDB(String callerDesc, File file, Logger logger, boolean readOnly, boolean create) throws SCException
	{
		super(logger);
		
		if (file.exists() || create)
		{
			if (create)
				file.getParentFile().mkdirs();
			
			dbPath = file.getPath();

			initialise(callerDesc, "org.sqlite.JDBC", "jdbc:sqlite:" + dbPath, readOnly);
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "No such file \"" + file.getPath() + "\"");
	}
}