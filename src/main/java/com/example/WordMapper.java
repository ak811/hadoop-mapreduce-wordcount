package com.example;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

import java.io.IOException;

public class WordMapper extends Mapper<Object, Text, Text, IntWritable> {
    private final static IntWritable one = new IntWritable(1);
    private Text word = new Text();

    public void map(Object key, Text value, Context context) throws IOException, InterruptedException {
        // Normalize: lowercase and strip punctuation (non-alphanumeric replaced by space)
        String cleanedLine = value.toString().toLowerCase().replaceAll("[^a-z0-9\\s]", " ");
        String[] tokens = cleanedLine.split("\\s+");

        for (String token : tokens) {
            if (token.length() >= 3) { // filter out short words
                word.set(token);
                context.write(word, one);
            }
        }
    }
}
