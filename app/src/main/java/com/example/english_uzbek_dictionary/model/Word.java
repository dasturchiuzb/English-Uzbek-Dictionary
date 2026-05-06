package com.example.english_uzbek_dictionary.model;

public class Word {
    String id, english, uzbek,type, transcript;

    public Word(String id, String english, String uzbek,String type, String transcript) {
        this.id = id;
        this.english = english;
        this.uzbek = uzbek;
        this.type = type;
        this.transcript = transcript;
    }

    public String getEnglish() { return english; }
    public String getUzbek() { return uzbek; }
    public String getType() { return type; }
    public String getTranscript() { return transcript; }
}