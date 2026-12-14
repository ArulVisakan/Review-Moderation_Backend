package com.reviewmoderation.service;

import java.time.Year;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Generates REV-YYYY-XXXXXXXX style identifiers backed by a unique index on reviewNo. */
@Service
public class ReviewNumberService {

    public String next() {
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "REV-" + Year.now(ZoneOffset.UTC).getValue() + "-" + suffix;
    }
}
