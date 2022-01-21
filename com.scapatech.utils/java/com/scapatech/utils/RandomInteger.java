package com.scapatech.utils;

import java.util.*;

/**
 * A convenience class which performs two regularly needed operations involving
 * the selection of random integers
 */
public class RandomInteger
{
    Random r;
    int     upper;
    
    /** 
     * Standard constructor
     */
    public RandomInteger()
    {
        r = new Random();
    }
    
    /**
     *	Returns a random array of distinct integers between 0 and n-1
     *  ie getIntArray(5) could return [3, 0, 2, 1, 4]
     *
     * @param input The size of the array
     * @param An array of randomly ordered integers from 0 to (input - 1)
     */
    public static int[] getIntArray(int input)
    {
        int[] intarray = new int[input];
        for (int i=0; i<input; i++)
        {
            intarray[i] = 0;
        }
        
        
        for (int i=0; i<input; i++)
        {
            int num = nextInteger(i+1); 
            intarray[i] = num;
            for (int j=0; j<i; j++)
            {
                if ( intarray[j] >= num )
                {
                    intarray[j]++;
                }
            }
        }
       
        return intarray;
    }
        
    /**
     * Returns a random integer between 0 and input - 1
     *
     * @param input The size of possible choices
     * @return A random int between 0 and input - 1
     */
    public static int nextInteger(int input)
    {
        double randomValue = Math.random() * input;
        int h = (int) Math.floor(randomValue) + 1;

        
        return h-1;    
    }
}
