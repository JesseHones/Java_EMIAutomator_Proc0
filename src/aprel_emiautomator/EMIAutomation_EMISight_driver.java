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

import java.lang.*;
/**
 *
 * @author JHones
 */
public class EMIAutomation_EMISight_driver {
    EMIAutomation_TCPComm theComm;
     EMIAutomator_eventLog theEventLog;
     
     public int timeOutMax;
    
    public EMIAutomation_EMISight_driver(EMIAutomator_eventLog theEventLog){
        //this is a communication stream assumed to be opened        
        this.theEventLog = theEventLog;
        
        timeOutMax = 100;
    }     
    
    
    
    //setup the thread and connect to the port
    public void init(String ipAddress, int port)
    {
        try{
          theComm = new EMIAutomation_TCPComm("EMIAutomationClient_thrd");
        
          //pass arguments to the object
          theComm.initComm(ipAddress, port, theEventLog);
          //start the thread which will then connect to the server
          //and send/query based on the message queue    
          theComm.start();
         
          Thread.sleep(100);
          
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMIAutomation_Driver.init() Exception: " + eX.toString());
        }
        
        
    }
    
     public void close()
    {
        theComm.killChildren = true;
    }
    
    //push a command onto the driver messagequeue
    public String idn()
    {
        try
        {
            return  theComm.query("*IDN?", timeOutMax);
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.init() Exception: " + eX.toString());
        }
        
        return "";
    }
    
    
    
    //setType
    public boolean setScanType(int type)
    {
        String strResult;
        int result;
        
        try{
            //timeout should be a long time as it may take up to 3 minutes for analyzer to init
            //setType will return 1 = pass, 0 = fail
            //timeOut = 100 = 1 second
            strResult = theComm.query("EMIProc:setType " + String.valueOf(type), 1000).trim();
            
            if(strResult.length() >= 1){
                result = Integer.parseInt(strResult);
                
                if(result == 1){
                    return true;
                }else{
                    return false;
                }
                
            }else{
                //query result is not 0 or 1 or has extra characters
                theEventLog.UpdateStatus("EMISight_Driver.setScanType() unexpected result: " + strResult);
                return false;
            }
        
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.setScanType() Exception: " + eX.toString());
        }
        return false;
    }
    
    //load last
     public void loadLast()
    {
        String response;
        try{
           
           response = theComm.query("EMIProf:LoadLast", 3000);
           theEventLog.UpdateStatus("EMISight_driver.loadLast() response: " + response);
                
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.loadLast() Exception: " + eX.toString());
        }
    }
    
     public void loadProfile(String profileName){
         String response;
        try{
           
            response = theComm.query("EMIProf:Load " + profileName, 3000);
            
            theEventLog.UpdateStatus("EMISight_driver.loadProfile() response: " + response);
            
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.loadProfile() Exception: " + eX.toString());
        } 
         
     }
     
     public boolean loadSASettings(String saSettingsName){
         String strResult;
         int result;
        try{           
            strResult = theComm.query("EMIProf:LoadSASettings " + saSettingsName, 3000);
            
            if(strResult.length() == 1){
                result = Integer.parseInt(strResult.trim());
                
                if(result == 1){
                    return true;
                }else{
                    return false;
                }
                
            }else{
                //query result is not 0 or 1 or has extra characters
                theEventLog.UpdateStatus("EMISight_Driver.robotReady() unexpected result: " + strResult);
                return false;
            }
                        
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.loadSASettings() Exception: " + eX.toString());
        } 
        
        return false;
         
     }
     
     //getNumSP
     public int getNumSP()
    {
        String strResult;
        int result;
        
        try{
            //timeout should be a long time as it may take up to 3 minutes for analyzer to init
            strResult = theComm.query("EMIProf:GetNumSPL", 100).trim();
            
            if(strResult.length() >= 1){
                
                result = Integer.parseInt(strResult);
                
                return result;
            }else{
                
                //query result is not 0 or 1 or has extra characters
                theEventLog.UpdateStatus("EMISight_Driver.getNumSP() unexpected result: " + strResult);
                return 0;
            }
        
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.getNumSP() Exception: " + eX.toString());
        }
        
        return 0;
    }
    
     
     //getNumXpts
    public int getNumXpts(int spLayer)
    {
        String strResult;
        int result;
        
        try{
            strResult = theComm.query("EMIProf:GetNumXpts " + String.valueOf(spLayer), 1000).trim();
            
            result = Integer.parseInt(strResult.trim());
            
            return result;
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.getNumXpts() Exception: " + eX.toString());
        }
        
        return 0;
    }
    
    
    //getNumYpts
    public int getNumYpts(int spLayer)
    {
        String strResult;
        int result;
        
        try{
            
            strResult = theComm.query("EMIProf:GetNumYpts "  + String.valueOf(spLayer), 1000).trim();
            
            result = Integer.parseInt(strResult.trim());
            
            return result;
        
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.getNumYpts() Exception: " + eX.toString());
        }
        return 0;
    }
     
    
    
     //getNumTheta
    public int getNumTheta(int spLayer)
    {
        String strResult;
        int result;
        
        try{
            //timeout should be a long time as it may take up to 3 minutes for analyzer to init
            strResult = theComm.query("EMIProf:GetNumTheta "  + String.valueOf(spLayer), 1000).trim();
            
            result = Integer.parseInt(strResult.trim());
            
            return result;
        
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.getNumTheta() Exception: " + eX.toString());
        }
        return 0;
    }
    
    
    
    //procstart
    public void startScan(){
        String response;
       try{
           
           response = theComm.query("EMIProc:start", 3000);
           theEventLog.UpdateStatus("EMISight_driver.startScan() response: " + response);
       }catch(Exception eX){
           theEventLog.UpdateStatus("EMISight_driver.startScan() Exception: " + eX.toString());
       }
    }
    
    //stop scan
    public void stopScan(){
       String response;
       try{
          response = theComm.query("EMIProc:stop", 3000);
          theEventLog.UpdateStatus("EMISight_driver.stopScan() response: " + response);
          
       }catch(Exception eX){
           theEventLog.UpdateStatus("EMISight_driver.stopScan() Exception: " + eX.toString());
       }
    }
    
    //resetScan
    public void resetScan(){
        String response;
       try{
           
            response = theComm.query("EMIProc:reset", 3000);
            theEventLog.UpdateStatus("EMISight_driver.resetScan() response: " + response);
       }catch(Exception eX){
           theEventLog.UpdateStatus("EMISight_driver.resetScan() Exception: " + eX.toString());
       }
    }
    
    
    
    public boolean nextPoint(){
   
         String strResult;
        int result;
        try
        {
            strResult = theComm.query("EMIProc:nextPoint", 3000);
            
            if(strResult.length() == 1){
                result = Integer.parseInt(strResult.trim());
                
                if(result == 1){
                    return true;
                }else{
                    return false;
                }
                
            }else{
                //query result is not 0 or 1 or has extra characters
                theEventLog.UpdateStatus("EMISight_Driver.robotReady() unexpected result: " + strResult);
                return false;
            }
        
            
       }catch(Exception eX)
       {
           theEventLog.UpdateStatus("EMISight_driver.nextPoint() Exception: " + eX.toString());
       }
        
        return false;
    }


    
    //isRobotReady
    public boolean isRobotReady()
    {

        String strResult;
        int result;
        
        try{
            //timeout should be a long time as it may take up to 3 minutes for analyzer to init
            strResult = theComm.query("EMISYSTEM:STAT:ROBRDY", 1000).trim();
            
            if(strResult.length() == 1){
                result = Integer.parseInt(strResult.trim());
                
                if(result == 1){
                    return true;
                }else{
                    return false;
                }
                
            }else{
                //query result is not 0 or 1 or has extra characters
                theEventLog.UpdateStatus("EMISight_Driver.robotReady() unexpected result: " + strResult);
                return false;
            }
        
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.robotReady() Exception: " + eX.toString());
        }
        return false;
    }
    
    

     //isMeasReady
    public boolean isMeasReady()
    {
        String strResult;
        int result;
        
        try{
            //timeout should be a long time as it may take up to 3 minutes for analyzer to init
            strResult = theComm.query("EMISYSTEM:STAT:MEASRDY", 3000).trim();
            
            if(strResult.length() == 1){
                result = Integer.parseInt(strResult.trim());
                
                if(result == 1){
                    return true;
                }else{
                    return false;
                }
                
            }else{
                //query result is not 0 or 1 or has extra characters
                theEventLog.UpdateStatus("EMISight_Driver.isMeasReady() unexpected result: " + strResult);
                return false;
            }
        
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.isMeasReady() Exception: " + eX.toString());
        }
        return false;
    }
    
    
    //initMeas
    public boolean initMeas()
    {
        String strResult;
        int result;
        try{
        
            strResult = theComm.query("EMIMeas:initMeas", 3000);
            
            if(strResult.length() == 1){
                result = Integer.parseInt(strResult.trim());
                
                if(result == 1){
                    return true;
                }else{
                    return false;
                }
                
            }else{
                //query result is not 0 or 1 or has extra characters
                theEventLog.UpdateStatus("EMISight_Driver.isMeasReady() unexpected result: " + strResult);
                return false;
            }
        
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.initMeas() Exception: " + eX.toString());
        }
        
        return false;
       
    }
    
    //EMIMeas:setPassFail
    //query for synchronization issues
    //easier for user, does not have to put arbitrary delays everywhere
    public void setPassFail(boolean passFail)
    {
        String result;
        try{
        
            if(passFail){
               result = theComm.query("EMIMeas:setPassFail 1", 3000);
            }else
            {
               result = theComm.query("EMIMeas:setPassFail 0", 3000);
            }
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.setPassFail() Exception: " + eX.toString());
        }
       
    }
    

    //EMIMeas:setPassFail
    //query for synchronization issues
    //easier for user, does not have to put arbitrary delays everywhere
    public void setUserValue(String userValue)
    {
        String result;
        try{     
          
          result = theComm.query("EMIMeas:setUserVal " + userValue, 3000);
          
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.setUserValue() Exception: " + eX.toString());
        }      
    }  
    
    //EMIMeas:setUserUnits
    //query for synchronization issues
    //EMIMeas:setUserUnit str
    //easier for user, does not have to put arbitrary delays everywhere
    public void setUserUnit(String userUnit)
    {
        String result;
        try{     
          
          result = theComm.query("EMIMeas:setUserUnit " + userUnit, 3000);
          
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.setUserUnits() Exception: " + eX.toString());
        }      
    }  
    
    //EMIMeas:setUserFreq
    //query for synchronization issues
    //easier for user, does not have to put arbitrary delays everywhere
    public void setUserFreq(String userFreq)
    {
        String result;
        try{     
          //EMIMeas:setUserFreq #
          result = theComm.query("EMIMeas:setUserFreq " + userFreq, 3000);
          
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISight_driver.setUserFreq() Exception: " + eX.toString());
        }      
    }  
    
    
    /*
     * 
     * 
     * "*IDN?" + System.Environment.NewLine +
    "EMISystem:STAT:MeasRdy" + System.Environment.NewLine +
    "EMISystem:STAT:SpecAnEnabled" + System.Environment.NewLine +
    "EMISystem:STAT:RobReady" + System.Environment.NewLine +
    "EMISystem:STAT:getCurSPPoint" + System.Environment.NewLine +
    "EMISystem:STAT:getEMIPoint" + System.Environment.NewLine +
    "EMISystem:SHUTDOWN" + System.Environment.NewLine +
    "EMIRobot:move:EMIPoint X#,Y#,Z#[,Xr#,Yr#,Zr#]" + System.Environment.NewLine +
    "EMIRobot:MOVE:JogX #" + System.Environment.NewLine +
    "EMIRobot:MOVE:JogY #" + System.Environment.NewLine +
    "EMIRobot:MOVE:JogZ" + System.Environment.NewLine +
    "EMIRobot:MOVE:Jogtheta" + System.Environment.NewLine +
    "EMIRobot:MOVE:Safe" + System.Environment.NewLine +
    "EMIRobot:MOVE:SPPoint Layer#,Theta#,X#,Y#[,Z0# ]" + System.Environment.NewLine +
    "EMIRobot:MOVE:Ref" + System.Environment.NewLine + 
    "EMIProf:LoadLast" + System.Environment.NewLine + 
    "EMIProf:LoadProfile PROFILENAME" + System.Environment.NewLine +
    "EMIProf:LoadSASettings SASettingsName" + System.Environment.NewLine + 
    "EMIProf:GetNumSPLayer" + System.Environment.NewLine + 
    "EMIProf:GetNumXpts layer#" + System.Environment.NewLine + 
    "EMIProf:GetNumYpts layer#" + System.Environment.NewLine + 
    "EMIProf:GetNumTheta layer#" + System.Environment.NewLine +
    "EMIProc:setType #" + System.Environment.NewLine + 
    "EMIProc:start" + System.Environment.NewLine +  
    "EMIProc:nextpoint" + System.Environment.NewLine + 
    "EMIProc:end" + System.Environment.NewLine + 
    "EMIProc:reset" + System.Environment.NewLine +  
    "EMIMeas:RelSpecAn" + System.Environment.NewLine + 
    "EMIMeas:activateSpecAn" + System.Environment.NewLine + 
    "EMIMeas:initMeas" + System.Environment.NewLine + 
    "EMIMeas:setPassFail" + System.Environment.NewLine +
     * 
     */
    
    
}
