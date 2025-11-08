package com.tyrebilling.tyre_billing_system_m;

public class Product {
    private String description;
    private String size;
    private Integer HSN_Number;
    private Integer GST;
    private Integer quantity;
    private Integer quantity_To_Sell;
    private Float rate;
    private Float rate_gst;
    private Float amount;
    private Integer product_id;

    public Product(String description, Integer quantityToSell) {
        this.description = description;
        this.quantity_To_Sell = quantityToSell;
    }

    public Product(String description, String size){
        this.description = description;
        this.size = size;
    }


    public Integer getQuantity() {
        return quantity;
    }

    public String getSize(){
        return size;
    }

    public Integer getGST() {
        return GST;
    }

    public Integer getHSN_Number() {
        return HSN_Number;
    }

    public String getDescription() {
        return description;
    }

    public Float getAmount() {
        return amount;
    }

    public Float getRate_gst() {
        return rate_gst;
    }

    public Float getRate() {
        return rate;
    }

    public Integer getQuantity_To_Sell() {
        return quantity_To_Sell;
    }

    public Integer getProduct_id() {
        return product_id;
    }

    @Override
    public String toString(){
        return description;
    }

    public Product(String description, String size, Integer HSN_Number, Integer GST, Integer quantity, Integer product_id){
        this.description = description;
        this.size = size;
        this.HSN_Number = HSN_Number;
        this.GST = GST;
        this.quantity = quantity;
        this.product_id = product_id;
    }

    public Product(String description) {
        this.description = description;
    }

    public Product(String description, String size, Integer HSN_Number, Integer GST) {
        this.description = description;
        this.size = size;
        this.HSN_Number = HSN_Number;
        this.GST = GST;
    }

    public Product(String desc, String size, Integer hsn, Integer gst, Float rate, Float rateGst, Integer quantity1, Float amount) {
        this.description = desc;
        this.size = size;
        this.HSN_Number = hsn;
        this.GST = gst;
        this.rate = rate;
        this.rate_gst = rateGst;
        this.quantity_To_Sell = quantity1;
        this.amount = amount;
    }


    public void setRate(Float newValue) {
        this.rate = newValue;
    }

    public void setQuantity_To_Sell(Integer newValue) {
        this.quantity_To_Sell = newValue;
    }

    public void setRate_GST(Float rateGst) {
        this.rate_gst = rateGst;
    }

    public void setAmount(Float amount) {
        this.amount = amount;
    }
}

