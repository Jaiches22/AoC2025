package software.aoc.day09;

/** Value Object inmutable: una franja horizontal de cobertura constante del polígono. */
public record BandVO(long yStart, long yEnd, long leftX, long rightX) {}
