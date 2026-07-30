package com.example.hw3.model;

import java.time.LocalDate;

/**
 * Worker at one end of the age range.
 *
 * @param type     {@code YOUNGEST} or {@code ELDEST}
 * @param name     worker name
 * @param birthday date of birth
 */
public record YoungestEldestWorker(String type, String name, LocalDate birthday) {
}
