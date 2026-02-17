package com.baithak.modules.nirupankarte.entity;

/**
 * Specialization enum for Nirupankarte (teacher).
 * Determines which type of sessions they can teach:
 * - male → MALE-type sessions only
 * - female → FEMALE-type sessions only
 * - both → any session type
 */
public enum Specialization {
    male,
    female,
    both
}
