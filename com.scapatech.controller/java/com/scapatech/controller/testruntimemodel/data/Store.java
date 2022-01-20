package com.scapatech.controller.testruntimemodel.data;

import java.util.Vector;

import com.scapatech.controller.testcontroller.STCModality;

/**
 * A <code>Store</code> is one of the two main components of a <code>History</code> object
 * (runtime metric history buffer). The other prime component is the <code>Display</code> which 
 * has the job of providing a visible window on the data held in the <code>Store</code>, i.e.
 * to draw the data on the graph. The job of the <code>Store</code> component is to actually
 * store the entire set of data accumulated during the run (up to the limit of the Stores's
 * size).
 *
 * The <code>Store</code> receives a series of timestamped values from the
 * <code>Modality</code> which must be stored. Rather than storing each individual
 * value (and its timestamp) of which there may be many (hundreds per second for example),
 * the Store stores the data at a resolution of one second. In other words each timestamped
 * value is slotted into (contributes to the value of) the appropriate data storage object
 * whose scope is one second.
 *
 * The <code>Store</code> is basically a Vector of <code>StaticStore</code> objects, one for
 * each second which has elapsed since the start of the execution phase of the test run. The
 * leading <code>CATCHERS_EXTENT</code> of these StaticStores each have a DynamicStore
 * associated with them. Each DynamicStore works in conjunction with its underlying 
 * StaticStore so that its value may be dynamically updated by the timestamped values 
 * received from the Modality. As time progresses the oldest DynamicStore (i.e. the one with
 * the earliest timestamp, the zeroth element of the <code>catchers</code> Vector) is 
 * 'peeled away' from its StaticStore (which is left as an unchangeable part of the
 * metric's history) and added to the end of the <code>catchers<code> Vector where it
 * creates a new underlying <code>StaticStore</code> which can then be updated by further
 * incoming timestamped values.
 */

public class Store extends Vector
{
	public Object catchers_LOCK = new Object();
	
    /**
     * Any timestamped values received from the Modality whose timestamps are more
     * than <code>CATCHERS_EXTENT<code> seconds earlier than the latest timestamp
     * held by this <code>Store</code> are discarded.
     */
//    public static final int CATCHERS_EXTENT = 5; //5 seconds
    public static final int CATCHERS_EXTENT = 10; //10 seconds
//    public static final int CATCHERS_EXTENT = 60; //60 seconds
//    public static final int CATCHERS_EXTENT = 60 * 60; //60 minutes
    public static final int PERFMON_EXTENT = 5; //5 seconds
    
    /**
     * The resolution of this <code>Store</code> measured in milliseconds, i.e.
     * the time width of the data objects (<code>DynamicStore</code>s and 
     * <code>StaticStore</code>s) which 'catch' the timestamped values received
     * from the <code>Modality</code>
     */
    public static final int PERIOD = 1000;
    
    /**
     * The number of seconds (data storage objects) at the very leading edge of this
     * <code>Store</code> (i.e. the very latest data held by this <code>Store</code>)
     * which are made unavailable to the <code>Display</code> associated with this 
     * <code>Store</code> because they are generally considered to be too incomplete.
     * The data displayed is always <code>DISPLAY_LAG</code> seconds out of date.
     */
    public static final int DISPLAY_LAG = 2;

    // The History to which this Store belongs
    History history;
    
    /*  A Vector of DynamicStores of size CATCHERS_EXTENT. These DynamicStores 'catch' the
        timestamped values received from the Modality. In other words each timestamped
        value is slotted into a DynamicStore according to its timestamp and contributes
        to the overall value of that DynamicStore */
    Vector catchers;
    
    // The index of the last catcher to receive a timestamped value
    int lastCatcherIndex;
    
    //SDMeasuredVariableRepresentation variable;
    boolean allow_fakes = false;
    
    /**
     * Constructor
     * @param history the <code>History</code> to which this <code>Store</code>
     * is to belong
     */
    public Store(History history)
    {
        this.history = history;
        
        catchers = new Vector(CATCHERS_EXTENT);
        
        /*  The subclass of DynamicStores which form the catchers Vector depends on 
            the type of History. The different subclasses of DynamicStore aggregate
            the timestamped values in different ways */
        switch (history.getType())
        {
            case History.SUM:
            
                for (int i=0; i<CATCHERS_EXTENT; i++)
                {
                    catchers.addElement(new SumStore());
                }    
                break;

            case History.AVERAGE:
                
                for (int i=0; i<CATCHERS_EXTENT; i++)
                {
                    catchers.addElement(new AverageStore());
                }    
                break;
                
            case History.USERCOUNT:
            
                for (int i=0; i<CATCHERS_EXTENT; i++)
                {
                    catchers.addElement(new UsercountStore());
                }    
                break;
        }        
    }

    void setAllowFakes(boolean allow) {
    	allow_fakes = allow;	
    }
    
    /*
    void setSDMeasuredVariable(SDMeasuredVariableRepresentation var) {
    	variable = var;	
    }
    */
    
    /**
     * Gets a <code>DynamicStore</code> from the <code>catchers</code> Vector 
     * specified by index
     * @param i an index into the <code>catchers</code> Vector
     * @return the <code>DynamicStore</code> at the specified index
     */
    DynamicStore catcherAt(int i)
    {
        return (DynamicStore)catchers.elementAt(i);
    }
    
    /**
     * Gets a <code>StaticStore</code> from this <code>Store</code> specified by index
     * @param i an index into this <code>Store</code>
     * @return the <code>StaticStore</code> at the specified index
     */
    StaticStore storeAt(int i)
    {
        return (StaticStore)elementAt(i);
    }
    
    /**
     * Removes all <code>StaticStore</code>s from this <code>Store</code>
     */
    public void clear()
    {
        removeAllElements();
    }
    
    /**
     * The method by which this <code>Store</code> receives timestamped values
     * from its <code>Modality</code>.
     * @param timeStamp the timestamp of the value
     * @param value the value itself
     */
    public void update(long timeStamp, float value, boolean fake)
    {
    	synchronized (STCModality.classLock)
        {

            /*
             * The very first value received will cause the catchers Vector to
             * be initialised
             */
            if (size() == 0)
            {
                initialiseCatchers(timeStamp);
            }

            // Ensure the timestamp is not too old (otherwise it is simply
            // discarded)
            if (timeStamp >= catcherAt(0).timeStamp)
            {
                /*
                 * Find the index of the DynamicStore whose time range contains
                 * the timestamped value
                 */
                int catcherIndex = findCatcher(round(timeStamp));

                switch (history.getType())
                {
                case History.SUM:

                    /*
                     * With a SUM type History the appropriate DynamicStore is
                     * simply updated with the new value
                     */
                    //
                    // Deadlock Saver
                    //
                    synchronized (STCModality.classLock)
                    {
                        catcherAt(catcherIndex).update(value);
                    }
                    //
                    // End Deadlock Saver
                    //

                    break;

                case History.AVERAGE:

                    /*
                     * With an AVERAGE type History the appropriate DynamicStore
                     * is simply updated with the new value
                     */
                    //
                    // Deadlock Saver
                    //
                    synchronized (STCModality.classLock)
                    {
                        catcherAt(catcherIndex).update(value);
                    }
                    //
                    // End Deadlock Saver
                    //

                    break;

                case History.USERCOUNT:

                    /*
                     * With a USERCOUNT type History, wherein each DynamicStore
                     * uses a weighted sum to aggregate its values, the new
                     * value must be subjected to a weighting factor before the
                     * appropriate DynamicStore is updated
                     */
                	
                	//System.out.println("Usercount new value:[" + value + "] - History length:[" + size() + "]");

                    /*
                     * The weighting factor is based on the new value's duration
                     * as a proportion of its DynamicStore's total time range
                     * (1000 ms).
                     */
                    float factor = (float) (1000 - (timeStamp - catcherAt(catcherIndex).timeStamp)) / 1000;

                    //
                    // Deadlock Saver
                    //
                    synchronized (STCModality.classLock)
                    {
                        catcherAt(catcherIndex).update(factor * value);
                    }
                    //
                    // End Deadlock Saver
                    //

                    /*
                     * All DynamicStore's after the DynamicStore which 'caught'
                     * the timestamped value are also effected by it and must be
                     * updated. Note that in their cases the biasing factor will
                     * be 1 because the new value endures throughout their
                     * entire ranges.
                     */
                    for (int i = catcherIndex + 1; i < CATCHERS_EXTENT; i++)
                    {
                        //
                        // Deadlock Saver
                        //
                        synchronized (STCModality.classLock)
                        {
                            catcherAt(i).update(value);
                        }
                        //
                        // End Deadlock Saver
                        //
                    }

                    break;
                }

                //
                // HYADES VARIABLE OUTPUT
                //  
                if (!fake || allow_fakes)
                {

                    StaticStore tmp = catcherAt(catcherIndex).staticStore;

                    //long abstime = history.graph.panel.modality.project.getTestAbsoluteTime(tmp.timeStamp);
                    //variable.setMeasuredValue(abstime, tmp.value);
                }
            }
            else
            {
                System.out.println("DISCARDED EVENT! - " + value + " " + timeStamp + " < " + catcherAt(0).timeStamp);
            }
        }

    }
    
    /**
     * Rounds a timestamp in milliseconds down to the nearest multiple of 
     * <code>PERIOD</code>
     * @param timeStamp a timestamp in milliseconds
     * @return the rounded timestamp
     */
    long round(long timeStamp)
    {
        return (long)(timeStamp/PERIOD) * PERIOD;
    }    
    
    /**
     * Initialising catchers simply means giving all the <code>DynamicStore</code>s
     * in the <code>catchers</code> Vector an initial timestamp based on the first
     * timestamped value received from the Modality during a particular test run.
     * @param timeStamp a timestamp in milliseconds
     */
    void initialiseCatchers(long timeStamp)
    {
    	synchronized(STCModality.classLock) {
    	
	        /*  Note : the catchers Vector always keeps one DynamicStore ahead of the latest
	            actual timestamp received. This is needed for the USERCOUNT type of History
	            so that the latest value received can carry forward into the future (e.g. if
	            the usercount reaches say 10 during some second then all future seconds will
	            also have a value of 10 until further notice. */
	            
	        // Round the timestamp down to the nearest second
	        timeStamp = round(timeStamp);    
	            
	        // Subtract 3 seconds to obtain the timestamp for the first catcher (DynamicStore)
	        timeStamp -= (CATCHERS_EXTENT - 2) * PERIOD;        
	        
	        // Allocate timestamps to all 5 catchers using a 1 second increment
	        for (int i=0; i<CATCHERS_EXTENT; i++)
	        {
	            catcherAt(i).initialise(timeStamp);
	         
	            timeStamp += PERIOD;
	        }
	        
	        // Initialise lastCatcherIndex
	        lastCatcherIndex = CATCHERS_EXTENT - 2;
    	}
    }    
    
    /**
     * Finds the <code>DynamicStore</code> in the <code>catchers</code> Vector into
     * which the given timeStamp slots. Note that this method invokes the process by 
     * which the <code>catchers</code> Vector moves forward through time such that 
     * there will always be a DynamicStore to 'catch' the timestamped values.
     * @param timeStamp a timestamp in milliseconds
     * @return the index in the <code>catchers</code> Vector of the DynamicStore
     * whose time range includes the given timestamp
     */
    int findCatcher(long timeStamp)
    {
    	synchronized(STCModality.classLock) {
	        /*  Check it isn't the same DynamicStore as last time (an optimisation
	            for high throughput) */
	        if (timeStamp == catcherAt(lastCatcherIndex).timeStamp)
	        {
	            return lastCatcherIndex;
	        }
	        
	        //  Move the catchers Vector forward if necessary
	        while(timeStamp > catcherAt(CATCHERS_EXTENT - 2).timeStamp)
	        {
	            cycleCatchers();
	        }
	        
	        // Convert the timeStamp to an index in the catchers Vector
	        return (int)(timeStamp - catcherAt(0).timeStamp)/1000;
    	}
    }
    
    /**
     * The mechanism by which the <code>catchers</code> Vector moves forward
     * throught time and this <code>Store</code> grows in size.
     * The oldest <code>DynamicStore</code> in the <code>catchers</code> Vector
     * is removed from the beginning of the Vector, leaving its underlying 
     * <code>StaticStore</code> as an unchangeable part of the metric history,
     * and is then added to the end of the Vector where it creates a new
     * underlying StaticStore.
     */
    void cycleCatchers()
    {
    	synchronized(STCModality.classLock) {
	        DynamicStore oldest = catcherAt(0);
	
			//
			// HYADES VARIABLE OUTPUT
			//        
	        StaticStore stat = oldest.staticStore;
	
			//long abstime = history.graph.panel.modality.project.getTestAbsoluteTime(stat.timeStamp);
	        
	        oldest.clear();
	        
	        catchers.removeElementAt(0);
	        
	        oldest.initialise(catcherAt(CATCHERS_EXTENT - 2));
	        
	        catchers.addElement(oldest);
    	}
    }
    
    /**
     * Performs an efficient binary search of the <code>StaticStore</code>s held in this
     * <code>Store</code> using a timestamp as the search criteria
     * @param timeStamp the timeStamp for which the corresponding <code>StaticStore</code>
     * is required.
     * @return the index of the StaticStore whose time range contains the given timestamp
     * If no such StaticStore exists then the index of the nearest, later StaticStore is
     * returned. If the given timeStamp is later than any StaticStores then -1 is
     * returned.
     */
    private int findIndex(long timeStamp)
    {
        timeStamp = round(timeStamp);
        
        if (timeStamp > storeAt(size() - 1).timeStamp)
        {
            return -1;
        }
        
        if (timeStamp < storeAt(0).timeStamp)
        {
            return 0;
        }    

        int min = 0;
        int max = size() - 1;
            
        int i = max - min;
            
        while (!(storeAt(i).timeStamp == timeStamp))
        {
            if (timeStamp > storeAt(i).timeStamp)
            {
                min = i;
                        
                i++;
                        
                if (storeAt(i).timeStamp == timeStamp || timeStamp < storeAt(i).timeStamp)
                {
                    return i;
                }
            }
            else
            {
                max = i;
                        
                i--;
                        
                if (storeAt(i).timeStamp == timeStamp)
                {
                    return i;
                }
                        
                if (timeStamp > storeAt(i).timeStamp)
                {
                    return max;
                }    
            }
                
            i = min + (max - min)/2;
        }
        
        return i;
    }
    
    /**
     * The <code>Display</code> associated with this <code>Store</code> is a rather
     * volatile entity which is totally recreated whenever the horizontal (elapsed 
     * time) axis of the graph is changed. The recreation is invoked from this method.
     * The timestamps corresponding to the visible extremities of the elapsed time
     * scale are converted to indices of <code>StaticStore<code>s held by this
     * <code>Store</code>, and for those indices, and all indices inbetween, the 
     * <code>Display</code> is updated.
     * @param startTimeStamp the timestamp in milliseconds corresponding to the
     * leftmost visible end of the elapsed time scale of the graph.
     * @param endTimeStamp the timestamp in milliseconds corresponding to the
     * rightmost visible end of the elapsed time scale of the graph.
     */     
    public void generateDisplay(long startTimeStamp, long endTimeStamp)
    {
        //
        // Deadlock Saver
        //
        synchronized (STCModality.classLock) {
            
            if (size() > 0)
            {
                int start = findIndex(startTimeStamp);
                
                if (start == -1) return;

                int end = findIndex(endTimeStamp);
                
                if (end == -1 || end == size() - 1)
                {
                    end = size() - 2;
                }    
                
                /*
                for (int i=start; i<end; i++)
                {
                    history.getDisplay().update(i, true, 0);
                }
                */
            }    
        }
        //
        // End Deadlock Saver
        //
    }
    
    /**
     * All <code>StaticStore</code>s whose timestamps are earlier than that given
     * are removed from this <code>Store</code>.
     * @param timeStamp the timestamp before which all data is destroyed.
     */
    public void deleteOldHistory(long timeStamp)
    {
        //
        // Deadlock Saver
        //
        synchronized (STCModality.classLock) {
            if (size() > 0)
            {
                int index = findIndex(timeStamp);
                
//                if (index == -1 || index == size())
                if (index == -1)
                {
                    removeAllElements();
                }
                else
                {
                    removeRange(0,index);
//                    for (int i=0; i<index; i++)
//                    {
//                        removeElementAt(0);
//                    }
                }
            }    
        }
        //
        // End Deadlock Saver
        //
    }
    
    /**
     * Gets the latest data held by this <code>Store</code>
     * @param period the number of seconds worth of data required
     * @return the average of the values of the last <code>period</code>
     * StaticStores held by this <code>Store</code>.
     */
    public float getLatest(int period)
    {
        if (period == 0)
        {
            period = CATCHERS_EXTENT;
        }    
        
        try
        {
            return getAverage(period * 1000);
        }
        catch (ArrayIndexOutOfBoundsException e)
        {
            return 0;
        }    
    }
    
    /**
     * A DynamicStore sits on top of a StaticStore providing it with the 
     * additional data and functionality necessary for it to be dynamically
     * updated with new timestamped values received from the Modality
     */
    abstract class DynamicStore
    {
        // The timeStamp of this DynamicStore
        long timeStamp;
    
        // The StaticStore underlying this DynamicStore
        public StaticStore staticStore;
        
        /**
         * Initialise this DynamicStore, i.e. provide it with a timestamp
         * @param timeStamp the timestamp to be used for this DynamicStore
         */
        public void initialise(long timeStamp)
        {
            this.timeStamp = timeStamp;
            
            staticStore = null;
        }
        
        /**
         * Initialise this DynamicStore, i.e. provide it with a timestamp
         * @param previous the previous DynamicStore in the catchers Vector
         */
        public void initialise(DynamicStore previous)
        {
            initialise(previous.timeStamp + PERIOD);
        }

        /**
         * Clear this DynamicStore, i.e. disassociate it from its underlying
         * StaticStore
         */
        public void clear()
        {
            staticStore = null;
        }
        
        /**
         * Update this DynamicStore with a new value
         * @param value the new value
         */
        public abstract void update(float value);
    }
    
    /**
     * A subclass of DynamicStore wherein new values received from the Modality
     * are aggragated as a simple average.
     */
    class AverageStore extends DynamicStore
    {
        // Keeps a count of the number of timestamped values received so far
        int count;
        
        /**
         * Initialise this AverageStore, i.e. give it a timestamp and create
         * a new underlying StaticStore
         */
        public void initialise(long timeStamp)
        {
            super.initialise(timeStamp);
            
            // The new StaticStore is created as a placeHolder (dummy)
            staticStore = createStaticStore(timeStamp, 0, true);
        }
        
        /**
         * Update this AverageStore with a new value
         * @param value the new value
         */
        public void update(float value)
        {
            if (value != 0)
            {
                /*  A zero value for an AVERAGE type History can only be generated
                    by the Modality's data padder, therefore any non-zero value must
                    indicate that the value is real data and therefore the StaticStore
                    loses its placeHolder (dummy) status */
                staticStore.placeHolder = false;
                
                count++;

                staticStore.updateAverage(value, count);
            }    
        }
        
        /**
         * Clear this AverageStore, i.e. disassociate it from its underlying
         * StaticStore and reset its count
         */
        public void clear()
        {
            super.clear();
            
            count = 0;
        }    
    }    

    /**
     * A subclass of DynamicStore wherein new values received from the Modality
     * are aggragated as a simple sum.
     */
    class SumStore extends DynamicStore
    {
        /**
         * Initialise this SumStore, i.e. give it a timestamp and create
         * a new underlying StaticStore
         */
        public void initialise(long timeStamp)
        {
            super.initialise(timeStamp);
            
            /*  For a SUM type History the zero values generated by the Modality's 
                data padder are of equal significance to the real values as far
                as the averaging applied by the Display is concerned, therefore
                its StaticStore's are never marked as placeHolders*/    
            staticStore = createStaticStore(timeStamp, 0, false);
        }    

        /**
         * Update this SumStore with a new value
         * @param value the new value
         */
        public void update(float value)
        {
            staticStore.updateSum(value);
        }
    }    
    
    /**
     * A subclass of SumStore wherein new values received from the Modality
     * are aggregated as a weighted sum, and new StaticStores are intitialised
     * with the same value as their immediate predecessors.
     */
    class UsercountStore extends SumStore
    {
        public void initialise(DynamicStore previous)
        {
            this.timeStamp = previous.timeStamp + PERIOD;
            
            /*  For a USERCOUNT type History the zero values generated by the Modality's 
                data padder are of equal significance to the real values as far
                as the averaging applied by the Display is concerned, therefore
                its StaticStore's are never marked as placeHolders*/    
            staticStore = createStaticStore(timeStamp, previous.staticStore.value, false);
        }
    }    
        
    /**
     * The <code>StaticStore</code> class is the basic storage object used by this
     * <code>Store</code>. The <code>Store</code> is basically a Vector of 
     * <code>StaticStore</code>s.
     * The <code>StaticStore</code> is little more than a container for a timestamp
     * and a value, although it also has a <code>placeHolder</code> property which
     * may indicate (depending on the type of History) whether or not its value is
     * based on real data received from the runtime engine, or dummy data received
     * from the Modality's data padder.
     */
    class StaticStore
    {
        /**
         * The timestamp (sourced ultimately from the runtime engine) for this
         * StaticStore
         */
        public long timeStamp;
        
        /**
         * The value held by this StaticStore
         */
        public float value;
        
        /**
         * True if this StaticStore is part of an AVERAGE type History and is an 
         * aggregation of only dummy values (sourced from the Modality's data padder)
         */
        public boolean placeHolder;
        
        /**
         * Constructor
         * @param timeStamp the timestamp, in milliseconds rounded down to the nearest
         * second, of this StaticStore
         */
        public StaticStore(long timeStamp)
        {
            this.timeStamp = timeStamp;
        }
        
        /**
         * Constructor
         * @param timeStamp the timestamp, in milliseconds rounded down to the nearest
         * second, of this StaticStore
         * @param value the initial value for this StaticStore
         */
        public StaticStore(long timeStamp, float value)
        {
            this(timeStamp);
            
            this.value = value;
        }    
        
        /**
         * Incorporate a new value into the aggregated value already held by this
         * StaticStore using an average as the aggregation algorithm
         * @param value the new value to be incorporated
         * @param count the number of values incorporated so far (including the new
         * one)
         */
        public void updateAverage(float value, int count)
        {
            float oldValue = this.value;
                
            if (value != 0)
            {
                this.value = (((this.value * (count - 1))) + value) / count;
            }    
                
            updateDisplay(timeStamp, oldValue, count > 0);
        }
        
        /**
         * Incorporate a new value into the aggregated value already held by this
         * StaticStore using a sum as the aggregation algorithm
         * @param value the new value to be incorporated
         */
        public void updateSum(float value)
        {
            float oldValue = this.value;
            
            this.value += value;
            
            updateDisplay(timeStamp, oldValue, false);
        }

        /**
         * Debugging method
         */
        public void display()
        {
            System.out.println(timeStamp + " " + value);
        }    
    }
    
    /**
     * Create a new <code>StaticStore</code>, insert it at the correct point in this 
     * <code>Store</code>, and update the <code>Display</code>
     * @param timeStamp the timeStamp for the new StaticStore
     * @param value the initial value for the new StaticStore
     * @param placeHolder sets the placeHolder property for the new StaticStore
     * @return the newly created StaticStore
     */
    StaticStore createStaticStore(long timeStamp, float value, boolean placeHolder)
    {
        // Create the StaticStore
        StaticStore staticStore = new StaticStore(timeStamp, value);
        staticStore.placeHolder = placeHolder;
        
        int i = 0;
        
        if (size() == 0)
        {
            // This is the first StaticStore to be inserted into this Store
            addElement(staticStore);
        }
        else
        {
            /*  Iterate backwards through the StaticStores till we find the correct
                place to insert the new one */
            i = size() - 1;
            while(staticStore.timeStamp < storeAt(i).timeStamp)
            {
                i--;
            }    
            
            if (i == size() - 1)
            {
                // The new StaticStore is appended to the end of this Store
                addElement(staticStore);
                
                i = size() - 1;
            }
            else
            {
                // The new StaticStore is inserted into this Store
                insertElementAt(staticStore, i);
            }    
        }
        
        // Update the Display
        //history.getDisplay().update(i, true, 0);
        
        return staticStore;
    }
    
    /**
     * Update the <code>Display</code> to reflect this updated <code>Store</code>
     * @param timeStamp the timestamp of a StaticStore which has just been created, 
     * or had its value updated
     * @param oldValue the value of the StaticStore before it was updated
     * @param newValue true if the StaticStore has just been created
     */
    void updateDisplay(long timeStamp, float oldValue, boolean newValue)
    {
        // Find the index of the updated StaticStore
        int i = size() - 1;
        while(timeStamp < storeAt(i).timeStamp) i--;
            
        // Update the display    
        //history.getDisplay().update(i, newValue, oldValue);
    }
    
    /**
     * Gets the average value of the most recent <code>StaticStore</code>s held
     * by this <code>Store</code>.
     * @param windowSize the number of seconds over which to average
     * @return the average value of the last <code>windowSize</code>
     * <code>StaticStore</code>s
     */
    public float getAverage(int windowSize) throws ArrayIndexOutOfBoundsException
    {
        /*  Bear in mind that the last DISPLAY_LAG StaticStores are ignored for display
            purposes */
        
        /*  Find the index of the earlist StaticStore that falls within the scope of the
            required window size */
        int start = findIndex(storeAt(size() - (1 + DISPLAY_LAG)).timeStamp - (windowSize));
            
        // Ensure the start index does not fall within the DISPLAY_LAG
        if (start >= size() - (1 + DISPLAY_LAG))
        {
            return storeAt(size() - (1 + DISPLAY_LAG)).value;
        }
        else
        {
            // Initialise variables used to calculate average
            float total = 0;
            int count = 0;
            
            // Cycle through StaticStores from start index to end
            for (int i=start; i<size() - (1 + DISPLAY_LAG); i++)
            {
                // Ensure that only non zero values are counted when History is AVERAGE type
                if (history.getType() != History.AVERAGE || (history.getType() == History.AVERAGE && storeAt(i).value > 0))
                {
                    count++;
                    total += storeAt(i).value;
                }    
            }
            
            if (count == 0)
            {
                return 0;
            }
            else
            {
                return total/(float)count;
            }    
        }
    }    
}    
