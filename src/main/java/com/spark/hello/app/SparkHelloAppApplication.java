package com.spark.hello.app;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.RowFactory;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;

public class SparkHelloAppApplication {
    private static final Logger logger = LoggerFactory.getLogger(SparkHelloAppApplication.class);

    public static void main(String[] args) {
        SparkSession sparkSession = SparkSession.builder()
                .appName("spark-hello-app")
                //.master("local[*]")
                .config("spark.ui.enabled", "true")
                .config("spark.sql.shuffle.partitions", "1")  // Reduced for small data
                .config("spark.sql.adaptive.enabled", "true") // Enable adaptive query execution
                .config("spark.sql.adaptive.coalescePartitions.enabled", "true")
                .getOrCreate();

        System.out.println("Spark session started.");
        logger.info("Spark session started.");

        try {
            sparkSession.sparkContext().setLogLevel("WARN");  // Reduced from ERROR to WARN

            // Create sample data more efficiently
            List<Row> dataRows = Arrays.asList(
                    RowFactory.create("one"),
                    RowFactory.create("two"),
                    RowFactory.create("three"),
                    RowFactory.create("four")
            );

            StructType schema = DataTypes.createStructType(
                    Arrays.asList(DataTypes.createStructField("test", DataTypes.StringType, true))
            );

            Dataset<Row> data = sparkSession.createDataFrame(dataRows, schema);

            // Show and process data
            data.show(false);
            long count = data.count();
            System.out.println("Number of records = " + count);
            logger.info("Number of records processed: {}", count);

        } catch (Exception e) {
            logger.error("Error during Spark job execution",e);
        } finally {
            logger.info("Spark session stopping .");
            System.out.println("Spark session stopping .");
            sparkSession.stop();
            System.out.println("Spark session stopped gracefully.");
            logger.info("Spark session stopped gracefully.");
        }
    }
}