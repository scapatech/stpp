/**
 * @(#)SliderListener.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

public interface SliderListener extends java.util.EventListener
{
    public void sliderChanged(SliderEvent event);
    
    public void sliderChanging(SliderEvent event);
    
    public void sliderClicked(SliderClickedEvent event);
    
    public void sliderRightButtonPressed(SliderRMBEvent event);
}
