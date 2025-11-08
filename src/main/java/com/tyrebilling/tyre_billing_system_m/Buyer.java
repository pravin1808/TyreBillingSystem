package com.tyrebilling.tyre_billing_system_m;

public class Buyer {
    private String buyerName;
    private Long mobileNumber;
    private String address;
    private String gstin;
    private String stateName;
    private Integer code;
    private Integer buyer_id;

    public Buyer(String buyerName, long mobileNumber, String address, String gstin, String stateName, Integer code, Integer buyer_id) {
        this.buyerName = buyerName;
        this.mobileNumber = mobileNumber;
        this.address = address;
        this.gstin = gstin;
        this.stateName = stateName;
        this.code = code;
        this.buyer_id = buyer_id;
    }

    public Buyer(String buyerName) {
        this.buyerName = buyerName;
    }

    public Buyer(String buyerName, long mobileNumber) {
        this.buyerName = buyerName;
        this.mobileNumber = mobileNumber;
    }

    public Buyer(String buyerName, long mobileNumber, String address, String gstin, String stateName, int code) {
        this.buyerName = buyerName;
        this.mobileNumber = mobileNumber;
        this.address = address;
        this.gstin = gstin;
        this.stateName = stateName;
        this.code = code;
    }


    public String getBuyerName() {
        return buyerName;
    }

    public Long getMobileNumber() {
        return mobileNumber;
    }


    public String getAddress() {
        return address;
    }

    public Integer getCode() {
        return code;
    }

    public String getStateName() {
        return stateName;
    }

    public String getGstin() {
        return gstin;
    }

    public Integer getBuyer_id() {
        return buyer_id;
    }

    @Override
    public String toString() {
        return buyerName;
    }
}
