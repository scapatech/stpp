package com.scapatech.utils.slider;

import java.util.Vector;

public class Clock implements Runnable
{
    public static final long TICK_LENGTH = 1000; // millis
    
    Thread ticker, emitter;
    
    boolean running;
    
    int checkPeriod = 30; // secs
    
    Vector tickQueue = new Vector();
    
    Vector listeners = new Vector();
    
    public void start()
    {
        if (ticker == null)
        {
            running = true;
            
            ticker = new Thread(this);
            emitter = new Thread(new Emit());
            
            ticker.start();
            emitter.start();
        }
    }
    
    public void run()
    {
        long start = System.currentTimeMillis();
        
        long count = 0;
        
        long difference = 0;
        
        while (running)
        {
            try
            {
                ticker.sleep(TICK_LENGTH + difference);
                
                tick(count);
                
                difference = 0;

                if (count % checkPeriod == 0)
                {
                    difference = (System.currentTimeMillis() - start) - count * TICK_LENGTH;
                    
                    if (difference > 0)
                    {
                        count += difference/TICK_LENGTH;
                        difference = difference % TICK_LENGTH;
                    }
                    else
                    {
                        difference = difference/TICK_LENGTH + (TICK_LENGTH - difference % TICK_LENGTH);
                    }
                }
                
                count++;
            }
            catch (InterruptedException e)
            {
                running = false;
            }
        }
    }
    
    private synchronized void tick(long count)
    {
        tickQueue.addElement(new Long(count));
        notify();
    }
    

    class Emit implements Runnable
    {
        public void run()
        {
            while(running)
            {
                emitTick();
            }
        }
    }
    
    public synchronized void emitTick()
    {
        while (tickQueue.isEmpty())
        {
            try
            {
                wait();
            }
            catch (InterruptedException e){}        
        }
        
        long value = ((Long)tickQueue.lastElement()).longValue();
        
        tickQueue.removeAllElements();
        
        for (int i=0; i<listeners.size(); i++)
        {
            ((ClockListener)(listeners.elementAt(i))).tick(value);
        }    
    }
    
    public void addClockListener(ClockListener listener)
    {
        listeners.addElement(listener);
    }

    public void removeClockListener(ClockListener listener)
    {
        listeners.removeElement(listener);
    }


}    
    