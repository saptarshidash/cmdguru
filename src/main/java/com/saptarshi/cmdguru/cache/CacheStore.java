package com.saptarshi.cmdguru.cache;

import com.saptarshi.cmdguru.responses.CmdGuruResponse;

public interface CacheStore {
    CmdGuruResponse get(String key);
    void put(String key, CmdGuruResponse response);
}
