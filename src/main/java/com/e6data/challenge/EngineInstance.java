package com.e6data.challenge;

import com.e6data.challenge.engine.AggregationEngine;
import com.e6data.challenge.engine.HashJoinEngine;
import com.e6data.challenge.model.CatalogSales;
import com.e6data.challenge.model.DateDim;
import com.e6data.challenge.model.JoinedRecord;
import com.e6data.challenge.service.CsvReaderService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Engine Instance for E6Data Coding Challenge
 * Each instance runs as a separate JVM process and handles tasks from the driver
 */
@SpringBootApplication
@RestController
public class EngineInstance {
    
    private final CsvReaderService csvReaderService;
    private final HashJoinEngine hashJoinEngine;
    private final AggregationEngine aggregationEngine;
    private final int engineId;
    
    public EngineInstance() {
        this.csvReaderService = new CsvReaderService();
        this.hashJoinEngine = new HashJoinEngine();
        this.aggregationEngine = new AggregationEngine();
        this.engineId = getEngineIdFromPort();
    }
    
    public static void main(String[] args) {
        // Set server port based on engine instance number
        int engineId = args.length > 0 ? Integer.parseInt(args[0]) : 1;
        int port = 8080 + engineId; // 8081, 8082, 8083
        
        System.setProperty("server.port", String.valueOf(port));
        System.setProperty("engine.id", String.valueOf(engineId));
        
        System.out.println("Starting Engine Instance " + engineId + " on port " + port);
        SpringApplication.run(EngineInstance.class, args);
    }
    
    private int getEngineIdFromPort() {
        String port = System.getProperty("server.port", "8081");
        return Integer.parseInt(port) - 8080;
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Engine " + engineId + " is running");
    }
    
    /**
     * Task 1: Count rows after INNER JOIN
     * POST /join-count
     * Body: {"catalogSalesPath": "path", "dateDimPath": "path"}  
     */
    @PostMapping("/join-count")
    public ResponseEntity<Long> countJoinedRows(@RequestBody TaskRequest request) {
        try {
            System.out.println("Engine " + engineId + ": Processing JOIN count for " + request.catalogSalesPath);
            
            // Load date dimension and build hash table
            List<DateDim> dateDims = csvReaderService.loadDateDimension(request.dateDimPath);
            hashJoinEngine.buildHashTable(dateDims);
            
            // Count joined rows by streaming through catalog sales
            long joinedCount = 0;
            
            // Remove this block - use the totalCount approach below
            
            // For simplicity in this implementation, we'll count in a different way
            final long[] totalCount = {0};
            csvReaderService.streamCatalogSalesFile(request.catalogSalesPath, catalogSalesBatch -> {
                List<JoinedRecord> joinedRecords = hashJoinEngine.performHashJoin(catalogSalesBatch);
                totalCount[0] += joinedRecords.size();
            });
            
            System.out.println("Engine " + engineId + ": Found " + totalCount[0] + " joined rows");
            return ResponseEntity.ok(totalCount[0]);
            
        } catch (Exception e) {
            System.err.println("Engine " + engineId + " error in JOIN count: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Task 2: Aggregation on catalog_sales only (before JOIN)
     * POST /aggregate
     */
    @PostMapping("/aggregate")
    public ResponseEntity<AggregationResult> aggregateCatalogSales(@RequestBody TaskRequest request) {
        try {
            System.out.println("Engine " + engineId + ": Processing aggregation for " + request.catalogSalesPath);
            
            AggregationResult result = new AggregationResult();
            
            csvReaderService.streamCatalogSalesFile(request.catalogSalesPath, catalogSalesBatch -> {
                for (CatalogSales sale : catalogSalesBatch) {
                    // Extract the 5 required columns
                    Integer quantity = sale.getCsQuantity();
                    BigDecimal wholesaleCost = sale.getCsWholesaleCost();
                    BigDecimal listPrice = sale.getCsListPrice();
                    BigDecimal salesPrice = sale.getCsSalesPrice();
                    BigDecimal netProfit = sale.getCsNetProfit();
                    
                    // Skip records with null values
                    if (quantity != null && wholesaleCost != null && listPrice != null && 
                        salesPrice != null && netProfit != null) {
                        
                        result.addRecord(
                            quantity.doubleValue(),
                            wholesaleCost.doubleValue(),
                            listPrice.doubleValue(), 
                            salesPrice.doubleValue(),
                            netProfit.doubleValue()
                        );
                    }
                }
            });
            
            System.out.println("Engine " + engineId + ": Aggregation completed, " + result.count + " records processed");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            System.err.println("Engine " + engineId + " error in aggregation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Task 3: Aggregation after INNER JOIN
     * POST /aggregate-after-join
     */
    @PostMapping("/aggregate-after-join")  
    public ResponseEntity<AggregationResult> aggregateAfterJoin(@RequestBody TaskRequest request) {
        try {
            System.out.println("Engine " + engineId + ": Processing aggregation after JOIN for " + request.catalogSalesPath);
            
            // Load date dimension and build hash table
            List<DateDim> dateDims = csvReaderService.loadDateDimension(request.dateDimPath);
            hashJoinEngine.buildHashTable(dateDims);
            
            AggregationResult result = new AggregationResult();
            
            csvReaderService.streamCatalogSalesFile(request.catalogSalesPath, catalogSalesBatch -> {
                // Perform JOIN first
                List<JoinedRecord> joinedRecords = hashJoinEngine.performHashJoin(catalogSalesBatch);
                
                // Then aggregate the joined results
                for (JoinedRecord joined : joinedRecords) {
                    if (joined.isCompleteJoin()) { // Only process complete joins
                        CatalogSales sale = joined.getCatalogSales();
                        
                        Integer quantity = sale.getCsQuantity();
                        BigDecimal wholesaleCost = sale.getCsWholesaleCost();
                        BigDecimal listPrice = sale.getCsListPrice();
                        BigDecimal salesPrice = sale.getCsSalesPrice();
                        BigDecimal netProfit = sale.getCsNetProfit();
                        
                        if (quantity != null && wholesaleCost != null && listPrice != null &&
                            salesPrice != null && netProfit != null) {
                            
                            result.addRecord(
                                quantity.doubleValue(),
                                wholesaleCost.doubleValue(),
                                listPrice.doubleValue(),
                                salesPrice.doubleValue(),
                                netProfit.doubleValue()
                            );
                        }
                    }
                }
            });
            
            System.out.println("Engine " + engineId + ": JOIN + Aggregation completed, " + result.count + " records processed");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            System.err.println("Engine " + engineId + " error in JOIN + aggregation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Request DTO for tasks
     */
    public static class TaskRequest {
        public String catalogSalesPath;
        public String dateDimPath;
        
        public TaskRequest() {}
        
        public TaskRequest(String catalogSalesPath, String dateDimPath) {
            this.catalogSalesPath = catalogSalesPath;
            this.dateDimPath = dateDimPath;
        }
    }
    
    /**
     * Aggregation result for the 5 required columns
     */
    public static class AggregationResult {
        // cs_quantity, cs_wholesale_cost, cs_list_price, cs_sales_price, cs_net_profit
        public double[] mins = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        public double[] maxs = {Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE};
        public double[] sums = {0, 0, 0, 0, 0};
        public long count = 0;
        
        public void addRecord(double quantity, double wholesaleCost, double listPrice, double salesPrice, double netProfit) {
            double[] values = {quantity, wholesaleCost, listPrice, salesPrice, netProfit};
            
            for (int i = 0; i < 5; i++) {
                if (count == 0 || values[i] < mins[i]) mins[i] = values[i];
                if (count == 0 || values[i] > maxs[i]) maxs[i] = values[i];
                sums[i] += values[i];
            }
            count++;
        }
        
        public void merge(AggregationResult other) {
            if (other.count == 0) return;
            
            for (int i = 0; i < 5; i++) {
                if (this.count == 0 || other.mins[i] < this.mins[i]) this.mins[i] = other.mins[i];
                if (this.count == 0 || other.maxs[i] > this.maxs[i]) this.maxs[i] = other.maxs[i];
                this.sums[i] += other.sums[i];
            }
            this.count += other.count;
        }
        
        public String formatOutput() {
            StringBuilder sb = new StringBuilder();
            
            // Print mins (floor values)
            for (int i = 0; i < 5; i++) {
                sb.append((long)Math.floor(mins[i])).append(" ");
            }
            
            // Print maxs (floor values)
            for (int i = 0; i < 5; i++) {
                sb.append((long)Math.floor(maxs[i])).append(" ");
            }
            
            // Print averages (floor values)
            for (int i = 0; i < 5; i++) {
                double avg = count > 0 ? sums[i] / count : 0;
                sb.append((long)Math.floor(avg));
                if (i < 4) sb.append(" ");
            }
            
            return sb.toString();
        }
    }
}
