package com.e6data.challenge;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Driver Program for E6Data Coding Challenge
 * 
 * Reads input.txt and coordinates with 3 engine instances to execute:
 * Command 1: INNER EQUI JOIN count
 * Command 2: Aggregation on catalog_sales (MIN, MAX, AVG)  
 * Command 3: Aggregation after JOIN (MIN, MAX, AVG)
 */
public class DriverProgram {
    
    private static final int NUM_ENGINES = 3;
    private static final int BASE_PORT = 8081;
    
    private String catalogSalesPath;
    private String dateDimPath;
    private List<Integer> commandsToExecute;
    
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java DriverProgram input.txt");
            System.exit(1);
        }
        
        DriverProgram driver = new DriverProgram();
        try {
            driver.parseInput(args[0]);
            driver.executeCommands();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
    
    /**
     * Parse input.txt file
     * Line 1: Fully qualified path to catalog_sales directory
     * Line 2: Fully qualified path to date_dim directory  
     * Line 3: Space separated command numbers (1, 2, 3)
     */
    private void parseInput(String inputFile) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(inputFile));
        
        if (lines.size() != 3) {
            throw new IllegalArgumentException("input.txt must have exactly 3 lines");
        }
        
        catalogSalesPath = lines.get(0).trim();
        dateDimPath = lines.get(1).trim();
        
        String[] commandNumbers = lines.get(2).trim().split("\\s+");
        commandsToExecute = new ArrayList<>();
        for (String cmd : commandNumbers) {
            commandsToExecute.add(Integer.parseInt(cmd));
        }
        
        // Validate paths exist
        if (!Files.exists(Paths.get(catalogSalesPath))) {
            throw new IllegalArgumentException("catalog_sales path does not exist: " + catalogSalesPath);
        }
        if (!Files.exists(Paths.get(dateDimPath))) {
            throw new IllegalArgumentException("date_dim path does not exist: " + dateDimPath);
        }
        
        System.err.println("Parsed input:");
        System.err.println("  catalog_sales: " + catalogSalesPath);
        System.err.println("  date_dim: " + dateDimPath);
        System.err.println("  commands: " + commandsToExecute);
    }
    
    /**
     * Execute commands and print results to console
     */
    private void executeCommands() {
        // Wait for engines to start up
        waitForEngines();
        
        for (Integer command : commandsToExecute) {
            switch (command) {
                case 1:
                    executeCommand1();
                    break;
                case 2: 
                    executeCommand2();
                    break;
                case 3:
                    executeCommand3();
                    break;
                default:
                    System.err.println("Unknown command: " + command);
            }
        }
    }
    
    /**
     * Command 1: INNER EQUI JOIN on cs_sold_date_sk == d_date_sk, print row count
     */
    private void executeCommand1() {
        long startTime = System.currentTimeMillis();
        
        try {
            // Distribute catalog sales files across engines
            List<String> catalogSalesFiles = getCatalogSalesFiles();
            
            long totalJoinedRows = 0;
            
            // Send tasks to each engine
            for (int i = 0; i < NUM_ENGINES && i < catalogSalesFiles.size(); i++) {
                String engineUrl = "http://localhost:" + (BASE_PORT + i);
                String filePath = catalogSalesFiles.get(i);
                
                long engineResult = sendJoinTask(engineUrl, filePath, dateDimPath);
                totalJoinedRows += engineResult;
            }
            
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            // Command 1 output format: row_count time_in_millis
            System.out.println(totalJoinedRows + " " + executionTime);
            
        } catch (Exception e) {
            System.err.println("Error in command 1: " + e.getMessage());
        }
    }
    
    /**
     * Command 2: Aggregation (MIN, MAX, AVG) on catalog_sales 
     * Columns: cs_quantity, cs_wholesale_cost, cs_list_price, cs_sales_price, cs_net_profit
     */
    private void executeCommand2() {
        long startTime = System.currentTimeMillis();
        
        try {
            List<String> catalogSalesFiles = getCatalogSalesFiles();
            
            // Initialize aggregation results
            AggregationResult totalResult = new AggregationResult();
            
            // Send aggregation tasks to engines
            for (int i = 0; i < NUM_ENGINES && i < catalogSalesFiles.size(); i++) {
                String engineUrl = "http://localhost:" + (BASE_PORT + i);
                String filePath = catalogSalesFiles.get(i);
                
                AggregationResult engineResult = sendAggregationTask(engineUrl, filePath, false);
                totalResult.merge(engineResult);
            }
            
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            // Command 2 output format: min1 min2 min3 min4 min5 max1 max2 max3 max4 max5 avg1 avg2 avg3 avg4 avg5 time
            System.out.println(totalResult.formatOutput() + " " + executionTime);
            
        } catch (Exception e) {
            System.err.println("Error in command 2: " + e.getMessage());
        }
    }
    
    /**
     * Command 3: Aggregation after INNER JOIN
     */
    private void executeCommand3() {
        long startTime = System.currentTimeMillis();
        
        try {
            List<String> catalogSalesFiles = getCatalogSalesFiles();
            
            AggregationResult totalResult = new AggregationResult();
            
            // Send joined aggregation tasks to engines
            for (int i = 0; i < NUM_ENGINES && i < catalogSalesFiles.size(); i++) {
                String engineUrl = "http://localhost:" + (BASE_PORT + i);
                String filePath = catalogSalesFiles.get(i);
                
                AggregationResult engineResult = sendAggregationTask(engineUrl, filePath, true);
                totalResult.merge(engineResult);
            }
            
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            // Command 3 output format: same as command 2
            System.out.println(totalResult.formatOutput() + " " + executionTime);
            
        } catch (Exception e) {
            System.err.println("Error in command 3: " + e.getMessage());
        }
    }
    
    /**
     * Get list of catalog sales CSV files
     */
    private List<String> getCatalogSalesFiles() throws IOException {
        List<String> files = new ArrayList<>();
        Files.walk(Paths.get(catalogSalesPath))
             .filter(Files::isRegularFile)
             .filter(path -> path.toString().endsWith(".csv"))
             .forEach(path -> files.add(path.toString()));
        return files;
    }
    
    /**
     * Wait for all engines to be ready
     */
    private void waitForEngines() {
        System.err.println("Waiting for engines to start...");
        
        for (int i = 0; i < NUM_ENGINES; i++) {
            String engineUrl = "http://localhost:" + (BASE_PORT + i);
            
            boolean engineReady = false;
            int retries = 30; // Wait up to 30 seconds
            
            while (!engineReady && retries > 0) {
                try {
                    URL url = new URL(engineUrl + "/health");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(1000);
                    
                    if (conn.getResponseCode() == 200) {
                        engineReady = true;
                        System.err.println("Engine " + (i + 1) + " ready");
                    }
                    conn.disconnect();
                    
                } catch (Exception e) {
                    // Engine not ready yet
                }
                
                if (!engineReady) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    retries--;
                }
            }
            
            if (!engineReady) {
                throw new RuntimeException("Engine " + (i + 1) + " failed to start");
            }
        }
        
        System.err.println("All engines ready");
    }
    
    /**
     * Send JOIN task to engine
     */
    private long sendJoinTask(String engineUrl, String filePath, String dateDimPath) {
        try {
            String requestJson = String.format(
                "{\"catalogSalesPath\":\"%s\",\"dateDimPath\":\"%s\"}", 
                filePath.replace("\\", "\\\\"), 
                dateDimPath.replace("\\", "\\\\")
            );
            
            String response = sendHttpPost(engineUrl + "/join-count", requestJson);
            return Long.parseLong(response.trim());
            
        } catch (Exception e) {
            System.err.println("Error sending join task: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Send aggregation task to engine
     */
    private AggregationResult sendAggregationTask(String engineUrl, String filePath, boolean afterJoin) {
        try {
            String endpoint = afterJoin ? "/aggregate-after-join" : "/aggregate";
            String requestJson = String.format(
                "{\"catalogSalesPath\":\"%s\",\"dateDimPath\":\"%s\"}", 
                filePath.replace("\\", "\\\\"), 
                dateDimPath.replace("\\", "\\\\")
            );
            
            String response = sendHttpPost(engineUrl + endpoint, requestJson);
            return AggregationResult.fromJson(response);
            
        } catch (Exception e) {
            System.err.println("Error sending aggregation task: " + e.getMessage());
            return new AggregationResult();
        }
    }
    
    /**
     * Send HTTP POST request
     */
    private String sendHttpPost(String urlString, String jsonData) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        
        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonData.getBytes());
            os.flush();
        }
        
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }
        
        conn.disconnect();
        return response.toString();
    }
    
    /**
     * Aggregation result for the 5 columns
     */
    public static class AggregationResult {
        // cs_quantity, cs_wholesale_cost, cs_list_price, cs_sales_price, cs_net_profit
        private double[] mins = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        private double[] maxs = {Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE};
        private double[] sums = {0, 0, 0, 0, 0};
        private long count = 0;
        
        public void addRecord(double quantity, double wholesaleCost, double listPrice, double salesPrice, double netProfit) {
            double[] values = {quantity, wholesaleCost, listPrice, salesPrice, netProfit};
            
            for (int i = 0; i < 5; i++) {
                if (values[i] < mins[i]) mins[i] = values[i];
                if (values[i] > maxs[i]) maxs[i] = values[i];
                sums[i] += values[i];
            }
            count++;
        }
        
        public void merge(AggregationResult other) {
            for (int i = 0; i < 5; i++) {
                if (other.mins[i] < this.mins[i]) this.mins[i] = other.mins[i];
                if (other.maxs[i] > this.maxs[i]) this.maxs[i] = other.maxs[i];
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
        
        public static AggregationResult fromJson(String json) {
            // Simple JSON parsing for the response
            // In a real implementation, you'd use a proper JSON library
            AggregationResult result = new AggregationResult();
            // For now, return empty result - will implement proper parsing
            return result;
        }
    }
}
