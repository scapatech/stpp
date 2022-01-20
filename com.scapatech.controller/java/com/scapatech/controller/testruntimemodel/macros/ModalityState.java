package com.scapatech.controller.testruntimemodel.macros;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;

/**
     * Embodies the state of a Modality which must be recreated when replaying a Macro.
     * The state of a Modality specifies the population size, driving metric, task rate
     * units, think time, active tasks ramping state, trace visibility for each metric,
     * average graphing period for each metric, and visible max and min values on each
     * of the vertical scales.
     */

public class ModalityState
{
    // Modality name used as unique identifier
    String id;
    
    // Population size
    public int population;
 
 	// Task sequential picker initial value
 	public int task_seq_picker;
    
    // Driving metric (Modality.PERIOD_MODE, or Modality.NUMBER_MODE)
    public int mode;

    /*  Task Rate units (Modality.TASKS_PER_SECOND, Modality.TASKS_PER_MINUTE,
        or Modality.TASKS_PER_HOUR) */
    public int units;
    
    // Think time in milliseconds
    public int think;
    
    // True if active tasks ramping is on, false if not
    public boolean ramp;

    // a change to the ramping wait time
    public int ramp_wait;
    
    // a change to the ramping multiplier
    public int ramp_mult;

    // a change to the autoresonate
    public int autoresonate;

    // a change to the bandwidth
    public int bandwidth;
    
    public double wait_mult;

    // a change to the autoresonate
    public boolean use_artificial_limit;

    // a change to the autoresonate
    public int artificial_count;

    // a change to the autoresonate
    public int timer_cutoff;
    
    // Boolean for each metric describing visibility
    public boolean [] traceVisible = {true, true, true, true, true};
    
    // Graph Averaging period for each metric (zero equals automatic averaging)
    public int [] averagePeriods = {0, 0, 0, 0, 0};
    
    // Minimum visible values on each of the 4 vertical scales
    public double [] scaleMins = {0, 0, 0, 0};
    
    // Maximum visible values on each of the 4 vertical scales
    public double [] scaleMaxs = {10, 10, 10, 10000};
    
    /**
     * Constructor
     * @param id the name of the Modality used as unique identifier
     */
    public ModalityState(String id)
    {
        this.id = id;
    }
    
    /**
     * Constructor
     * @param id the name of the Modality used as unique identifier
     * @param population population size
     * @param mode driving metric (Modality.PERIOD_MODE, or Modality.NUMBER_MODE)
     * @param units Task Rate units (Modality.TASKS_PER_SECOND, 
     * Modality.TASKS_PER_MINUTE, or Modality.TASKS_PER_HOUR)
     * @param think think time in milliseconds
     * @param ramp true if active tasks ramping is on, false if not
     */
    public ModalityState(String id, int population, int mode, int units, int think, boolean ramp, int ramp_wait, int ramp_mult, int autoresonate, int bandwidth, int wait_mult, boolean use_artificial_limit, int artificial_count, int timer_cutoff, int task_seq_picker)
    {
        this.population = population;
        this.mode = mode;
        this.think = think;
        this.units = units;
        this.ramp = ramp;
        this.ramp_wait = ramp_wait;
        this.ramp_mult = ramp_mult;
        this.autoresonate = autoresonate;
        this.bandwidth = bandwidth;
        this.wait_mult = wait_mult;
        this.use_artificial_limit = use_artificial_limit;
        this.artificial_count = artificial_count;
        this.timer_cutoff = timer_cutoff;
        this.task_seq_picker = task_seq_picker;
    }
    
    /**
     * Constructor
     * @param element a DOM element describing this ModalityState
     */
    public ModalityState(Element element, String macroName) throws ProjectFileParseException
    {
        id = element.getAttribute("id");
        
        try
        {
            population = Integer.valueOf(element.getAttribute("population")).intValue();
            
            String modeStr = element.getAttribute("mode");
            
            if (modeStr.equals("PERIOD"))
            {
                mode = Modality.PERIOD_MODE;
            }
            else if (modeStr.equals("NUMBER"))
            {
                mode = Modality.NUMBER_MODE;
            }
            
            String unitsStr = element.getAttribute("units");
            
            if (modeStr.equals("TPS"))
            {
                units = Modality.TASKS_PER_SECOND;
            }
            else if (modeStr.equals("TPM"))
            {
                units = Modality.TASKS_PER_MINUTE;
            }
            else if (modeStr.equals("TPH"))
            {
                units = Modality.TASKS_PER_HOUR;
            }
            
            think = Integer.valueOf(element.getAttribute("think")).shortValue();

            ramp = Boolean.valueOf(element.getAttribute("ramp")).booleanValue();
            
            try {
                ramp_wait = Integer.valueOf(element.getAttribute("ramp_wait")).intValue();
            } catch (Exception e) {
                ramp_wait = 1000;
            }//end try catch

            try {
                ramp_mult = Integer.valueOf(element.getAttribute("ramp_wait")).intValue();
            } catch (Exception e) {
                ramp_mult = 8;
            }//end try catch

			try {
                autoresonate = Integer.valueOf(element.getAttribute("autoresonate")).intValue();
			} catch (Exception e) {
				autoresonate = 0;
			}//end try catch
            

			try {
                bandwidth = Integer.valueOf(element.getAttribute("bandwidth")).intValue();
			} catch (Exception e) {
				bandwidth = 0;
			}//end try catch

			try {
				wait_mult = Double.valueOf(element.getAttribute("wait_mult")).doubleValue();
			} catch (Exception e) {
				wait_mult = 1.0;
			}//end try catch

			try {
                use_artificial_limit = Boolean.valueOf(element.getAttribute("use_artificial_limit")).booleanValue();
			} catch (Exception e) {
				use_artificial_limit = false;
			}//end try catch

			try {
                artificial_count = Integer.valueOf(element.getAttribute("artificial_count")).intValue();
			} catch (Exception e) {
				artificial_count = 0;
			}//end try catch

			try {
                timer_cutoff = Integer.valueOf(element.getAttribute("timer_cutoff")).intValue();
			} catch (Exception e) {
				timer_cutoff = 100;
			}//end try catch

			try {
                task_seq_picker = Integer.valueOf(element.getAttribute("task_seq_picker")).intValue();
			} catch (Exception e) {
				task_seq_picker = 1;
			}//end try catch
            
            NodeList preferences = element.getElementsByTagName("preferences");
            int prefsCount = preferences.getLength();
        
            for (int i=0; i<prefsCount; i++)
            {
                Element preference = (Element)(preferences.item(i));
                
                String metricStr = preference.getAttribute("metric");
                
                int metric = -1;
                
                for (int j=0; j<Modality.metricXMLNames.length; j++)
                {
                    if (metricStr.equals(Modality.metricXMLNames[j]))
                    {
                        metric = j;
                        break;
                    }
                }    
                        
                if (metric == -1)
                {
                    throw new ProjectFileParseException("Unrecognized metric name \"" + metricStr + "\" in <preferences> of macro " + macroName);
                }    

                
                String visibleStr = preference.getAttribute("visible");
                
                if (!visibleStr.equals(""))
                {
                    traceVisible[metric] = Boolean.valueOf(visibleStr).booleanValue();
                }
                
                String periodStr = preference.getAttribute("period");
                
                if (!periodStr.equals(""))
                {
                    averagePeriods[metric] = Integer.valueOf(periodStr).intValue();
                }
                
                String scaleMinStr = preference.getAttribute("scalemin");
                
                if (!scaleMinStr.equals(""))
                {
                    scaleMins[metric] = Double.valueOf(scaleMinStr).doubleValue();
                }
                
                String scaleMaxStr = preference.getAttribute("scalemax");
                
                if (!scaleMaxStr.equals(""))
                {
                    scaleMaxs[metric] = Double.valueOf(scaleMaxStr).doubleValue();
                }                    
            }
        }
        catch (NumberFormatException e)
        {
            throw new ProjectFileParseException("Cannot parse number in initial state of task " + id + " in macro " + macroName + " in .test file");
        }
    }
    
    public void print()
    {
        System.out.println("population=" + population + " mode=" + mode + " think=" + think + " ramp=" + ramp + " autoresonate=" + autoresonate + " bandwidth=" + bandwidth + " wait multiplier=" + wait_mult + " task seq picker=" + task_seq_picker);
    }    
    
    /**
     * Save this ModalityState as a DOM element within an XML Document
     * @param document the XML Document to which to save
     */
    public Element save(Document document) throws java.io.IOException
    {
        Element docElement = document.getDocumentElement();
        
        Element element = document.createElement("modality_state");
        
        element.setAttribute("id", id);
        
        element.setAttribute("population", String.valueOf(population));
        
        if (mode == Modality.PERIOD_MODE)
        {
            element.setAttribute("mode", "PERIOD");
        }
        else
        {
            element.setAttribute("mode", "NUMBER");
        }
        
        switch (units)
        {
            case Modality.TASKS_PER_SECOND:
                element.setAttribute("units", "TPS");
                break;
                
            case Modality.TASKS_PER_MINUTE:
                element.setAttribute("units", "TPM");
                break;

            case Modality.TASKS_PER_HOUR:
                element.setAttribute("units", "TPH");
                break;
        }                
      
        element.setAttribute("think", String.valueOf(think));
        
        element.setAttribute("ramp", String.valueOf(ramp));

        element.setAttribute("ramp_wait", String.valueOf(ramp_wait));
        
        element.setAttribute("ramp_mult", String.valueOf(ramp_mult));

        element.setAttribute("autoresonate", String.valueOf(autoresonate));

        element.setAttribute("bandwidth", String.valueOf(bandwidth));

        element.setAttribute("wait_mult", String.valueOf(wait_mult));

        element.setAttribute("use_artificial_limit", String.valueOf(use_artificial_limit));

        element.setAttribute("artificial_count", String.valueOf(artificial_count));

        element.setAttribute("timer_cutoff", String.valueOf(timer_cutoff));

        element.setAttribute("task_seq_picker", String.valueOf(task_seq_picker));

        for (int i=0; i<Modality.metricXMLNames.length; i++)
        {
            Element preferenceElement = document.createElement("preferences");
            
            preferenceElement.setAttribute("metric", Modality.metricXMLNames[i]);
            
            preferenceElement.setAttribute("visible", String.valueOf(traceVisible[i]));
            
            preferenceElement.setAttribute("period", String.valueOf(averagePeriods[i]));
            
            if (i<4)
            {
                preferenceElement.setAttribute("scalemin", String.valueOf(scaleMins[i]));
                
                preferenceElement.setAttribute("scalemax", String.valueOf(scaleMaxs[i]));
            }    
            
            element.appendChild(preferenceElement);
        }    

        return element;
    }    
}
