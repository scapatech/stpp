package com.scapatech.controller.mediator;

public interface IMediator extends IDomManipulator
{
    public void	execute() throws MediatorDomException, MediatorAbandonException;
    
    public void setParameters( String[] input );
    
    public void setDisplayer(Displayer input);
    
    public void abandon();
}
