package com.restaurantiq.shared;

import java.util.UUID;

public record CurrentUser(UUID userId, UUID organizationId, UUID branchId, String email, String role) { }
