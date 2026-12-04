package com.cellradar.geolocation;

import com.cellradar.domain.model.CellRecord;

public final class IdentifierValidator {
    private IdentifierValidator() {}
    public static boolean isValid(CellRecord cell){
        if(cell==null || !digits(cell.getMcc(),3,3) || !digits(cell.getMnc(),2,3)
                || !digits(cell.getAreaCode(),1,10) || !digits(cell.getCellId(),1,20)) return false;
        try {
            int mcc=Integer.parseInt(cell.getMcc()); int mnc=Integer.parseInt(cell.getMnc());
            long area=Long.parseLong(cell.getAreaCode()); long cid=Long.parseLong(cell.getCellId());
            return mcc>=0 && mcc<=999 && mnc>=0 && mnc<=999 && area>=0 && cid>=0;
        } catch(NumberFormatException e){ return false; }
    }
    private static boolean digits(String s,int min,int max){
        if(s==null||s.length()<min||s.length()>max) return false;
        for(int i=0;i<s.length();i++) if(!Character.isDigit(s.charAt(i))) return false;
        return true;
    }
}
