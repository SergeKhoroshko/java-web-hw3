package com.example.hw3.model;

/**
 * A client stored in the {@code client} table.
 *
 * @param id   database identifier
 * @param name client name
 */
public record Client(long id, String name) {
}
