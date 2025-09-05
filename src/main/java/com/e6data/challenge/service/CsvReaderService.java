package com.e6data.challenge.service;

import com.e6data.challenge.model.CatalogSales;
import com.e6data.challenge.model.DateDim;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Service for streaming CSV files without loading entire dataset into memory
 */
public class CsvReaderService {
    
    private static final int BATCH_SIZE = 10000;
    
    /**
     * Stream process a single catalog sales CSV file
     */
    public void streamCatalogSalesFile(String filePath, Consumer<List<CatalogSales>> batchProcessor) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            
            // Skip header line
            String header = reader.readLine();
            if (header == null) {
                return;
            }
            
            List<CatalogSales> batch = new ArrayList<>();
            String line;
            
            while ((line = reader.readLine()) != null) {
                try {
                    if (!line.trim().isEmpty()) {
                        String[] fields = parseCsvLine(line);
                        if (fields.length >= 34) {
                            CatalogSales record = new CatalogSales(fields);
                            batch.add(record);
                        }
                    }
                    
                    if (batch.size() >= BATCH_SIZE) {
                        batchProcessor.accept(new ArrayList<>(batch));
                        batch.clear();
                    }
                    
                } catch (Exception e) {
                    // Skip invalid lines
                }
            }
            
            if (!batch.isEmpty()) {
                batchProcessor.accept(batch);
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + filePath, e);
        }
    }
    
    /**
     * Load date dimension data into memory (small dataset)
     */
    public List<DateDim> loadDateDimension(String filePath) {
        List<DateDim> dateDims = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            
            // Skip header line
            String header = reader.readLine();
            if (header == null) {
                return dateDims;
            }
            
            String line;
            
            while ((line = reader.readLine()) != null) {
                try {
                    if (!line.trim().isEmpty()) {
                        String[] fields = parseCsvLine(line);
                        if (fields.length >= 28) {
                            DateDim record = new DateDim(fields);
                            dateDims.add(record);
                        }
                    }
                } catch (Exception e) {
                    // Skip invalid lines
                }
            }
            
            return dateDims;
            
        } catch (IOException e) {
            throw new RuntimeException("Error reading date dimension file: " + filePath, e);
        }
    }
    
    /**
     * Parse CSV line handling quoted fields and commas within quotes
     */
    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString());
                currentField.setLength(0);
            } else {
                currentField.append(c);
            }
        }
        
        fields.add(currentField.toString());
        
        return fields.toArray(new String[0]);
    }
}