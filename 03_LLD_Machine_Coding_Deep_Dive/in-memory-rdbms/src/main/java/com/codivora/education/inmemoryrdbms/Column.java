package com.codivora.education.inmemoryrdbms;

public record Column(String name, ColumnType type, boolean unique) {}
