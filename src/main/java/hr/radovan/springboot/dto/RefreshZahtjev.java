package hr.radovan.springboot.dto;

/** Tijelo zahtjeva za obnovu access tokena (/api/refresh). */
public record RefreshZahtjev(String refreshToken) {
}
