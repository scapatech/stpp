package com.scapatech.controller.mediator.collator;

/** The non-instantiable CollatorConectionConfiguration is an abstract placeholder for
 *  the specific configuration information of collator connections. Each actual connector
 *  is a subclass of the notional CollatorConnection and has alongside it a corresponding subclass of
 *  CollatorConnectionConfiguration which contains the specific configuration.
 *  <P>
 *  <STRONG>This class is work in progress</STRONG>
 */

public abstract interface CollatorConnectionConfiguration
{
    public String getConnector();
}
