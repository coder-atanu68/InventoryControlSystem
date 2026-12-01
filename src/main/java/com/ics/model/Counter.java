package com.ics.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("counters")
public class Counter {
    @Id private String id;
    private int sequence;
    public Counter() { }
    public Counter(String id, int sequence) { this.id = id; this.sequence = sequence; }
    public String getId() { return id; }
    public int getSequence() { return sequence; }
}
