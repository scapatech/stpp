package com.scapatech.controller.testruntimemodel;

public class StateBackup
{
    public int count;
    public int mode;
    public int throughputUnits;
    public int thinkTime;
    public boolean ramp;
    public int autoresonate;
    public int bandwidth;
    public double wait_mult;
    public boolean use_artificial_limit;
    public int artificial_count;
    public int timer_cutoff;
    public int task_seq_picker;

    public boolean [] traceVisible = new boolean[5];
    public int [] averagePeriods = new int[5];
    public double [] scaleMins = new double[4];
    public double [] scaleMaxs = new double[4];
}
