package com.example.resttemplateandcashe.model;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SimpleCache {

    private Map<String, CacheData> cache = new ConcurrentHashMap<>();
    private long timeToLive;

    public SimpleCache(long timeToLive) {
        this.timeToLive = timeToLive;
    }

    public void clearExpired() {
        cache.entrySet().
                removeIf(entry -> (System.currentTimeMillis() - entry.getValue().time) > timeToLive);
    }

    public void clear() {
        cache.clear();
    }

    public Set<String> info() {
        Set<String> keys = cache.keySet();
        return keys;
    }

    public void timeCache(long minutes) {
        long timeToLive = minutes * 60 * 1000;
        setTimeToLive(timeToLive);
    }

    class CacheData {
        MovieApiResponse data;
        long time;

        public CacheData(MovieApiResponse data) {
            this.data = data;
            this.time = System.currentTimeMillis();
        }

        public boolean isExpired() {
            return (System.currentTimeMillis() - this.time) > timeToLive;
        }
    }

    public void put(String title, Integer page, Integer size, MovieApiResponse data) {
        clearExpired();
        String key = generateCacheKey(title, page, size);
        System.out.println(key);
        CacheData cacheData = new CacheData(data);
        cache.put(key, cacheData);
    }

    public MovieApiResponse get(String title, Integer page, Integer size) {
        String key = generateCacheKey(title, page, size);
        CacheData cacheData = cache.get(key);
        if(cacheData == null) {
            return null;
        }
        if(cacheData.isExpired()) {
            cache.remove(key);

            return null;
        }
        return cacheData.data;
    }

    //генерация ключа для кэша
    public String generateCacheKey(String title, Integer page, Integer size) {
        if(page == null) {
             page = 1;
        }
        if(size == null) {
            size = 10;
        }
        String key = String.format("title: %s | page: %d | size: %d", title.toLowerCase(), page, size);
        return  key;
    }

    public Map<String, CacheData> getCache() {
        return cache;
    }

    public void setCache(Map<String, CacheData> cache) {
        this.cache = cache;
    }

    public long getTimeToLive() {
        return timeToLive;
    }

    public void setTimeToLive(long timeToLive) {
        this.timeToLive = timeToLive;
    }
}
