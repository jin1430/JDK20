package com.example.JDK.caseview;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Data
@ToString
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class LawCase {
    private String id;
    private String title;
    private String court;
    private String caseNumber;
    private String judgedAt;
    private String summary;
    @JsonProperty("full_text")
    private String fullText;
    private List<String> keywords;
}
