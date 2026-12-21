package com.catalogue.service;

import java.util.List;

/** Outcome of a bulk load: how many were accepted and why others were rejected. */
public record LoadResult(int accepted, List<String> rejections) {
    public int rejected() { return rejections.size(); }
}
