package com.hua.greenride.web.api.model;

import com.hua.greenride.core.port.model.RideView;

import java.util.List;

public record RidePageResponse(List<RideView> rides, int page, int size, long totalRides, int totalPages){
}
