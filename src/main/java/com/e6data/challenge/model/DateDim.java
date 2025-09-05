package com.e6data.challenge.model;

/**
 * Data model for date_dim records
 */
public class DateDim {
    private Integer dDateSk;
    private Integer dYear;
    private String dDayName;
    
    // Default constructor
    public DateDim() {}
    
    // Constructor for parsing from CSV
    public DateDim(String[] csvFields) {
        try {
            this.dDateSk = parseInteger(csvFields[0]);
            this.dYear = parseInteger(csvFields[6]);
            this.dDayName = parseString(csvFields[14]);
        } catch (Exception e) {
            throw new RuntimeException("Error parsing DateDim from CSV: " + e.getMessage(), e);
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
    
    private String parseString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
    
    // Getters and Setters
    public Integer getDDateSk() { return dDateSk; }
    public void setDDateSk(Integer dDateSk) { this.dDateSk = dDateSk; }
    
    public Integer getDYear() { return dYear; }
    public void setDYear(Integer dYear) { this.dYear = dYear; }
    
    public String getDDayName() { return dDayName; }
    public void setDDayName(String dDayName) { this.dDayName = dDayName; }
}