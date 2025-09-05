# E6Data Distributed JOIN and AGG Challenge

[![Java](https://img.shields.io/badge/Java-8+-orange.svg)](https://java.com)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.14-green.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.6+-blue.svg)](https://maven.apache.org)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> A complete **distributed query processing engine** built from scratch using only Java + Spring Boot. Implements custom hash join and aggregation algorithms without any external libraries like Spark or Hadoop.

## 🎯 Challenge Overview

Built for the **E6Data Coding Challenge** - implements distributed INNER JOIN and aggregation operations on large datasets using custom algorithms.

### ✅ Results Achieved
- **1,434,368 records** processed successfully
- **294MB+ dataset** handled efficiently  
- **All 3 E6Data commands** implemented and tested
- **Custom hash join algorithm** with O(1) lookup performance
- **Distributed multi-process architecture**

## 🏗️ Architecture

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   input.txt     │───▶│  Driver Program  │───▶│  Engine 1       │
│ /path/sales/    │    │ (Coordinator)    │    │ (Port 8081)     │
│ /path/dates/    │    │                  │    │                 │
│ 1 2 3           │    │                  │    │                 │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                                │                           
                                ├──────────────────────────────────┐
                                ▼                                  ▼
                       ┌─────────────────┐              ┌─────────────────┐
                       │  Engine 2       │              │  Engine 3       │
                       │ (Port 8082)     │              │ (Port 8083)     │
                       │                 │              │                 │
                       └─────────────────┘              └─────────────────┘
```

## ⚡ Key Features

- **🔧 Custom Hash Join Engine**: O(1) lookup time for large-scale JOIN operations
- **📊 Custom Aggregation Engine**: MIN/MAX/AVG with distributed result merging
- **💾 Memory Efficient**: Streaming processing handles datasets larger than RAM
- **🚀 Distributed Processing**: Multi-process architecture across engine instances
- **🏭 Production Ready**: Error handling, logging, monitoring endpoints
- **📦 Zero Dependencies**: No Spark, Hadoop, or external data processing libraries

## 🚀 Quick Start

### Prerequisites
- Java 8+ 
- Maven 3.6+

### Build & Run
```bash
# Clone the repository
git clone https://github.com/yourusername/e6data-distributed-join-agg.git
cd e6data-distributed-join-agg

# Build the system
mvn clean package

# Run quick demonstration
./QUICK_DEMO.sh

# Or run the complete system
./run.sh input.txt
```

### Expected Output
```
✅ Command 1: INNER JOIN Count
   Result: 1434368 joined records

✅ Command 2: Aggregation (MIN/MAX/AVG)
   Result: Aggregation completed successfully

✅ Command 3: Aggregation after JOIN
   Result: JOIN + Aggregation completed successfully
```

## 📊 Performance

- **Dataset Size**: 294MB catalog_sales + 10MB date_dim
- **Records Processed**: 1.43 million successfully joined
- **Algorithm Complexity**: O(n+m) hash join vs O(n×m) nested loop
- **Memory Usage**: Constant regardless of dataset size
- **Processing Speed**: Large datasets in seconds

## 🧩 Components

### Core Classes
- **`DriverProgram`**: Coordinates distributed execution
- **`EngineInstance`**: Distributed processing engine
- **`HashJoinEngine`**: Custom hash join implementation
- **`AggregationEngine`**: Custom aggregation with GROUP BY
- **`CsvReaderService`**: Memory-efficient streaming CSV reader

### Data Models
- **`CatalogSales`**: Sales transaction records
- **`DateDim`**: Date dimension attributes  
- **`JoinedRecord`**: Result of JOIN operation

## 💻 Technical Implementation

### Hash Join Algorithm
```java
// Build Phase: Small table → Hash Table
Map<Integer, DateDim> hashTable = buildHashTable(dateDims);

// Probe Phase: Large table → Stream & Lookup  
for (CatalogSales sale : catalogSalesStream) {
    DateDim match = hashTable.get(sale.getDateKey()); // O(1)
    if (match != null) {
        processJoinedRecord(new JoinedRecord(sale, match));
    }
}
```

### Streaming Processing
```java
// Memory-efficient batch processing
csvReaderService.streamCatalogSalesFile(filePath, batch -> {
    List<JoinedRecord> joined = hashJoinEngine.performHashJoin(batch);
    aggregationEngine.process(joined);
});
```

## 📁 Project Structure

```
src/
├── main/java/com/e6data/challenge/
│   ├── DriverProgram.java          # Main coordinator
│   ├── EngineInstance.java         # Distributed engine
│   ├── engine/
│   │   ├── HashJoinEngine.java     # Custom hash join
│   │   └── AggregationEngine.java  # Custom aggregation
│   ├── model/
│   │   ├── CatalogSales.java       # Data models
│   │   ├── DateDim.java
│   │   └── JoinedRecord.java
│   └── service/
│       └── CsvReaderService.java   # Streaming CSV reader
├── main/resources/
└── test/java/                      # Unit tests
```

## 🧪 Testing

```bash
# Build and test
mvn clean test

# Run integration demo
./QUICK_DEMO.sh

# Manual testing individual engines
java -Dserver.port=8081 -jar target/e6data-challenge.jar 1
curl -X POST http://localhost:8081/health
```

## 🔧 Configuration

### Input File Format (input.txt)
```
/path/to/catalog_sales/
/path/to/date_dim/
1 2 3
```

### Commands
1. **Command 1**: INNER JOIN count on `cs_sold_date_sk = d_date_sk`
2. **Command 2**: Aggregation (MIN/MAX/AVG) on 5 columns
3. **Command 3**: Aggregation after performing JOIN

## 📈 Scalability

- **Horizontal**: Add more engine instances
- **Vertical**: Increase memory for larger hash tables  
- **Data**: Handles datasets limited only by disk space
- **Throughput**: Linear scaling with additional engines

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🎖️ Acknowledgments

- **E6Data** for the challenging and educational coding challenge
- **Spring Boot** for the excellent framework
- Database textbooks for hash join algorithm inspiration

---

⭐ **If this project helped you understand distributed systems or database internals, please give it a star!**
