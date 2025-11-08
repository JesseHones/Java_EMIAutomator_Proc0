/*
 * EMIS Scan Automator v. 1.0 for EMISight 4.2.1271
 * Designed, and implimentd by Jesse Hones, October 16, 2012
 * Copyright 2012
 * This code is to be used for educational purposes
 * This code is not authorized for distribution
 * contact the author for authorization if you want to distribute code to third party
 * jessehones@gmail.com
 */


package aprel_emiautomator;


//class for keeping track of the scan variables

/**
 *
 * @author JHones
 */
public class EMIAutomation_ScanStatus {

    public String profileName;

    public boolean manualScanMode;
    
    public int totalScanPointsLayer;
    public int totalLayers;
    public int totalTheta;
    public int totalXpoints;
    public int totalYpoints;
    
    public int scannedPoints;
    
    public int curLayer;    
    public int curXpoint;    
    public int curYpoint;
    public int curTheta;
    
    //wait for user to press nextPoint button
    public boolean waitRobot;
    
    //wait for user to press initMeas button
    public boolean waitMeasure;
    
    //wait for user to press initExt button
    public boolean waitExternal;
    
    //passFail state to send to EMISight
    public boolean passFailState;    
    
    public String userValue;
    public String userFreq;
    public String userUnit;
    
    //stopScan = true if user presses stop button
    public boolean stopScan;
    
    //0 EMISight waiting for next point
    //1 Automator waiting for external
    //2 automator waiting for DUT
    //3 EMISight waiting for Measurment
    public int scanState;
    
    public boolean killChildren;
    
    
    public String[] batchFreq;
    public int curBatchFreq;
    public int totalBatchFreq;
    
    public int dataPreivewDelay;
    
    public boolean emiPointsFromFile;
    
    public EMIAutomation_ScanStatus(){
        waitRobot = true;
        waitMeasure = true;
        waitExternal = true;
        passFailState = true;
        stopScan = false;
        
        killChildren = false;
        
        emiPointsFromFile = false;
        
    
        reset();
        
        resetBatch();
    }
    
    public void resetBatch()
    {
        curBatchFreq = 0;
        totalBatchFreq = 0;
        batchFreq = new String[25];
        
    }
    
    public void reset()
    {
        scanState = 0;
        
        totalLayers = 0;
        totalTheta = 0;
        totalXpoints = 0;
        totalYpoints = 0;
        curLayer = 0;
        curTheta = 0;
        curXpoint = 0;
        curYpoint = 0;
        
        scannedPoints = 0;
        
        waitRobot = true;
        waitMeasure = true;
        waitExternal = true;
        //stopScan = false;
        userValue = "5.55";
        userFreq = "15.125"; //MHz
        userUnit = "%BER";
    }
    
    
}
