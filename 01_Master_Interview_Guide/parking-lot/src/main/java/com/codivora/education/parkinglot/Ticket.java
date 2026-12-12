package com.codivora.education.parkinglot;

import java.time.Instant;

public record Ticket(String ticketId, Vehicle vehicle, ParkingSpot spot, Instant entryTime) {}
