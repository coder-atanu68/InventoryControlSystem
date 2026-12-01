package com.ics.service;
import com.ics.model.Counter;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
@Service
public class SequenceService {
 private final MongoTemplate mongoTemplate;
 public SequenceService(MongoTemplate mongoTemplate) { this.mongoTemplate = mongoTemplate; }
 public int nextId(String collection) { return mongoTemplate.findAndModify(Query.query(Criteria.where("_id").is(collection)), new Update().inc("sequence", 1), FindAndModifyOptions.options().returnNew(true).upsert(true), Counter.class).getSequence(); }
}
