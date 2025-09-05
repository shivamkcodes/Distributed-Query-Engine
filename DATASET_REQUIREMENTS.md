# Dataset Requirements

## Important Notice

The sample dataset files have been removed from this repository due to GitHub's file size limitations (some files were over 280MB). 

## What You Need to Provide

To run this distributed query engine, you need to provide your own dataset files:

### Required Files

1. **catalog_sales.csv** - Sales transaction data
   - Should contain columns including `cs_sold_date_sk` for JOIN operations
   - Place in: `sample_dataset/catalog_sales.csv/`
   - Expected format: CSV with proper headers

2. **date_dim.csv** - Date dimension data  
   - Should contain columns including `d_date_sk` for JOIN operations
   - Place in: `sample_dataset/date_dim.csv/`
   - Expected format: CSV with proper headers

### Directory Structure

```
sample_dataset/
├── catalog_sales.csv/
│   ├── part-00000-[hash].csv
│   └── part-00004-[hash].csv
├── date_dim.csv/
│   └── part-00000-[hash].csv
├── catalog_sales_schema.csv
└── date_dim_schema.csv
```

### Git Ignore

The `sample_dataset/` directory is included in `.gitignore` so your large dataset files will remain local and not be pushed to GitHub.

## Placeholder Files

This repository includes placeholder files in the correct structure. Replace them with your actual dataset files to use the system.

## Testing

Once you've added your dataset files:

1. Build the project: `mvn clean package`
2. Run the demo: `./QUICK_DEMO.sh`
3. Or run manually: `./run.sh input.txt`
