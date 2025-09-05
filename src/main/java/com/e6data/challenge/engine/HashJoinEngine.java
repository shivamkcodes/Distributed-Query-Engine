package com.e6data.challenge.engine;

import com.e6data.challenge.model.CatalogSales;
import com.e6data.challenge.model.DateDim;
import com.e6data.challenge.model.JoinedRecord;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Custom Hash Join implementation for joining catalog_sales with date_dim
 */
public class HashJoinEngine {
    
    // Hash table for date dimension (smaller table)
    private Map<Integer, DateDim> dateHashTable;
    
    /**
     * Build hash table from date dimension data
     */
    public void buildHashTable(List<DateDim> dateDimRecords) {
        System.out.println("Building hash table for " + dateDimRecords.size() + " date dimension records");
        
        dateHashTable = new ConcurrentHashMap<>();
        
        for (DateDim dateDim : dateDimRecords) {
            if (dateDim.getDDateSk() != null) {
                dateHashTable.put(dateDim.getDDateSk(), dateDim);
            }
        }
        
        System.out.println("Hash table built with " + dateHashTable.size() + " entries");
    }
    
    /**
     * Perform hash join between catalog sales batch and date dimension
     */
    public List<JoinedRecord> performHashJoin(List<CatalogSales> catalogSalesBatch) {
        if (dateHashTable == null) {
            throw new IllegalStateException("Hash table not built. Call buildHashTable() first.");
        }
        
        List<JoinedRecord> joinedRecords = new ArrayList<>();
        
        for (CatalogSales catalogSale : catalogSalesBatch) {
            Integer soldDateSk = catalogSale.getCsSoldDateSk();
            
            if (soldDateSk != null) {
                DateDim matchingDate = dateHashTable.get(soldDateSk);
                
                if (matchingDate != null) {
                    JoinedRecord joinedRecord = new JoinedRecord(catalogSale, matchingDate);
                    joinedRecords.add(joinedRecord);
                }
            }
        }
        
        return joinedRecords;
    }
    
    /**
     * Clear hash table to free memory
     */
    public void clearHashTable() {
        if (dateHashTable != null) {
            dateHashTable.clear();
            dateHashTable = null;
        }
    }
}