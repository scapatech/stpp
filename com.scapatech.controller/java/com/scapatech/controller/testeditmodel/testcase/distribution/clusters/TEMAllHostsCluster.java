package com.scapatech.controller.testeditmodel.testcase.distribution.clusters;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;

public class TEMAllHostsCluster extends TEMCluster
{
	public TEMAllHostsCluster(TEMTestCaseElement parent) throws TEMInvalidTestException
	{
		super(parent);
		
		name = "All Hosts";
	}
}

