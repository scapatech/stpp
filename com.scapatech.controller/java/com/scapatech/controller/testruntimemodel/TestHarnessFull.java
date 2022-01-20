package com.scapatech.controller.testruntimemodel;

import com.scapatech.controller.testruntimemodel.iface.ITestHarness;
import com.scapatech.utils.logger.Logger;

public class TestHarnessFull extends TestHarness implements ITestHarness
{
	public TestHarnessFull(Logger logger)
	{
		super(logger);
	}
	
	public void harness(Modality m)
	{
		m.setHarness(new ModalityHarnessFull(this, m));
	}
}