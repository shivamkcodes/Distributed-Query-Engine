package com.e6data.challenge.model;

/**
 * Represents a joined record from catalog_sales and date_dim
 */
public class JoinedRecord {
    private CatalogSales catalogSales;
    private DateDim dateDim;
    
    // Constructors
    public JoinedRecord() {}
    
    public JoinedRecord(CatalogSales catalogSales, DateDim dateDim) {
        this.catalogSales = catalogSales;
        this.dateDim = dateDim;
    }
    
    // Full object getters
    public CatalogSales getCatalogSales() {
        return catalogSales;
    }
    
    public void setCatalogSales(CatalogSales catalogSales) {
        this.catalogSales = catalogSales;
    }
    
    public DateDim getDateDim() {
        return dateDim;
    }
    
    public void setDateDim(DateDim dateDim) {
        this.dateDim = dateDim;
    }
    
    // Check if this is a complete join (both sides present)
    public boolean isCompleteJoin() {
        return catalogSales != null && dateDim != null;
    }
}