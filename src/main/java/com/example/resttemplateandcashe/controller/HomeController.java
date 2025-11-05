package com.example.resttemplateandcashe.controller;

import com.example.resttemplateandcashe.model.Movie;
import com.example.resttemplateandcashe.model.MovieApiResponse;
import com.example.resttemplateandcashe.model.SimpleCache;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    SimpleCache cache = new SimpleCache(5*60*1000);

    @GetMapping("/search/")
    public ResponseEntity<MovieApiResponse> search(
            @RequestParam() String title,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size
    ) {

        MovieApiResponse cached = cache.get(title, page, size);
        if(cached != null) {
            System.out.println("Zapros is KESHA : " + title);
            return ResponseEntity.ok(cached);
        }
        System.out.println("Zapros is API : " + title);

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<MovieApiResponse> response;
        MovieApiResponse result = new MovieApiResponse();

        title = title.toLowerCase();
        String url = "http://www.omdbapi.com/?apikey=266b43cd&s=" + title + "&page=" + page;
        response = restTemplate.getForEntity(url, MovieApiResponse.class);

        if(response.getStatusCode().is2xxSuccessful()) {
            result = response.getBody();

            int totalResults = (int) Integer.parseInt(result.totalResults);
            int pages = (int) Math.ceil((double) totalResults / 10);   // общее количество страниц по запросу в API
            int pagesNew = (int) Math.ceil((double)(size * page) / 10);  // сколько страниц необходимо выгрузить из API
            if(pagesNew > pages) { pagesNew = pages;}

            for (int i = 2; i <= pagesNew; i++) {
                url = "http://www.omdbapi.com/?apikey=266b43cd&s=" + title + "&page=" + i;
                response = restTemplate.getForEntity(url, MovieApiResponse.class);
                MovieApiResponse body = response.getBody();
                result.search.addAll(body.search);
            }
            int start = (page-1) * size;
            int end = Math.min(start + size, result.search.size());

            List<Movie> searchNew;
            searchNew = new ArrayList<>(result.search.subList(start, end));
            result.search = searchNew;
        }
        cache.put(title, page, size, result);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/cache/clear")
    public ResponseEntity<Void> clearCache() {
        cache.clear();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cache/info")
    public ResponseEntity<Set<String>> infoCache() {
        cache.clearExpired();
        Set<String> info = cache.info();
        return ResponseEntity.ok(info);
    }

    @PutMapping("/cache/ttl")
    public ResponseEntity<Void> timeCache(@RequestParam(name = "minutes") long minutes) {
        cache.timeCache(minutes);
        return ResponseEntity.ok().build();
    }

}
