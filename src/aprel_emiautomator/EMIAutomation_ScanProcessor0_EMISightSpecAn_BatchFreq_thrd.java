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
import java.io.*;


/**
 *
 * @author jhones
 */
public class EMIAutomation_ScanProcessor0_EMISightSpecAn_BatchFreq_thrd extends Thread{
    EMIAutomation_ScanProcessor theProcessor;
    EMIAutomation_EMISight_driver theEMISightDriver;
    EMIAutomator_eventLog theEventLog;
    EMIAutomation_ScanStatus theScanStatus;
    
    External_TCPIP_InstrumentDriver myExternalDriver;
        
    public EMIAutomation_ScanProcessor0_EMISightSpecAn_BatchFreq_thrd(String thrdName)
    {
        super(thrdName);               
    }
    
    public void init(EMIAutomation_ScanProcessor theProcessor, EMIAutomator_eventLog theEventLog){
        this.theProcessor = theProcessor;
        this.theEMISightDriver = theProcessor.theEMISightDriver;
        this.theEventLog = theEventLog;
        this.theScanStatus = theProcessor.theScanStatus;
        myExternalDriver = theProcessor.myExternalInstrument;
        theProcessor.theScanStatus.stopScan = false;
    }
    
    // this thread will manage moving through the area scan process based on the status thread
    // the code in here will run in a thread    
    /**
     * start the communication thread that will do send and query
     * thread will monitor the send queue            
     * 
     */
    @Override
    public void run()
    {
        String status;
        int numSPLayers;
        int numXpts;
        int numYpts;
        int numTheta;        
        int i,j,k,l;
        
        boolean blnResult;
        
        try{
        
            // we will assume that the connection has been made in ScanProcessor.init()
            // init communication with emisight
            status = theEMISightDriver.idn();

            theEventLog.UpdateStatus("EMISightSpecAn_thrd(): EMISight init = " + status);

            if(status.length() > 1){
                
                theEventLog.UpdateStatus("EMISightSpecAn_BatchFreq_thrd(): resetting EMISight scan.");
                
                theProcessor.stopResetEMIS_Scan();        
                theProcessor.resetAutomator_scan();
                
                theEventLog.UpdateStatus("SpecAn_thrd: loadLast");
                // load profile
                //if profileName == loadLast
                if(theScanStatus.profileName.toUpperCase().startsWith("LASTPROFILE") )
                {
                    //load the last profile if the user does not want to use the xyz points from a previous scan
                    if(!theScanStatus.emiPointsFromFile){
                        theEMISightDriver.loadLast();
                    }
                }else{
                    //load the last profile if the user does not want to use the xyz points from a previous scan
                    if(!theScanStatus.emiPointsFromFile){
                        //load profile name
                        theEMISightDriver.loadProfile(theScanStatus.profileName);
                    }
                }
                
                // set the scan mode (enable and disable spectrum control)
                theEventLog.UpdateStatus("SpecAn_thrd: SetScanType");
                blnResult = theEMISightDriver.setScanType(0);
                
                if(blnResult){
                   
                    
                    //loop for each batch name in the batch frequency list                    
                    for(int b=0; b < theScanStatus.totalBatchFreq; b++)
                    {
                        //get numSPLayers
                        numSPLayers = theEMISightDriver.getNumSP();
                        
                        //send command to load the batch frequency to EMISight                        
                        blnResult = theEMISightDriver.loadSASettings(theScanStatus.batchFreq[b]);
                        
                        //if it spectrum analyzer name is not loaded do not perform scan
                        if(blnResult){
                            theScanStatus.curBatchFreq = b+1;
                            theEventLog.UpdateStatus("EMISightSpecAn_BatchFreq_thrd(): Spectrum Analyzer Settings loaded : " + theScanStatus.batchFreq[b]);
                            
                            theEMISightDriver.startScan();

                            Thread.sleep(2000);

                            for(i=1; i < numSPLayers;i++)
                            {
                                numTheta = theEMISightDriver.getNumTheta(i);
                                numXpts = theEMISightDriver.getNumXpts(i);
                                numYpts = theEMISightDriver.getNumYpts(i);

                                //update the scanStatus object for the status labels
                                //we subtract 1 because we start counting at 0
                                theScanStatus.totalLayers = numSPLayers - 1;
                                theScanStatus.totalTheta = numTheta;
                                theScanStatus.totalXpoints = numXpts;
                                theScanStatus.totalYpoints = numYpts;                      
                                theScanStatus.totalScanPointsLayer = numTheta*numXpts*numYpts;

                                for(j=0;j<numTheta;j++){

                                    for(k=0;k < numXpts;k++){


                                        for(l=0; l<numYpts; l++){


                                             //**********************************
                                            //if in manualMode wait for move next button to be pressed in GUI
                                            //**********************************
                                            waitManualRobot();

                                             //tell EMISight to move the robot to the next Point
                                            while(!theEMISightDriver.nextPoint() && !theScanStatus.stopScan){
                                                Thread.sleep(25);
                                            };
                                                                                       
                                            
                                            //wait until emisight move robot to the first point
                                            do{

                                                Thread.sleep(25);  //avoid busy loop to reduce system resource crash
                                            }while(!theEMISightDriver.isRobotReady() && !theScanStatus.stopScan);

                                            //**********************************
                                            //if in manualMode wait for initExternal button to be pressed in GUI
                                            //**********************************
                                            waitExternalInst();


                                            //************************
                                            //NOTE to USER
                                            //************************

                                            //poll or initiate external instrument
                                            //you must write code to do so...
                                            //example:

                                             // myExternalDriver.initMeas();

                                            //  -> send init command -> should be sent in similar way to EMISightDriver class on separate thread
                                            //   -> result will be save in the scanStatus flag
                                            //wait for the flag in theScanStatus to clear indicating that initCommand has finished

                                            //do{
                                            //  Thread.sleep(25); //avoid busy wait to reduce system resource crash
                                            //}while(!myExternalDriver.isReady());


                                            //************************
                                            //END NOTE to USER
                                            //************************


                                            //**********************************
                                            //if in manualMode wait for init Measure button to be pressed in GUI
                                            //**********************************
                                           waitManualMeasure();


                                            //init the emisight spectrum analyzer                                           
                                            while(!theEMISightDriver.initMeas() && !theScanStatus.stopScan){
                                                Thread.sleep(25);
                                            };


                                            //wait until EMISight spectrum analyzer has finished aquisition
                                            do{

                                                Thread.sleep(25); //avoid busy loop to reduce system resource crash
                                            }while(!theEMISightDriver.isMeasReady() && !theScanStatus.stopScan);

                                            

                                            //update the scanStatus object 
                                            theScanStatus.curLayer = i;
                                            theScanStatus.curTheta = j + 1;
                                            theScanStatus.curXpoint = k + 1;
                                            theScanStatus.curYpoint = l + 1;

                                            theScanStatus.scannedPoints ++;
                                            
                                            if(theScanStatus.stopScan)
                                            {
                                                break;
                                            }
                                        }//next l -> x pts

                                        if(theScanStatus.stopScan){
                                            break;
                                        }

                                    }//next k -> y pts

                                    if(theScanStatus.stopScan){
                                        break;
                                    }

                                }//next j -> theta

                                if(theScanStatus.stopScan){
                                    break;
                                }

                            }//next i -> SPLayers
                        
                        }//end loadBatchName
                        else
                        {
                            //tell user the name was not loaded
                            theEventLog.UpdateStatus("ScanProc_SpecAn_BatchFreq_thrd(): load SASettings failed -> name not found.");
                        }

                        if(theScanStatus.stopScan){
                            break;
                        }
                        
                        theEventLog.UpdateStatus("EMISightSpecAn_BatchFreq_thrd(): Batch SASettings Scan Finished.");
                        if(b < theScanStatus.totalBatchFreq - 1){
                                                        
                            //wait for dataReview form to load before reset
                            Thread.sleep(theScanStatus.dataPreivewDelay);
                            
                            theEventLog.UpdateStatus("EMISightSpecAn_BatchFreq_thrd(): resetting EMISight scan.");
                            theProcessor.stopResetEMIS_Scan();
                            theProcessor.resetAutomator_scan();
                            
                            Thread.sleep(theScanStatus.dataPreivewDelay);
                        }
                    }//next batch frequency
                    
                }//end setScanType pass/fail test
                else{
                    theEventLog.UpdateStatus("ScanProc_SpecAn_BatchFreq_thrd(): setScanType failed.");
                }
            }else{
                theEventLog.UpdateStatus("EMISightSpecAn_BatchFreq_thrd(): EMISight init failed, ending thread");
            }
            
            
            theEventLog.UpdateStatus("EMISightSpecAn_BatchFreq_thrd(): Total Scan Finished.");
            theScanStatus.reset();
            theScanStatus.resetBatch();
            
            
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISightSpecAn_BatchFreq_thrd() Exception: " + eX.toString());
            
        }
    }
    
    
    
    private void waitManualRobot(){
        try{
            theScanStatus.scanState = 0;
            if(theScanStatus.manualScanMode){
                //wait for button
                do{

                    Thread.sleep(25);  //avoid busy loop to reduce system resource crash
                }while(theScanStatus.waitRobot && !theScanStatus.stopScan);
                theScanStatus.waitRobot = true;
            }
            
            
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISighSpecAn_BatchFreq_thrd.waiManualRobot() Exception: " + eX.toString());
        }
    
    }
    
    private void waitExternalInst(){
        try{
            theScanStatus.scanState = 1;
            if(theScanStatus.manualScanMode){
                //wait for button
                do{

                    Thread.sleep(25);  //avoid busy loop to reduce system resource crash
                }while(theScanStatus.waitExternal && !theScanStatus.stopScan);
                theScanStatus.waitExternal = true;
            }
            
            else
            {
                Thread.sleep(250);
            }
            
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISighSpecAn_BatchFreq_thrd.waitExternalInst() Exception: " + eX.toString());
        }
    }
        
    
    private void waitManualMeasure(){
        try{
            theScanStatus.scanState = 3;
            if(theScanStatus.manualScanMode){
                //wait for button
                do{

                    Thread.sleep(25);  //avoid busy loop to reduce system resource crash
                }while(theScanStatus.waitMeasure && !theScanStatus.stopScan);
                theScanStatus.waitMeasure = true;
            }
            
            
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISighSpecAn_BatchFreq_thrd.waiManualMeasure() Exception: " + eX.toString());
        }    
    }
}
