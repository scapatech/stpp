package com.scapatech.generic.ThinClient.scripting.examples;

import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.ui.help.Help;

public class ThinClientHelpExamples extends ThinClientHelp
{
	ThinClientHelpExampleFundamentals fundamentalsHelp;
	ThinClientHelpExampleTimersAndMessages timersHelp;
	ThinClientHelpExampleGeneralisation generalisationHelp;
	ThinClientHelpExampleWinPerf winperfHelp;
	
	public ThinClientHelpExamples(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scripting_examples");
		
		fundamentalsHelp = new ThinClientHelpExampleFundamentals(this);
		timersHelp = new ThinClientHelpExampleTimersAndMessages(this);
		generalisationHelp = new ThinClientHelpExampleGeneralisation(this);
		winperfHelp = new ThinClientHelpExampleWinPerf(this);
		
		subTopicProviders.add(fundamentalsHelp);
		subTopicProviders.add(timersHelp);
		subTopicProviders.add(generalisationHelp);
		subTopicProviders.add(winperfHelp);
	}
}
