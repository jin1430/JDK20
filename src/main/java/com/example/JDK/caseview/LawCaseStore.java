package com.example.JDK.caseview;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// +) LawCaseStore.java  (JSON 로드 인메모리)
@Component
public class LawCaseStore {
    private final Map<String, LawCase> byId = new ConcurrentHashMap<>();

    public LawCaseStore(ObjectMapper om, ResourceLoader rl) {
        try (InputStream in = rl.getResource("classpath:data/cases_2000_long.json").getInputStream()) {
            List<LawCase> list = om.readValue(in, new TypeReference<List<LawCase>>() {});
            for (LawCase c : list) if (c.getId()!=null) byId.put(c.getId(), c);
        } catch (Exception e) {
            throw new IllegalStateException("사건 데이터 로드 실패", e);
        }
    }
    public Optional<LawCase> findById(String id){ return Optional.ofNullable(byId.get(id)); }
}
