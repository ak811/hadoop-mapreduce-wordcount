package com.example;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

import java.io.IOException;
import java.util.*;

public class WordReducer extends Reducer<Text, IntWritable, Text, IntWritable> {
    private Map<Text, Integer> countMap;

    @Override
    protected void setup(Context context) {
        countMap = new HashMap<>();
    }

    public void reduce(Text key, Iterable<IntWritable> values, Context context) throws IOException, InterruptedException {
        int sum = 0;
        for (IntWritable val : values) {
            sum += val.get();
        }

        // If reducer is acting as a combiner, just emit directly
        if (context.getNumReduceTasks() == 0) {
            context.write(key, new IntWritable(sum));
        } else {
            // Final reducer: collect into map for sorting
            countMap.put(new Text(key), sum);
        }
    }

    @Override
    protected void cleanup(Context context) throws IOException, InterruptedException {
        // If it's the combiner, skip sorting
        if (context.getNumReduceTasks() == 0) {
            return;
        }

        // Sort by descending count, then alphabetically
        List<Map.Entry<Text, Integer>> sortedList = new ArrayList<>(countMap.entrySet());
        sortedList.sort((a, b) -> {
            int cmp = b.getValue().compareTo(a.getValue());
            if (cmp == 0) {
                return a.getKey().toString().compareTo(b.getKey().toString());
            }
            return cmp;
        });

        for (Map.Entry<Text, Integer> entry : sortedList) {
            context.write(entry.getKey(), new IntWritable(entry.getValue()));
        }
    }
}
