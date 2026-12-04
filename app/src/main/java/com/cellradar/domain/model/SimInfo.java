package com.cellradar.domain.model;

public final class SimInfo {
    private final int subscriptionId, slotIndex;
    private final String carrierName, countryIso, operatorNumeric;
    public SimInfo(int subscriptionId, int slotIndex, String carrierName, String countryIso, String operatorNumeric){
        this.subscriptionId=subscriptionId; this.slotIndex=slotIndex; this.carrierName=carrierName;
        this.countryIso=countryIso; this.operatorNumeric=operatorNumeric;
    }
    public int getSubscriptionId(){ return subscriptionId; }
    public int getSlotIndex(){ return slotIndex; }
    public String getCarrierName(){ return carrierName; }
    public String getCountryIso(){ return countryIso; }
    public String getOperatorNumeric(){ return operatorNumeric; }
}
