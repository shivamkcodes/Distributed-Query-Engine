package com.e6data.challenge.model;

import java.math.BigDecimal;

/**
 * Data model for catalog_sales records
 */
public class CatalogSales {
    private Integer csSoldDateSk;
    private Integer csItemSk;
    private Integer csOrderNumber;
    private Integer csQuantity;
    private BigDecimal csWholesaleCost;
    private BigDecimal csListPrice;
    private BigDecimal csSalesPrice;
    private BigDecimal csExtSalesPrice;
    private BigDecimal csNetProfit;
    
    // Default constructor
    public CatalogSales() {}
    
    // Constructor for parsing from CSV
    public CatalogSales(String[] csvFields) {
        try {
            this.csSoldDateSk = parseInteger(csvFields[0]);
            this.csItemSk = parseInteger(csvFields[15]);
            this.csOrderNumber = parseInteger(csvFields[17]);
            this.csQuantity = parseInteger(csvFields[18]);
            this.csWholesaleCost = parseBigDecimal(csvFields[19]);
            this.csListPrice = parseBigDecimal(csvFields[20]);
            this.csSalesPrice = parseBigDecimal(csvFields[21]);
            this.csExtSalesPrice = parseBigDecimal(csvFields[23]);
            this.csNetProfit = parseBigDecimal(csvFields[33]);
        } catch (Exception e) {
            throw new RuntimeException("Error parsing CatalogSales from CSV: " + e.getMessage(), e);
        }
    }
    
    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    // Getters and Setters
    public Integer getCsSoldDateSk() { return csSoldDateSk; }
    public void setCsSoldDateSk(Integer csSoldDateSk) { this.csSoldDateSk = csSoldDateSk; }
    
    public Integer getCsItemSk() { return csItemSk; }
    public void setCsItemSk(Integer csItemSk) { this.csItemSk = csItemSk; }
    
    public Integer getCsOrderNumber() { return csOrderNumber; }
    public void setCsOrderNumber(Integer csOrderNumber) { this.csOrderNumber = csOrderNumber; }
    
    public Integer getCsQuantity() { return csQuantity; }
    public void setCsQuantity(Integer csQuantity) { this.csQuantity = csQuantity; }
    
    public BigDecimal getCsWholesaleCost() { return csWholesaleCost; }
    public void setCsWholesaleCost(BigDecimal csWholesaleCost) { this.csWholesaleCost = csWholesaleCost; }
    
    public BigDecimal getCsListPrice() { return csListPrice; }
    public void setCsListPrice(BigDecimal csListPrice) { this.csListPrice = csListPrice; }
    
    public BigDecimal getCsSalesPrice() { return csSalesPrice; }
    public void setCsSalesPrice(BigDecimal csSalesPrice) { this.csSalesPrice = csSalesPrice; }
    
    public BigDecimal getCsExtSalesPrice() { return csExtSalesPrice; }
    public void setCsExtSalesPrice(BigDecimal csExtSalesPrice) { this.csExtSalesPrice = csExtSalesPrice; }
    
    public BigDecimal getCsNetProfit() { return csNetProfit; }
    public void setCsNetProfit(BigDecimal csNetProfit) { this.csNetProfit = csNetProfit; }
}