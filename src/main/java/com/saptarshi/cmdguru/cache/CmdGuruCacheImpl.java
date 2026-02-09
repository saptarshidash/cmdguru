package com.saptarshi.cmdguru.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.saptarshi.cmdguru.responses.CmdGuruResponse;
import redis.clients.jedis.Jedis;

public class CmdGuruCacheImpl implements CacheStore {

    private final Jedis jedis;
    private final ObjectMapper mapper = new ObjectMapper();

    public CmdGuruCacheImpl(String host, int port) {
        this.jedis = new Jedis(host, port);
    }

    @Override
    public CmdGuruResponse get(String key) {
        try {
            String value = jedis.get(key);
            if (value == null) return null;
            return mapper.readValue(value, CmdGuruResponse.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void put(String key, CmdGuruResponse response) {
        try {
            jedis.setex(
                    key,
                    60 * 60 * 24, // 24h TTL
                    mapper.writeValueAsString(response)
            );
        } catch (Exception ignored) {}
    }
}
