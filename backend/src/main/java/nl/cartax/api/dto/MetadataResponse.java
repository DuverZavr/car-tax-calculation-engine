package nl.cartax.api.dto;

import java.util.List;

public record MetadataResponse(List<String> provinces, List<String> fuelTypes) {}
