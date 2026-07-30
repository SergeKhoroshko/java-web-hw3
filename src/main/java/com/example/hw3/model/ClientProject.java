package com.example.hw3.model;

import java.time.LocalDate;

/** Project of a given client, with its start and finish dates. */
public record ClientProject(String name, LocalDate startDate, LocalDate finishDate) {
}
