package com.dainleaders.util;

import com.github.f4b6a3.tsid.TsidCreator;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TsidGenerator {

    public String generate() {
        return TsidCreator.getTsid().toString();
    }
}