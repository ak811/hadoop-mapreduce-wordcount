#!/bin/sh
set -e

# Start Hadoop cluster
docker compose up -d

# Build the project
mvn clean package

# Copy jar and input into ResourceManager
docker cp target/WordCountUsingHadoop-0.0.1-SNAPSHOT.jar resourcemanager:/opt/hadoop-3.2.1/share/hadoop/mapreduce/
docker cp shared-folder/input/data/input.txt resourcemanager:/opt/hadoop-3.2.1/share/hadoop/mapreduce/

# Run job inside RM
docker exec -it resourcemanager bash -lc '
  set -e
  cd /opt/hadoop-3.2.1/share/hadoop/mapreduce/ &&   hadoop fs -mkdir -p /input/data &&   hadoop fs -put -f ./input.txt /input/data &&   OUT=/output1 &&   hdfs dfs -rm -r -f $OUT || true &&   hadoop jar WordCountUsingHadoop-0.0.1-SNAPSHOT.jar com.example.controller.Controller /input/data/input.txt $OUT &&   hdfs dfs -get $OUT /opt/hadoop-3.2.1/share/hadoop/mapreduce/
'

# Copy results to host
mkdir -p shared-folder/output
docker cp resourcemanager:/opt/hadoop-3.2.1/share/hadoop/mapreduce/output1/ shared-folder/output/
echo "Results copied to shared-folder/output/output1"
