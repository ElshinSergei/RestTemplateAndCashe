package com.example.resttemplateandcashe.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class MovieApiResponse {

    @JsonProperty("Search")
    public List<Movie> search;
    public String totalResults;
    @JsonProperty("Response")
    public String response;

}
